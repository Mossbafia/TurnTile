package com.example.turntile;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

/**
 * Plays game sound effects with MediaPlayer when sound is enabled in Settings.
 * Add custom audio files to res/raw/ later and uncomment the play(...) calls below.
 */
public final class SoundPlayer {

    private SoundPlayer() {
    }

    public static void playRotate(Context context) {
        // Audio file goes here (e.g. play(context, R.raw.sfx_rotate);)
    }

    public static void playPlace(Context context) {
        // Audio file goes here (e.g. play(context, R.raw.sfx_place);)
    }

    public static void playConnect(Context context) {
        // Audio file goes here (e.g. play(context, R.raw.sfx_connect);)
    }

    public static void playWin(Context context) {
        // Audio file goes here (e.g. play(context, R.raw.sfx_win);)
    }

    private static void play(Context context, int soundResId) {
        SharedPreferences account = context.getSharedPreferences(
                SettingsFragment.ACCOUNT_FILE, Context.MODE_PRIVATE);
        if (!account.getBoolean(SettingsFragment.KEY_SOUND_ENABLED, true)) {
            return;
        }
        MediaPlayer player = MediaPlayer.create(context.getApplicationContext(), soundResId);
        if (player == null) {
            return;
        }
        player.setOnCompletionListener(MediaPlayer::release);
        player.start();
    }
}
