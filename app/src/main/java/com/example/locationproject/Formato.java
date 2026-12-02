package com.example.locationproject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Métodos auxiliares para formatar datas, durações, distâncias e velocidades. */
public final class Formato {

    private Formato() {
    }

    /** Data e hora completas: dd/MM/yyyy HH:mm:ss. */
    public static String dataHora(long milissegundos) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
                .format(new Date(milissegundos));
    }

    /** Data e hora sem segundos: dd/MM/yyyy HH:mm. */
    public static String dataHoraCurta(long milissegundos) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(new Date(milissegundos));
    }

    /** Apenas a data: dd/MM/yyyy. */
    public static String data(long milissegundos) {
        return new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(new Date(milissegundos));
    }

    /** Duração no formato HH:mm:ss. */
    public static String duracao(long milissegundos) {
        long s = milissegundos / 1000;
        return String.format(Locale.getDefault(), "%02d:%02d:%02d",
                s / 3600, (s % 3600) / 60, s % 60);
    }

    /** Distância em metros ou quilômetros. */
    public static String distancia(float metros) {
        if (metros >= 1000) {
            return String.format(Locale.getDefault(), "%.2f km", metros / 1000f);
        }
        return String.format(Locale.getDefault(), "%.0f m", metros);
    }

    /** Converte m/s para km/h. */
    public static String velocidade(float metrosPorSegundo) {
        return String.format(Locale.getDefault(), "%.1f km/h", metrosPorSegundo * 3.6f);
    }
}
