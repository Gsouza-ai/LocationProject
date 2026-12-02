package com.example.locationproject;

/**
 * Representa uma posição do usuário ao longo de uma trilha (um ponto do percurso).
 * Cada waypoint pertence a uma trilha (trilhaId) e fica salvo na tabela "waypoints".
 */
public class Waypoint {
    private long id;
    private long trilhaId;
    private double latitude;
    private double longitude;
    private double altitude;   // altitude em metros
    private long tempo;        // instante da leitura (milissegundos desde 1970)
    private float velocidade;  // velocidade instantânea em m/s
    private float precisao;    // acurácia da leitura em metros

    public Waypoint(long trilhaId, double latitude, double longitude,
                    double altitude, long tempo, float velocidade, float precisao) {
        this.trilhaId = trilhaId;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitude = altitude;
        this.tempo = tempo;
        this.velocidade = velocidade;
        this.precisao = precisao;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getTrilhaId() { return trilhaId; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public double getAltitude() { return altitude; }
    public long getTempo() { return tempo; }
    public float getVelocidade() { return velocidade; }
    public float getPrecisao() { return precisao; }
}