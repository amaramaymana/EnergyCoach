package com.example.energycoach.utils;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public final class UiUtils {

    private UiUtils() {
    }

    /**
     * Ajoute un padding égal aux barres système (statut et navigation).
     * Utile sur les appareils Android 15+ où l'affichage bord à bord est imposé.
     */
    public static void applySystemBarsPadding(View view) {
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}