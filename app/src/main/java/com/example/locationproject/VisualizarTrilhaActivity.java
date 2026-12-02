package com.example.locationproject;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import java.util.ArrayList;

/**
 * Tela que mostra no mapa o trajeto de uma trilha. Sobreposto ao mapa, apresenta em texto
 * a data/hora de início, a velocidade média e máxima, a distância total e a duração.
 */
public class VisualizarTrilhaActivity extends AppCompatActivity implements OnMapReadyCallback {

    /** Chave do id da trilha enviado pela tela de consulta. */
    public static final String EXTRA_TRILHA_ID = "trilha_id";

    private TrilhasDB trilhadb;
    private Trilha trilha;
    private ArrayList<Waypoint> waypoints;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_visualizar_trilha);

        // Afasta o painel de informações da barra de status
        InsetsUtil.aplicar(findViewById(R.id.raiz), findViewById(R.id.painelInfo), null);

        // Carrega a trilha e o percurso do banco de dados
        trilhadb = new TrilhasDB(this);
        long id = getIntent().getLongExtra(EXTRA_TRILHA_ID, -1);
        trilha = trilhadb.buscarTrilha(id);
        if (trilha == null) {
            Toast.makeText(this, "Trilha não encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        waypoints = trilhadb.recuperarWaypoint(id);

        // Informações da trilha em forma textual
        TextView textInfo = findViewById(R.id.textInfoTrilha);
        textInfo.setText(trilha.getNome() + "\n"
                + "Início: " + Formato.dataHora(trilha.getInicio()) + "\n"
                + "Duração: " + Formato.duracao(trilha.getDuracao()) + "\n"
                + "Distância: " + Formato.distancia(trilha.getDistancia()) + "\n"
                + "Velocidade média: " + Formato.velocidade(trilha.getVelocidadeMedia()) + "\n"
                + "Velocidade máxima: " + Formato.velocidade(trilha.getVelocidadeMaxima()));

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(final GoogleMap googleMap) {
        // Respeita o tipo de mapa escolhido na configuração
        Configuracoes.aplicarTipoMapa(this, googleMap);

        UiSettings mapUI = googleMap.getUiSettings();
        mapUI.setCompassEnabled(true);
        mapUI.setZoomControlsEnabled(true);

        if (waypoints.isEmpty()) {
            Toast.makeText(this, "Esta trilha não tem posições registradas",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Desenha o trajeto e calcula a área que ele ocupa
        PolylineOptions linha = new PolylineOptions()
                .width(8f)
                .color(android.graphics.Color.parseColor("#1976D2"));
        final LatLngBounds.Builder limites = new LatLngBounds.Builder();
        for (Waypoint w : waypoints) {
            LatLng ponto = new LatLng(w.getLatitude(), w.getLongitude());
            linha.add(ponto);
            limites.include(ponto);
        }
        googleMap.addPolyline(linha);

        // Marcadores de partida (verde) e de chegada (vermelho)
        Waypoint primeiro = waypoints.get(0);
        Waypoint ultimo = waypoints.get(waypoints.size() - 1);
        LatLng partida = new LatLng(primeiro.getLatitude(), primeiro.getLongitude());
        LatLng chegada = new LatLng(ultimo.getLatitude(), ultimo.getLongitude());
        googleMap.addMarker(new MarkerOptions().position(partida).title("Início")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
        googleMap.addMarker(new MarkerOptions().position(chegada).title("Fim")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));

        if (waypoints.size() == 1) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(partida, 17));
        } else {
            // Enquadra todo o percurso assim que o mapa terminar de carregar
            googleMap.setOnMapLoadedCallback(new GoogleMap.OnMapLoadedCallback() {
                @Override
                public void onMapLoaded() {
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(
                            limites.build(), 150));
                }
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (trilhadb != null) {
            trilhadb.close();
        }
    }
}
