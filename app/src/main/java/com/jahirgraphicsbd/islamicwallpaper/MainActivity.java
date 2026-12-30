package com.jahirgraphicsbd.islamicwallpaper;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.EditText;
import android.view.Gravity;
import android.graphics.Color;

public class MainActivity extends Activity {
    private SharedPreferences preferences;
    private Button languageButton, themeButton, prohibitedButton, nameButton;
    private final String[] themeNames = {
        "Emerald Green + Gold", "Cream + Black", "Light Pink + Navy Blue",
        "Navy Blue + Gold", "Matte Black + Silver", "Sage Green + Dark Olive"
    };

    @Override protected void onCreate(Bundle savedInstanceState) {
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
            String next = preferences.getString("language", "en").equals("en") ? "bn" : "en";
            preferences.edit().putString("language", next).apply();
            updateLanguageButton();
            updateProhibitedButton();
        });

        themeButton = new Button(this);
        updateThemeButton();
        themeButton.setOnClickListener(v -> showThemeDialog());

        nameButton = new Button(this);
        updateNameButton();
        nameButton.setOnClickListener(v -> showNameDialog());

        prohibitedButton = new Button(this);
        updateProhibitedButton();
        prohibitedButton.setOnClickListener(v ->
                startActivity(new Intent(this, ProhibitedTimesActivity.class)));

        Button wallpaperButton = new Button(this);
        wallpaperButton.setText("Set Live Wallpaper");
        wallpaperButton.setOnClickListener(v -> {
            Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, IslamicWallpaperService.class));
            startActivity(intent);
        });

        layout.addView(title);
        layout.addView(languageButton);
        layout.addView(themeButton);
        layout.addView(nameButton);
        layout.addView(prohibitedButton);
        layout.addView(wallpaperButton);
        setContentView(layout);
    }

    private void updateNameButton() {
        String name = preferences.getString("owner_name", "MD. JAHIRUL ISLAM");
        nameButton.setText("Change Display Name: " + name);
    }
    private void showNameDialog() {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(preferences.getString("owner_name", "MD. JAHIRUL ISLAM"));
        input.setSelection(input.getText().length());
        new AlertDialog.Builder(this).setTitle("Wallpaper Display Name")
                .setMessage("Enter the name to show at the top of your wallpaper.")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        preferences.edit().putString("owner_name", name).apply();
                        updateNameButton();
                    }
                }).setNegativeButton("Cancel", null).show();
    }
    private void updateLanguageButton() {
        languageButton.setText(preferences.getString("language", "en").equals("bn")
                ? "ভাষা পরিবর্তন করুন: বাংলা" : "Change Language: English");
    }
    private void updateProhibitedButton() {
        prohibitedButton.setText(preferences.getString("language", "en").equals("bn")
                ? "নামাজের নিষিদ্ধ সময়" : "Prohibited Prayer Times");
    }
    private void updateThemeButton() {
        int selected = Math.max(0, Math.min(5, preferences.getInt("theme", 0)));
        themeButton.setText("Change Color Theme: " + themeNames[selected]);
    }
    private void showThemeDialog() {
        int selected = Math.max(0, Math.min(5, preferences.getInt("theme", 0)));
        new AlertDialog.Builder(this).setTitle("Choose Color Theme")
                .setSingleChoiceItems(themeNames, selected, (dialog, which) -> {
                    preferences.edit().putInt("theme", which).apply();
                    updateThemeButton();
                    dialog.dismiss();
                }).setNegativeButton("Cancel", null).show();
    }
}