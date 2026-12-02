package com.example.locationproject;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Button buttonRegistrar = findViewById(R.id.button_registrar);
        buttonRegistrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent (getApplicationContext(), GetRouteActivity.class);
                startActivity(i);
            }
        });

        Button buttonConsultar = findViewById(R.id.button_consultar);
        buttonConsultar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent (getApplicationContext(), ConsultarTrilhasActivity.class);
                startActivity(i);
            }
        });

        Button buttonConfig = findViewById(R.id.button_config);
        buttonConfig.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent (getApplicationContext(), ConfiguracaoActivity.class);
                startActivity(i);
            }
        });

        Button buttonLocation = findViewById(R.id.button_location);
        buttonLocation.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent (getApplicationContext(), LocationActivity.class);
                startActivity(i);
            }
        });

        Button buttonMap = findViewById(R.id.button_maps);
        buttonMap.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent (getApplicationContext(), MapsActivity.class);
                startActivity(i);
            }
        });
    }
}
