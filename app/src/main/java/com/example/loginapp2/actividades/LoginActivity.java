package com.example.loginapp2.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.loginapp2.R;
import com.example.loginapp2.database.DBHelper;
import com.example.loginapp2.modelos.User;

public class LoginActivity extends AppCompatActivity {

    // Vistas del layout
    private EditText etUsuario, etContrasenia;
    private Button btnIngresar;
    private TextView forgotPassword;

    // Helper para DB
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Bordes extendidos
        EdgeToEdge.enable(this);

        // Layout
        setContentView(R.layout.activity_login);

        // Ajuste padding dinámico
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_login), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Referencias UI
        etUsuario = findViewById(R.id.etUsuario);
        etContrasenia = findViewById(R.id.etContrasenia);
        btnIngresar = findViewById(R.id.btnIngresar);
        forgotPassword = findViewById(R.id.forgotPassword);

        // DBHelper
        dbHelper = new DBHelper(this);

        // Insertar usuario admin solo si no existe
        User admin = dbHelper.getUserByUsername("admin");
        if (admin.getId() == -1) {
            dbHelper.addUser(new User(0, "admin", "admin"));
        }

        // Botón ingresar
        btnIngresar.setOnClickListener(v -> {
            String nombreUsuario = etUsuario.getText().toString().trim();
            String contrasenia = etContrasenia.getText().toString().trim();

            if (nombreUsuario.isEmpty() || contrasenia.isEmpty()) {
                Toast.makeText(this, "Por favor, complete todos los campos.", Toast.LENGTH_SHORT).show();
                return;
            }

            User usuarioExistente = dbHelper.getUserByUsername(nombreUsuario);

            if (usuarioExistente.getId() == -1) {
                Toast.makeText(this, "Usuario no existe", Toast.LENGTH_SHORT).show();
            } else if (usuarioExistente.getPassword().equals(contrasenia)) {
                // ✅ Contraseña correcta: pasar usuarioId al HomeActivity
                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                intent.putExtra("usuarioId", usuarioExistente.getId());
                startActivity(intent);
                finish(); // para que al presionar "back" no vuelva al login
            } else {
                Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show();
            }
        });

        // Forgot password
        forgotPassword.setOnClickListener(v ->
                Toast.makeText(this, "Funcionalidad aún no disponible.", Toast.LENGTH_SHORT).show()
        );
    }
}
