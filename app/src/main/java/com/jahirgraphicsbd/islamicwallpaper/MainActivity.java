package com.jahirgraphicsbd.islamicwallpaper;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;
import android.view.ViewGroup;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(0, 62, 55));

        TextView title = new TextView(this);
        title.setText("Islamic Live Clock");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(212, 175, 55));
        title.setGravity(Gravity.CENTER);

        Button button = new Button(this);
        button.setText("Set Live Wallpaper");

        button.setOnClickListener(v -> {
            Intent intent = new Intent(
                WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER
            );

            intent.putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                new ComponentName(
                    this,
                    IslamicWallpaperService.class
                )
            );

            startActivity(intent);
        });

        layout.addView(title);

        layout.addView(button, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        setContentView(layout);
    }
}
