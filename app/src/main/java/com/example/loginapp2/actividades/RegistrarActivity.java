package com.example.loginapp2.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.loginapp2.R;
import com.example.loginapp2.database.DBHelper;
import com.example.loginapp2.modelos.User;

public class RegistrarActivity extends AppCompatActivity {

    private EditText etIngresoMonto, etGastoMonto, etGastoCategoria;
    private Button btnIngreso, btnGasto, btnLimpiar;
    private ImageView btnHome, btnAgregar, btnBalance;

    private DBHelper dbHelper;
    private long usuarioId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar);

        // Ajuste de insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_registrar), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DBHelper(this);

        // Obtenemos usuarioId
        usuarioId = getIntent().getLongExtra("usuarioId", -1);
        Log.d("RegistrarActivity", "usuarioId recibido: " + usuarioId);

        if (usuarioId == -1) {
            Toast.makeText(this, "Error: usuario no válido.", Toast.LENGTH_LONG).show();
        }

        // Verificación del usuario en la BD
        User usuarioChequeo = dbHelper.getUserById(usuarioId);
        if (usuarioChequeo.getId() == -1) {
            Toast.makeText(this, "Usuario inexistente en la BD (id=" + usuarioId + ")", Toast.LENGTH_LONG).show();
        }

        // Referencias UI
        etIngresoMonto = findViewById(R.id.etIngresoMonto);
        etGastoMonto = findViewById(R.id.etGastoMonto);
        etGastoCategoria = findViewById(R.id.etGastoCategoria);

        btnIngreso = findViewById(R.id.btnIngreso);
        btnGasto = findViewById(R.id.btnGasto);
        btnLimpiar = findViewById(R.id.btnLimpiar);

        btnHome = findViewById(R.id.btn_home);
        btnAgregar = findViewById(R.id.btn_agregar);
        btnBalance = findViewById(R.id.btn_balance);

        // ----------- Eventos -----------

        btnIngreso.setOnClickListener(v -> registrarMovimiento("ingreso"));
        btnGasto.setOnClickListener(v -> registrarMovimiento("gasto"));

        btnLimpiar.setOnClickListener(v -> {
            etIngresoMonto.setText("");
            etGastoMonto.setText("");
            etGastoCategoria.setText("");
            Toast.makeText(RegistrarActivity.this, "Campos limpiados", Toast.LENGTH_SHORT).show();
        });

        btnHome.setOnClickListener(v -> {
            Intent intent = new Intent(RegistrarActivity.this, HomeActivity.class);
            intent.putExtra("usuarioId", usuarioId);
            startActivity(intent);
            finish(); // Evitar volver a Registrar al presionar back
        });

        btnAgregar.setOnClickListener(v -> {
            // Ya estás en Registrar, no hace nada
            Toast.makeText(this, "Estás en la pantalla de agregar", Toast.LENGTH_SHORT).show();
        });

        btnBalance.setOnClickListener(v -> {
            Intent intent = new Intent(RegistrarActivity.this, HomeActivity.class);
            intent.putExtra("usuarioId", usuarioId);
            startActivity(intent);
            finish();
        });
    }

    // ----------- Método registrarMovimiento -----------

    private void registrarMovimiento(String tipo) {

        if (usuarioId == -1) {
            Toast.makeText(this, "Usuario inválido, no se puede registrar.", Toast.LENGTH_SHORT).show();
            return;
        }

        double monto;
        String categoria = "";

        try {
            if (tipo.equals("ingreso")) {
                monto = Double.parseDouble(etIngresoMonto.getText().toString().trim());
            } else {
                monto = Double.parseDouble(etGastoMonto.getText().toString().trim());
                categoria = etGastoCategoria.getText().toString().trim();
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Monto inválido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (monto <= 0) {
            Toast.makeText(this, "El monto debe ser mayor a 0", Toast.LENGTH_SHORT).show();
            return;
        }

        if (tipo.equals("gasto") && categoria.isEmpty()) {
            Toast.makeText(this, "Completa la categoría del gasto", Toast.LENGTH_SHORT).show();
            return;
        }

        long id = dbHelper.addMovimiento(tipo, monto, categoria, usuarioId);

        if (id > 0) {
            Toast.makeText(this, tipo.toUpperCase() + " registrado", Toast.LENGTH_SHORT).show();
            etIngresoMonto.setText("");
            etGastoMonto.setText("");
            etGastoCategoria.setText("");
        } else {
            Toast.makeText(this, "Error al registrar. Verifica usuario y base de datos.", Toast.LENGTH_SHORT).show();
        }
    }
}
