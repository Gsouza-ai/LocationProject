package com.example.locationproject;

import android.view.View;
import android.view.ViewGroup;

import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Afasta os painéis sobrepostos ao mapa das barras do sistema (status e navegação),
 * já que o app desenha de borda a borda (edge-to-edge).
 */
public final class InsetsUtil {

    private InsetsUtil() {
    }

    public static void aplicar(View raiz, final View topo, final View base) {
        // topo ou base podem ser null quando a tela não tem painel naquela borda
        final int margemTopo = topo == null ? 0
                : ((ViewGroup.MarginLayoutParams) topo.getLayoutParams()).topMargin;
        final int margemBase = base == null ? 0
                : ((ViewGroup.MarginLayoutParams) base.getLayoutParams()).bottomMargin;
        ViewCompat.setOnApplyWindowInsetsListener(raiz, new OnApplyWindowInsetsListener() {
            @Override
            public WindowInsetsCompat onApplyWindowInsets(View v, WindowInsetsCompat insets) {
                Insets barras = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                if (topo != null) {
                    ((ViewGroup.MarginLayoutParams) topo.getLayoutParams()).topMargin =
                            margemTopo + barras.top;
                    topo.requestLayout();
                }
                if (base != null) {
                    ((ViewGroup.MarginLayoutParams) base.getLayoutParams()).bottomMargin =
                            margemBase + barras.bottom;
                    base.requestLayout();
                }
                return insets;
            }
        });
    }
}
