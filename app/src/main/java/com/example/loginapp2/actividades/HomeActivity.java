package com.example.loginapp2.actividades;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.loginapp2.R;
import com.example.loginapp2.database.DBHelper;

public class HomeActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private long usuarioId;

    private TextView tvTotalIngresos, tvTotalGastos, tvBalanceMonto;
    private LinearLayout layoutGastosCategorias;

    // Botones barra inferior
    private ImageView btnHome, btnAgregar, btnBalance;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        // Ajuste de insets (barra superior / inferior)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.layout_home), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DBHelper(this);
        usuarioId = getIntent().getLongExtra("usuarioId", -1);

        // Referencias UI
        tvTotalIngresos = findViewById(R.id.tvTotalIngresos);
        tvTotalGastos = findViewById(R.id.tvTotalGastos);
        tvBalanceMonto = findViewById(R.id.tvBalanceMonto);
        layoutGastosCategorias = findViewById(R.id.layoutGastosCategorias);

        // Barra inferior
        btnHome = findViewById(R.id.btn_home);
        btnAgregar = findViewById(R.id.btn_agregar);
        btnBalance = findViewById(R.id.btn_balance);

        // Eventos barra inferior
        btnHome.setOnClickListener(v -> {
            // Ya estás en Home, no hacemos nada
        });

        btnAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RegistrarActivity.class);
            intent.putExtra("usuarioId", usuarioId);
            startActivity(intent);
        });

        btnBalance.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RegistrarActivity.class);
            intent.putExtra("usuarioId", usuarioId);
            startActivity(intent);
        });

        cargarResumen();
    }

    private void cargarResumen() {

        double totalIngresos = dbHelper.getTotalIngresos(usuarioId);
        double totalGastos = dbHelper.getTotalGastos(usuarioId);
        double balance = totalIngresos - totalGastos;

        tvTotalIngresos.setText(String.format("$ %.2f", totalIngresos));
        tvTotalGastos.setText(String.format("$ %.2f", totalGastos));
        tvBalanceMonto.setText(String.format("$ %.2f", balance));

        layoutGastosCategorias.removeAllViews();

        Cursor cursor = dbHelper.getGastosPorCategoria(usuarioId);

        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    int colCategoria = cursor.getColumnIndex("categoria");
                    int colTotal = cursor.getColumnIndex("total");

                    do {
                        if (colCategoria != -1 && colTotal != -1) {
                            String categoria = cursor.getString(colCategoria);
                            double monto = cursor.getDouble(colTotal);

                            TextView tv = new TextView(this);
                            tv.setText(categoria + ": $" + String.format("%.2f", monto));
                            tv.setTextSize(16);

                            layoutGastosCategorias.addView(tv);
                        }
                    } while (cursor.moveToNext());
                }
            } finally {
                cursor.close();
            }
        }
    }
}
