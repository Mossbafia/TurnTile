package com.example.turntile;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SwitchCompat;
import androidx.fragment.app.Fragment;

//The settings pop-up on the main menu
public class SettingsFragment extends Fragment {

    public static final String ACCOUNT_FILE = "turntile_account";
    public static final String LEVELS_FILE = "turntile_levels";
    public static final String KEY_SOUND_ENABLED = "sound_enabled";
    public static final String KEY_SHOW_HINTS = "show_hints";

    //Main menu function linking
    public interface Listener {
        void onSettingsClosed();

        void onProgressReset();
    }

    private Listener listener;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Listener) {
            listener = (Listener) context;
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        listener = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        SharedPreferences account = requireContext().getSharedPreferences(ACCOUNT_FILE, Context.MODE_PRIVATE);
        SharedPreferences levels = requireContext().getSharedPreferences(LEVELS_FILE, Context.MODE_PRIVATE);

        SwitchCompat switchSound = view.findViewById(R.id.switchSound);
        SwitchCompat switchHints = view.findViewById(R.id.switchHints);
        switchSound.setTrackTintList(null);
        switchSound.setThumbTintList(null);
        switchHints.setTrackTintList(null);
        switchHints.setThumbTintList(null);

        Button btnReset = view.findViewById(R.id.btnResetProgress);
        Button btnClose = view.findViewById(R.id.btnCloseSettings);

        switchSound.setChecked(account.getBoolean(KEY_SOUND_ENABLED, true));
        //music setting used to be for level hints, which were removed... lazy duct tape implementation
        switchHints.setChecked(account.getBoolean(KEY_SHOW_HINTS, true));

        switchSound.setOnCheckedChangeListener((button, checked) ->
                account.edit().putBoolean(KEY_SOUND_ENABLED, checked).apply());
        switchHints.setOnCheckedChangeListener((button, checked) ->
                account.edit().putBoolean(KEY_SHOW_HINTS, checked).apply());

        btnReset.setOnClickListener(v -> {
            AlertDialog dialog = new AlertDialog.Builder(requireContext())
                    .setTitle(R.string.reset_progress_title)
                    .setMessage(R.string.reset_progress_message)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.reset, (d, which) -> {
                        levels.edit().clear().apply();
                        Toast.makeText(requireContext(), R.string.progress_reset, Toast.LENGTH_SHORT).show();
                        if (listener != null) listener.onProgressReset();
                    })
                    .create();
            dialog.setOnShowListener(d -> DialogStyler.styleDestructive(requireContext(), dialog));
            dialog.show();
        });

        btnClose.setOnClickListener(v -> {
            if (listener != null) listener.onSettingsClosed();
        });

        switchHints.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (!switchHints.isChecked()) {
                    SoundPlayer.muteMusic();
                }else{
                    SoundPlayer.unmuteMusic(getContext());
                }
            }
        });
    }
}
