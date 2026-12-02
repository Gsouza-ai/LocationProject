package com.example.locationproject;

import android.content.Context;
import android.content.SharedPreferences;

import com.google.android.gms.maps.GoogleMap;

/**
 * Guarda e aplica as configurações do app (tipo de mapa e forma de navegação).
 * Os valores ficam em SharedPreferences, então valem para todas as atividades.
 */
public final class Configuracoes {

    private static final String PREFS = "configuracoes";
    private static final String CHAVE_TIPO_MAPA = "tipo_mapa";
    private static final String CHAVE_NAVEGACAO = "navegacao";

    // Tipo de mapa (padrão: vetorial)
    public static final int MAPA_VETORIAL = 0;
    public static final int MAPA_SATELITE = 1;

    // Forma de navegação (padrão: North Up)
    public static final int NAV_NORTH_UP = 0;
    public static final int NAV_COURSE_UP = 1;

    private Configuracoes() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static int getTipoMapa(Context context) {
        return prefs(context).getInt(CHAVE_TIPO_MAPA, MAPA_VETORIAL);
    }

    public static void setTipoMapa(Context context, int tipo) {
        prefs(context).edit().putInt(CHAVE_TIPO_MAPA, tipo).apply();
    }

    public static int getNavegacao(Context context) {
        return prefs(context).getInt(CHAVE_NAVEGACAO, NAV_NORTH_UP);
    }

    public static void setNavegacao(Context context, int navegacao) {
        prefs(context).edit().putInt(CHAVE_NAVEGACAO, navegacao).apply();
    }

    /** Aplica ao mapa o tipo escolhido na tela de configuração. */
    public static void aplicarTipoMapa(Context context, GoogleMap mapa) {
        if (getTipoMapa(context) == MAPA_SATELITE) {
            mapa.setMapType(GoogleMap.MAP_TYPE_SATELLITE);
        } else {
            mapa.setMapType(GoogleMap.MAP_TYPE_NORMAL);
        }
    }
}
