package com.wmgdg.android1deskclock;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;

public class ClockActivity extends Activity {
    private ClockView clockView;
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

        getWindow().addFlags(
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(0xff000000);

        clockView = new ClockView(this);
        layout.addView(clockView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.FILL_PARENT, 0, 1.0f));

        Button toggle = new Button(this);
        toggle.setText("Switch digital / analog");
        toggle.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                clockView.toggleMode();
            }
        });

        layout.addView(toggle, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.FILL_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));

        setContentView(layout);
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
