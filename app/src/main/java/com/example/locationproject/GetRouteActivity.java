package com.example.locationproject;

import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.location.Location;
import android.os.Bundle;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.UiSettings;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.Circle;
import com.google.android.gms.maps.model.CircleOptions;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.Polyline;
import com.google.android.gms.maps.model.PolylineOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela "Registrar Trilha": mostra a posição atual no mapa e, ao apertar Start,
 * grava o percurso (waypoints) no banco SQLite junto com velocidade, tempo e distância.
 */
public class GetRouteActivity extends AppCompatActivity implements OnMapReadyCallback {
    private static final int REQUEST_LOCATION_UPDATES = 1;

    // Leituras com acurácia pior que isso não entram na trilha (ruído do GPS)
    private static final float PRECISAO_MAXIMA_METROS = 50f;
    // Deslocamentos menores que isso são tratados como o usuário parado
    private static final float MOVIMENTO_MINIMO_METROS = 2f;

    // Objetos da API de localização
    private FusedLocationProviderClient mFusedLocationProviderClient;
    private LocationRequest mLocationRequest;
    private LocationCallback mLocationCallback;

    // Banco de dados
    TrilhasDB trilhadb;

    int waypoint_counter;

    // Mapa e elementos desenhados nele
    private GoogleMap mMap;
    private Marker marcadorUsuario;
    private Circle circuloAcuracia;
    private Polyline linhaTrilha;
    private final List<LatLng> pontosTrilha = new ArrayList<>();
    private BitmapDescriptor iconeUsuario;

    // Informações sobrepostas ao mapa
    private TextView textVelocidade;
    private TextView textVelocidadeMaxima;
    private TextView textDistancia;
    private Chronometer cronometro;
    private Button startButton;
    private Button stopButton;

    // Estado da gravação
    private boolean gravando = false;
    private long trilhaId;
    private long inicioMs;
    private Location ultimaLocalizacao;
    private float distanciaTotal;    // metros
    private float velocidadeMaxima;  // m/s

    // Forma de navegação escolhida na tela de configuração
    private boolean courseUp;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_get_route);

        // Mantém a tela ligada enquanto a trilha é registrada
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Instancia/abre o banco de dados
        trilhadb = new TrilhasDB(this);

        textVelocidade = findViewById(R.id.textVelocidade);
        textVelocidadeMaxima = findViewById(R.id.textVelocidadeMaxima);
        textDistancia = findViewById(R.id.textDistancia);
        cronometro = findViewById(R.id.cronometro);
        startButton = (Button) findViewById(R.id.Startbutton);
        stopButton = (Button) findViewById(R.id.Stopbutton);
        stopButton.setEnabled(false);

        // Afasta os painéis das barras do sistema
        InsetsUtil.aplicar(findViewById(R.id.raiz), findViewById(R.id.painelInfo),
                findViewById(R.id.barraBotoes));

        startButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                iniciarGravacao();
            }
        });

        stopButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pararGravacao();
            }
        });

        // Obtém o fragmento do mapa e pede para ser avisado quando estiver pronto
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Respeita as configurações definidas pelo usuário
        Configuracoes.aplicarTipoMapa(this, mMap);
        courseUp = Configuracoes.getNavegacao(this) == Configuracoes.NAV_COURSE_UP;

        UiSettings mapUI = mMap.getUiSettings();
        mapUI.setCompassEnabled(true);
        mapUI.setZoomControlsEnabled(true);

        // Marcador personalizado (imagem própria, diferente dos marcadores da Google)
        iconeUsuario = bitmapDeVetor(R.drawable.ic_marcador_usuario);

        // Começa a mostrar a posição atual (e a gravar, se o usuário apertar Start)
        startLocationUpdates();
    }

    /** Converte um drawable vetorial em BitmapDescriptor para usar como ícone do marcador. */
    private BitmapDescriptor bitmapDeVetor(int idDrawable) {
        Drawable drawable = ContextCompat.getDrawable(this, idDrawable);
        Bitmap bitmap = Bitmap.createBitmap(drawable.getIntrinsicWidth(),
                drawable.getIntrinsicHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);
        return BitmapDescriptorFactory.fromBitmap(bitmap);
    }

    private void startLocationUpdates() {
        // 2. Verifica a permissão para a obtenção da localização
        if (ActivityCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED) {

            // Já está recebendo atualizações
            if (mLocationCallback != null) {
                return;
            }

            // 3. Cria o cliente (FusedLocationProviderClient)
            mFusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this);

            // 4. Configura a solicitação de localizações (LocationRequest): uma leitura por segundo
            mLocationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                    .setMinUpdateIntervalMillis(500)
                    .build();

            // 5. Programa o escutador para consumir as novas localizações geradas (LocationCallback)
            mLocationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(LocationResult locationResult) {
                    super.onLocationResult(locationResult);
                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        processarLocalizacao(location);
                    }
                }
            };
            // 6. Manda o cliente começar a gerar atualizações de localização.
            mFusedLocationProviderClient.requestLocationUpdates(mLocationRequest,
                    mLocationCallback, Looper.getMainLooper());
        } else {
            // Solicita a permissão
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    REQUEST_LOCATION_UPDATES);
        }
    }

    private void stopLocationUpdates() {
        if (mFusedLocationProviderClient != null && mLocationCallback != null) {
            mFusedLocationProviderClient.removeLocationUpdates(mLocationCallback);
        }
        mLocationCallback = null;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_UPDATES) {
            if (grantResults.length == 1 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startLocationUpdates();
            } else {
                Toast.makeText(this, "Sem permissão para acessar a sua localização",
                        Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    /** Trata cada nova localização: atualiza o mapa e, se estiver gravando, a trilha. */
    private void processarLocalizacao(Location location) {
        if (mMap == null) {
            return;
        }
        LatLng posicao = new LatLng(location.getLatitude(), location.getLongitude());
        float velocidade = location.hasSpeed() ? location.getSpeed() : 0f;

        atualizarMarcadorECirculo(location, posicao);
        atualizarCamera(location, posicao);
        textVelocidade.setText("Velocidade: " + Formato.velocidade(velocidade));

        if (gravando && location.getAccuracy() <= PRECISAO_MAXIMA_METROS) {
            boolean primeiroPonto = ultimaLocalizacao == null;
            float deslocamento = primeiroPonto ? 0f : ultimaLocalizacao.distanceTo(location);

            if (primeiroPonto || deslocamento >= MOVIMENTO_MINIMO_METROS) {
                distanciaTotal += deslocamento;
                ultimaLocalizacao = location;

                if (velocidade > velocidadeMaxima) {
                    velocidadeMaxima = velocidade;
                }

                // Salva a posição no banco e desenha o percurso
                trilhadb.registrarWaypoint(new Waypoint(trilhaId, location.getLatitude(),
                        location.getLongitude(), location.getAltitude(),
                        System.currentTimeMillis(), velocidade, location.getAccuracy()));
                waypoint_counter++;
                pontosTrilha.add(posicao);
                linhaTrilha.setPoints(pontosTrilha);
            }
            textVelocidadeMaxima.setText("Velocidade máxima: " + Formato.velocidade(velocidadeMaxima));
            textDistancia.setText("Distância: " + Formato.distancia(distanciaTotal));
        }
    }

    /** Desenha o marcador personalizado e o círculo semitransparente da acurácia. */
    private void atualizarMarcadorECirculo(Location location, LatLng posicao) {
        if (marcadorUsuario == null) {
            marcadorUsuario = mMap.addMarker(new MarkerOptions()
                    .position(posicao)
                    .icon(iconeUsuario)
                    .anchor(0.5f, 0.5f)
                    .flat(true));
            circuloAcuracia = mMap.addCircle(new CircleOptions()
                    .center(posicao)
                    .radius(location.getAccuracy())
                    .strokeWidth(2f)
                    .strokeColor(Color.argb(160, 25, 118, 210))
                    .fillColor(Color.argb(50, 25, 118, 210)));
            // Primeira leitura: aproxima a câmera da posição do usuário
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(posicao, 17));
        } else {
            marcadorUsuario.setPosition(posicao);
            circuloAcuracia.setCenter(posicao);
            circuloAcuracia.setRadius(location.getAccuracy());
        }
        // A seta do marcador aponta para o rumo do deslocamento
        if (location.hasBearing()) {
            marcadorUsuario.setRotation(location.getBearing());
        }
    }

    /** North Up: mapa sempre voltado para o norte. Course Up: mapa girado pelo rumo. */
    private void atualizarCamera(Location location, LatLng posicao) {
        CameraPosition atual = mMap.getCameraPosition();
        float rumo = 0f;
        if (courseUp) {
            rumo = location.hasBearing() ? location.getBearing() : atual.bearing;
        }
        CameraPosition nova = new CameraPosition.Builder()
                .target(posicao)
                .zoom(atual.zoom)
                .bearing(rumo)
                .tilt(0f)
                .build();
        mMap.animateCamera(CameraUpdateFactory.newCameraPosition(nova));
    }

    private void iniciarGravacao() {
        if (mMap == null) {
            Toast.makeText(this, "Aguarde o mapa carregar", Toast.LENGTH_SHORT).show();
            return;
        }
        // Garante que as atualizações de localização estão ativas
        startLocationUpdates();

        inicioMs = System.currentTimeMillis();
        String nomePadrao = "Trilha " + Formato.dataHoraCurta(inicioMs);
        trilhaId = trilhadb.iniciarTrilha(nomePadrao, inicioMs);

        // Zera os contadores
        distanciaTotal = 0f;
        velocidadeMaxima = 0f;
        waypoint_counter = 0;
        ultimaLocalizacao = null;
        pontosTrilha.clear();
        if (linhaTrilha != null) {
            linhaTrilha.remove();
        }
        linhaTrilha = mMap.addPolyline(new PolylineOptions()
                .width(8f)
                .color(Color.parseColor("#1976D2")));
        textVelocidadeMaxima.setText("Velocidade máxima: " + Formato.velocidade(0f));
        textDistancia.setText("Distância: " + Formato.distancia(0f));

        // Cronômetro com o tempo desde o início do monitoramento
        cronometro.setBase(SystemClock.elapsedRealtime());
        cronometro.start();

        gravando = true;
        startButton.setEnabled(false);
        stopButton.setEnabled(true);
    }

    private void pararGravacao() {
        cronometro.stop();
        final String nomePadrao = salvarTrilha();
        startButton.setEnabled(true);
        stopButton.setEnabled(false);

        // Pergunta o nome da trilha (já vem preenchido com o nome padrão)
        final EditText campoNome = new EditText(this);
        campoNome.setText(nomePadrao);
        campoNome.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this)
                .setTitle("Nome da trilha")
                .setView(campoNome)
                .setCancelable(false)
                .setPositiveButton("Salvar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        String nome = campoNome.getText().toString().trim();
                        if (!nome.isEmpty()) {
                            trilhadb.renomearTrilha(trilhaId, nome);
                        }
                        Toast.makeText(GetRouteActivity.this, "Trilha salva",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Manter nome padrão", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Toast.makeText(GetRouteActivity.this, "Trilha salva",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    /** Encerra a gravação e grava fim, velocidade média, velocidade máxima e distância. */
    private String salvarTrilha() {
        gravando = false;
        long fimMs = System.currentTimeMillis();
        float segundos = (fimMs - inicioMs) / 1000f;
        float velocidadeMedia = segundos > 0 ? distanciaTotal / segundos : 0f;
        trilhadb.finalizarTrilha(trilhaId, fimMs, velocidadeMedia, velocidadeMaxima, distanciaTotal);
        return "Trilha " + Formato.dataHoraCurta(inicioMs);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Se a tela for fechada durante a gravação, a trilha é salva mesmo assim
        if (gravando) {
            salvarTrilha();
        }
        stopLocationUpdates();
        trilhadb.close();
    }
}