package com.example.eventease;

import android.view.MotionEvent;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Base Activity for EventEase.
 * Overrides dispatchTouchEvent to guarantee 100% touch sound audio feedback
 * on EVERY SINGLE TAP, CLICK, BUTTON, CHIP, AND CARD across every screen in the app.
 */
public class EventEaseBaseActivity extends AppCompatActivity {

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev != null && ev.getAction() == MotionEvent.ACTION_DOWN) {
            SoundEffectsHelper.playTouchSound(this);
        }
        return super.dispatchTouchEvent(ev);
    }
}
