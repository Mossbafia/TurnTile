package com.example.turntile;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

import androidx.annotation.NonNull;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ProcessLifecycleOwner;

//handle music and sound effects
public final class SoundPlayer {

    static MediaPlayer musicplayer = null;

    private SoundPlayer() {
    }

    static void startMusic(Context context){
        if (musicplayer == null){musicplayer = MediaPlayer.create(context, R.raw.tileloop);
            musicplayer.setLooping(true);}
        musicplayer.setVolume(1f, 1f);

        //Junk that detects when the app is opened / closed so the music doesn't keep playing while youre not in it
        ProcessLifecycleOwner.get().getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                if (musicplayer != null && !musicplayer.isPlaying()) {
                    musicplayer.start();
                }
            }

            @Override
            public void onStop(@NonNull LifecycleOwner owner) {
                if (musicplayer != null && musicplayer.isPlaying()) {
                    musicplayer.pause();
                }
            }
        });
    }

    static void muteMusic(){
        musicplayer.setVolume(0,0);
    }

    static void unmuteMusic(Context context){
        if (musicplayer == null){musicplayer = MediaPlayer.create(context, R.raw.tileloop);
            musicplayer.setLooping(true);
            musicplayer.start();}
        musicplayer.setVolume(1f,1f);
    }

    static void play(Context context, int soundResId) {
        SharedPreferences account = context.getSharedPreferences(
                SettingsFragment.ACCOUNT_FILE, Context.MODE_PRIVATE);
        System.out.println(account.getBoolean(SettingsFragment.KEY_SOUND_ENABLED, true));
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
