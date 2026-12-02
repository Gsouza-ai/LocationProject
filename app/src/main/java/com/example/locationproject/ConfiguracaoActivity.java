package com.example.locationproject;

import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Tela "Configuração": o usuário escolhe o tipo de mapa (vetorial ou satélite)
 * e a forma de navegação (North Up ou Course Up). As escolhas são salvas na hora
 * e respeitadas nas demais atividades.
 */
public class ConfiguracaoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracao);

        RadioGroup grupoTipoMapa = findViewById(R.id.grupoTipoMapa);
        RadioGroup grupoNavegacao = findViewById(R.id.grupoNavegacao);

        // Mostra as opções atualmente salvas (padrões: vetorial e North Up)
        RadioButton satelite = findViewById(R.id.radioSatelite);
        RadioButton vetorial = findViewById(R.id.radioVetorial);
        if (Configuracoes.getTipoMapa(this) == Configuracoes.MAPA_SATELITE) {
            satelite.setChecked(true);
        } else {
            vetorial.setChecked(true);
        }
        RadioButton courseUp = findViewById(R.id.radioCourseUp);
        RadioButton northUp = findViewById(R.id.radioNorthUp);
        if (Configuracoes.getNavegacao(this) == Configuracoes.NAV_COURSE_UP) {
            courseUp.setChecked(true);
        } else {
            northUp.setChecked(true);
        }

        // Salva a escolha assim que o usuário altera
        grupoTipoMapa.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radioSatelite) {
                    Configuracoes.setTipoMapa(ConfiguracaoActivity.this,
                            Configuracoes.MAPA_SATELITE);
                } else {
                    Configuracoes.setTipoMapa(ConfiguracaoActivity.this,
                            Configuracoes.MAPA_VETORIAL);
                }
            }
        });

        grupoNavegacao.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.radioCourseUp) {
                    Configuracoes.setNavegacao(ConfiguracaoActivity.this,
                            Configuracoes.NAV_COURSE_UP);
                } else {
                    Configuracoes.setNavegacao(ConfiguracaoActivity.this,
                            Configuracoes.NAV_NORTH_UP);
                }
            }
        });
    }
}
