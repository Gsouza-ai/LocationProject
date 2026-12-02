package com.example.locationproject;

/**
 * Representa uma trilha registrada: nome, data/hora de início e fim,
 * velocidade média, velocidade máxima e distância total (tabela "trilhas").
 * As posições do percurso ficam na tabela "waypoints".
 */
public class Trilha {
    private long id;
    private String nome;
    private long inicio;            // milissegundos desde 1970
    private long fim;               // milissegundos desde 1970 (0 enquanto em andamento)
    private float velocidadeMedia;  // m/s
    private float velocidadeMaxima; // m/s
    private float distancia;        // metros

    public Trilha(long id, String nome, long inicio, long fim,
                  float velocidadeMedia, float velocidadeMaxima, float distancia) {
        this.id = id;
        this.nome = nome;
        this.inicio = inicio;
        this.fim = fim;
        this.velocidadeMedia = velocidadeMedia;
        this.velocidadeMaxima = velocidadeMaxima;
        this.distancia = distancia;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public long getInicio() { return inicio; }
    public long getFim() { return fim; }
    public float getVelocidadeMedia() { return velocidadeMedia; }
    public float getVelocidadeMaxima() { return velocidadeMaxima; }
    public float getDistancia() { return distancia; }

    /** Duração da trilha em milissegundos. */
    public long getDuracao() { return fim > inicio ? fim - inicio : 0; }
}
