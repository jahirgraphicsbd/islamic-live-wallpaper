
package com.jahirgraphicsbd.islamicwallpaper;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.ViewGroup;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    private SharedPreferences preferences;
    private Button languageButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferences = getSharedPreferences("WallpaperSettings", MODE_PRIVATE);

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

        languageButton = new Button(this);
        updateLanguageButton();

        languageButton.setOnClickListener(v -> {
            String current = preferences.getString("language", "en");
            String next = current.equals("en") ? "bn" : "en";

            preferences.edit()
                    .putString("language", next)
                    .apply();

            updateLanguageButton();
        });

        Button wallpaperButton = new Button(this);
        wallpaperButton.setText("Set Live Wallpaper");

        wallpaperButton.setOnClickListener(v -> {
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

        layout.addView(languageButton,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));

        layout.addView(wallpaperButton,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                ));

        setContentView(layout);
    }

    private void updateLanguageButton() {
        String language = preferences.getString("language", "en");

        if (language.equals("bn")) {
            languageButton.setText("ভাষা পরিবর্তন করুন: বাংলা");
        } else {
            languageButton.setText("Change Language: English");
        }
    }
}
