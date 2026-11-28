package com.wmgdg.android1deskclock;

import android.app.Activity;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class ClockActivity extends Activity {
    private ClockView clockView;
    private Button modeButton;
    private Button fullscreenButton;
    private boolean fullscreen;
    private final Handler handler = new Handler();

    private final Runnable ticker = new Runnable() {
        public void run() {
            if (clockView != null) {
                clockView.invalidate();
                handler.postDelayed(this, 1000);
            }
        }
    };

    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xff000000);

        clockView = new ClockView(this);
        layout.addView(clockView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.FILL_PARENT, 0, 1.0f));

        modeButton = new Button(this);
        modeButton.setText("Switch digital / analog");
        modeButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                clockView.toggleMode();
            }
        });
        layout.addView(modeButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.FILL_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        fullscreenButton = new Button(this);
        fullscreenButton.setText("Full screen");
        fullscreenButton.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                setFullscreen(true);
            }
        });
        layout.addView(fullscreenButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.FILL_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(layout);
        updateControls();
    }

    private void updateControls() {
        if (modeButton == null || fullscreenButton == null) {
            return;
        }
        if (fullscreen) {
            modeButton.setVisibility(View.GONE);
            fullscreenButton.setVisibility(View.GONE);
        } else {
            modeButton.setVisibility(View.VISIBLE);
            int orientation = getResources().getConfiguration().orientation;
            fullscreenButton.setVisibility(
                    orientation == Configuration.ORIENTATION_LANDSCAPE
                            ? View.VISIBLE : View.GONE);
        }
    }

    private void setFullscreen(boolean enabled) {
        fullscreen = enabled;
        if (enabled) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            setModernImmersiveFlags();
        } else {
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            setModernSystemUiFlags(0);
        }
        updateControls();
    }

    /* Use reflection so the app still loads on Android releases before API 14. */
    private void setModernImmersiveFlags() {
        int flags = 0;
        flags |= getViewFlag("SYSTEM_UI_FLAG_HIDE_NAVIGATION");
        flags |= getViewFlag("SYSTEM_UI_FLAG_FULLSCREEN");
        flags |= getViewFlag("SYSTEM_UI_FLAG_IMMERSIVE_STICKY");
        setModernSystemUiFlags(flags);
    }

    private int getViewFlag(String name) {
        try {
            Field field = View.class.getField(name);
            return field.getInt(null);
        } catch (Exception ignored) {
            return 0;
        }
    }

    private void setModernSystemUiFlags(int flags) {
        try {
            Method method = View.class.getMethod("setSystemUiVisibility",
                    new Class[] { Integer.TYPE });
            method.invoke(getWindow().getDecorView(), new Object[] {
                    Integer.valueOf(flags) });
        } catch (Exception ignored) {
            // Android 1.0 has no system UI visibility API.
        }
    }

    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (fullscreen) {
            setFullscreen(false);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    protected void onResume() {
        super.onResume();
        handler.removeCallbacks(ticker);
        handler.post(ticker);
    }

    protected void onPause() {
        handler.removeCallbacks(ticker);
        super.onPause();
    }
}
