package com.example.energycoach.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

import com.example.energycoach.R;

/**
 * Écran provisoire réutilisable. Chaque fragment fils fournit son titre et sa description.
 * Il sera remplacé par le vrai écran dans la phase correspondante.
 */
public abstract class PlaceholderFragment extends Fragment {

    @StringRes
    protected abstract int getTitleRes();

    @StringRes
    protected abstract int getSubtitleRes();

    /** Texte du bouton d'action optionnel (0 = pas de bouton). */
    @StringRes
    protected int getActionTextRes() {
        return 0;
    }

    protected void onActionClick() {
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_placeholder, container, false);

        ((TextView) view.findViewById(R.id.textPlaceholderTitle)).setText(getTitleRes());
        ((TextView) view.findViewById(R.id.textPlaceholderSubtitle)).setText(getSubtitleRes());

        Button button = view.findViewById(R.id.buttonPlaceholderAction);
        if (getActionTextRes() != 0) {
            button.setText(getActionTextRes());
            button.setVisibility(View.VISIBLE);
            button.setOnClickListener(v -> onActionClick());
        } else {
            button.setVisibility(View.GONE);
        }
        return view;
    }
}