
package com.jahirgraphicsbd.islamicwallpaper;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.content.SharedPreferences;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IslamicWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new ClockEngine();
    }

    private class ClockEngine extends Engine {

        private final Handler handler =
                new Handler(Looper.getMainLooper());

        private final Paint paint =
                new Paint(Paint.ANTI_ALIAS_FLAG);

        private boolean visible = false;

        private final Runnable drawRunnable = new Runnable() {
            @Override
            public void run() {
                drawClock();

                if (visible) {
                    handler.postDelayed(this, 1000);
                }
            }
        };

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            handler.removeCallbacks(drawRunnable);

            if (visible) {
                drawRunnable.run();
            }
        }

        @Override
        public void onSurfaceChanged(
                SurfaceHolder holder,
                int format,
                int width,
                int height) {

            super.onSurfaceChanged(holder, format, width, height);

            if (visible) {
                drawClock();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(drawRunnable);
            super.onSurfaceDestroyed(holder);
        }

        private void drawClock() {

            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();

                if (canvas == null) return;

                int width = canvas.getWidth();
                int height = canvas.getHeight();

                SharedPreferences preferences =
                        getSharedPreferences(
                                "WallpaperSettings",
                                MODE_PRIVATE
                        );

                String language =
                        preferences.getString("language", "en");

                int theme =
                        preferences.getInt("theme", 0);

                Locale locale;

                if (language.equals("bn")) {
                    locale = new Locale("bn", "BD");
                } else {
                    locale = Locale.ENGLISH;
                }

                // Color themes

                int backgroundColor;
                int textColor;

                switch (theme) {

                    case 1:
                        // Cream + Black
                        backgroundColor = Color.rgb(242, 232, 213);
                        textColor = Color.rgb(23, 23, 23);
                        break;

                    case 2:
                        // Light Pink + Navy Blue
                        backgroundColor = Color.rgb(245, 220, 229);
                        textColor = Color.rgb(23, 43, 77);
                        break;

                    case 3:
                        // Navy Blue + Gold
                        backgroundColor = Color.rgb(23, 43, 77);
                        textColor = Color.rgb(232, 201, 120);
                        break;

                    case 4:
                        // Matte Black + Silver
                        backgroundColor = Color.rgb(40, 40, 40);
                        textColor = Color.rgb(232, 232, 232);
                        break;

                    case 5:
                        // Sage Green + Dark Olive
                        backgroundColor = Color.rgb(230, 232, 220);
                        textColor = Color.rgb(82, 96, 68);
                        break;

                    default:
                        // Emerald Green + Gold
                        backgroundColor = Color.rgb(0, 62, 55);
                        textColor = Color.rgb(212, 175, 55);
                        break;
                }

                canvas.drawColor(backgroundColor);

                Date now = new Date();

                // Digital clock

                paint.setColor(textColor);
                paint.setTextAlign(Paint.Align.CENTER);

                paint.setTypeface(
                        Typeface.create(
                                "sans-serif-light",
                                Typeface.NORMAL
                        )
                );

                paint.setTextSize(width * 0.15f);

                String time = new SimpleDateFormat(
                        "hh:mm:ss a",
                        locale
                ).format(now);

                canvas.drawText(
                        time,
                        width / 2f,
                        height * 0.43f,
                        paint
                );

                // Date

                paint.setTextSize(width * 0.045f);

                String date = new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy",
                        locale
                ).format(now);

                canvas.drawText(
                        date,
                        width / 2f,
                        height * 0.50f,
                        paint
                );

                // Bismillah

                paint.setTextSize(width * 0.055f);

                paint.setTypeface(
                        Typeface.create(
                                "sans-serif",
                                Typeface.NORMAL
                        )
                );

                canvas.drawText(
                        "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                        width / 2f,
                        height * 0.57f,
                        paint
                );

            } catch (Exception e) {
                e.printStackTrace();

            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
        }
    }
}
