package com.example.eventease;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.view.SoundEffectConstants;
import android.view.View;

/**
 * Sound Effects Helper managing Touch Sounds (Tap Audio Feedback),
 * Success Sounds ("Tring"), and Event Reminders.
 */
public class SoundEffectsHelper {

    private static final String TAG = "SoundEffectsHelper";
    public static final String PREF_NAME = "EventEaseSoundPrefs";
    public static final String KEY_SOUND_ENABLED = "is_sound_enabled";
    public static final String KEY_TOUCH_SOUND_ENABLED = "is_touch_sound_enabled";

    private SoundEffectsHelper() {
    }

    public static boolean isSoundEnabled(Context context) {
        if (context == null) return true;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_SOUND_ENABLED, true);
    }

    public static boolean isTouchSoundEnabled(Context context) {
        if (context == null) return true;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        return prefs.getBoolean(KEY_TOUCH_SOUND_ENABLED, true);
    }

    public static void setSoundEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply();
    }

    public static void setTouchSoundEnabled(Context context, boolean enabled) {
        if (context == null) return;
        context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit().putBoolean(KEY_TOUCH_SOUND_ENABLED, enabled).apply();
    }

    /**
     * Plays a crisp touch/tap sound on every click when enabled in Settings.
     */
    public static void playTouchSound(Context context, View view) {
        if (!isTouchSoundEnabled(context)) return;

        try {
            if (view != null) {
                view.playSoundEffect(SoundEffectConstants.CLICK);
            } else if (context != null) {
                AudioManager audioManager = (AudioManager) context.getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
                if (audioManager != null) {
                    audioManager.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.7f);
                }
            }
        } catch (Throwable t) {
            try {
                ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_SYSTEM, 50);
                toneGen.startTone(ToneGenerator.TONE_PROP_BEEP2, 50);
            } catch (Throwable ignored) {
            }
        }
    }

    public static void playTouchSound(Context context) {
        playTouchSound(context, null);
    }

    /**
     * Sound: Success Sound ("Tring") played when user creates or saves an event.
     */
    public static void playSuccessTring(Context context) {
        if (!isSoundEnabled(context)) return;

        try {
            ToneGenerator toneGen = new ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80);
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, 200);
        } catch (Throwable t) {
            try {
                Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                MediaPlayer mp = MediaPlayer.create(context.getApplicationContext(), notificationUri);
                if (mp != null) {
                    mp.start();
                    mp.setOnCompletionListener(MediaPlayer::release);
                }
            } catch (Throwable ignored) {
            }
        }
    }

    public static boolean isMusicEnabled(Context context) {
        return false;
    }

    public static void setMusicEnabled(Context context, boolean enabled) {
        stopBackgroundMusic();
    }

    public static void playBackgroundMusic(Context context) {
        stopBackgroundMusic();
    }

    public static void pauseBackgroundMusic() {
        stopBackgroundMusic();
    }

    public static void stopBackgroundMusic() {
        // Background music removed
    }
}
