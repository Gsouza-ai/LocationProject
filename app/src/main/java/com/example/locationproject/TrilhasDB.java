package com.example.locationproject;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class TrilhasDB extends SQLiteOpenHelper {
    private static final String DATABASE = "trilha_database";
    private static final int VERSION = 2;

    // Tabela 1: dados gerais da trilha
    private static final String TABELA_TRILHAS = "trilhas";
    // Tabela 2: posições (percurso) de cada trilha
    private static final String TABELA_WAYPOINTS = "waypoints";

    public TrilhasDB(Context context) {
        super(context, DATABASE, null, VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        // Habilita chaves estrangeiras (apagar a trilha apaga seus waypoints)
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABELA_TRILHAS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nome TEXT NOT NULL, "
                + "inicio INTEGER NOT NULL, "
                + "fim INTEGER, "
                + "velocidade_media REAL, "
                + "velocidade_maxima REAL, "
                + "distancia REAL)");
        db.execSQL("CREATE TABLE " + TABELA_WAYPOINTS + " ("
                + "_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "trilha_id INTEGER NOT NULL, "
                + "latitude REAL NOT NULL, "
                + "longitude REAL NOT NULL, "
                + "altitude REAL, "
                + "tempo INTEGER, "
                + "velocidade REAL, "
                + "precisao REAL, "
                + "FOREIGN KEY (trilha_id) REFERENCES " + TABELA_TRILHAS
                + "(_id) ON DELETE CASCADE)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int i, int i1) {
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_WAYPOINTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABELA_TRILHAS);
        onCreate(db);
    }

    // ---------------------------------------------------------------- Trilhas

    /** Cria uma nova trilha (ainda em andamento) e devolve o seu id. */
    public long iniciarTrilha(String nome, long inicio) {
        ContentValues valores = new ContentValues();
        valores.put("nome", nome);
        valores.put("inicio", inicio);
        return getWritableDatabase().insert(TABELA_TRILHAS, null, valores);
    }

    /** Grava os dados finais da trilha quando o registro é encerrado. */
    public void finalizarTrilha(long id, long fim, float velocidadeMedia,
                                float velocidadeMaxima, float distancia) {
        ContentValues valores = new ContentValues();
        valores.put("fim", fim);
        valores.put("velocidade_media", velocidadeMedia);
        valores.put("velocidade_maxima", velocidadeMaxima);
        valores.put("distancia", distancia);
        getWritableDatabase().update(TABELA_TRILHAS, valores, "_id = ?",
                new String[]{String.valueOf(id)});
    }

    /** Altera o nome de uma trilha. */
    public void renomearTrilha(long id, String novoNome) {
        ContentValues valores = new ContentValues();
        valores.put("nome", novoNome);
        getWritableDatabase().update(TABELA_TRILHAS, valores, "_id = ?",
                new String[]{String.valueOf(id)});
    }

    /** Lista todas as trilhas, da mais recente para a mais antiga. */
    public ArrayList<Trilha> listarTrilhas() {
        ArrayList<Trilha> trilhas = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABELA_TRILHAS, null, null, null,
                null, null, "inicio DESC");
        while (c.moveToNext()) {
            trilhas.add(lerTrilha(c));
        }
        c.close();
        return trilhas;
    }

    /** Busca uma trilha pelo id (null se não existir). */
    public Trilha buscarTrilha(long id) {
        Cursor c = getReadableDatabase().query(TABELA_TRILHAS, null, "_id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Trilha trilha = null;
        if (c.moveToFirst()) {
            trilha = lerTrilha(c);
        }
        c.close();
        return trilha;
    }

    private Trilha lerTrilha(Cursor c) {
        return new Trilha(
                c.getLong(c.getColumnIndexOrThrow("_id")),
                c.getString(c.getColumnIndexOrThrow("nome")),
                c.getLong(c.getColumnIndexOrThrow("inicio")),
                c.getLong(c.getColumnIndexOrThrow("fim")),
                c.getFloat(c.getColumnIndexOrThrow("velocidade_media")),
                c.getFloat(c.getColumnIndexOrThrow("velocidade_maxima")),
                c.getFloat(c.getColumnIndexOrThrow("distancia")));
    }

    // -------------------------------------------------------------- Waypoints

    public void registrarWaypoint(Waypoint waypoint){
        ContentValues valores = new ContentValues();
        valores.put("trilha_id", waypoint.getTrilhaId());
        valores.put("latitude", waypoint.getLatitude());
        valores.put("longitude", waypoint.getLongitude());
        valores.put("altitude", waypoint.getAltitude());
        valores.put("tempo", waypoint.getTempo());
        valores.put("velocidade", waypoint.getVelocidade());
        valores.put("precisao", waypoint.getPrecisao());
        getWritableDatabase().insert(TABELA_WAYPOINTS, null, valores);
    }

    /** Recupera, em ordem, as posições do percurso de uma trilha. */
    public ArrayList<Waypoint> recuperarWaypoint(long trilhaId){
        ArrayList<Waypoint> waypoints = new ArrayList<>();
        Cursor c = getReadableDatabase().query(TABELA_WAYPOINTS, null, "trilha_id = ?",
                new String[]{String.valueOf(trilhaId)}, null, null, "_id ASC");
        while (c.moveToNext()) {
            Waypoint w = new Waypoint(
                    trilhaId,
                    c.getDouble(c.getColumnIndexOrThrow("latitude")),
                    c.getDouble(c.getColumnIndexOrThrow("longitude")),
                    c.getDouble(c.getColumnIndexOrThrow("altitude")),
                    c.getLong(c.getColumnIndexOrThrow("tempo")),
                    c.getFloat(c.getColumnIndexOrThrow("velocidade")),
                    c.getFloat(c.getColumnIndexOrThrow("precisao")));
            w.setId(c.getLong(c.getColumnIndexOrThrow("_id")));
            waypoints.add(w);
        }
        c.close();
        return waypoints;
    }

    // ----------------------------------------------------------------- Apagar

    /** Apaga TODAS as trilhas (e seus waypoints). */
    public void apagarTrilha(){
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABELA_WAYPOINTS, null, null);
        db.delete(TABELA_TRILHAS, null, null);
    }

    /** Apaga uma trilha específica (e seus waypoints). */
    public void apagarTrilha(long id){
        SQLiteDatabase db = getWritableDatabase();
        String[] args = new String[]{String.valueOf(id)};
        db.delete(TABELA_WAYPOINTS, "trilha_id = ?", args);
        db.delete(TABELA_TRILHAS, "_id = ?", args);
    }

    /**
     * Apaga as trilhas cujo início está no intervalo [inicio, fim] (milissegundos).
     * Devolve a quantidade de trilhas apagadas.
     */
    public int apagarTrilhasPorIntervalo(long inicio, long fim){
        SQLiteDatabase db = getWritableDatabase();
        String[] args = new String[]{String.valueOf(inicio), String.valueOf(fim)};
        db.delete(TABELA_WAYPOINTS, "trilha_id IN (SELECT _id FROM " + TABELA_TRILHAS
                + " WHERE inicio BETWEEN ? AND ?)", args);
        return db.delete(TABELA_TRILHAS, "inicio BETWEEN ? AND ?", args);
    }
}