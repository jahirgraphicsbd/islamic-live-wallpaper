package com.jahirgraphicsbd.islamicwallpaper;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class IslamicWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new ClockEngine();
    }

    private class ClockEngine extends Engine {

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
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

                canvas.drawColor(Color.rgb(0, 62, 55));

                paint.setColor(Color.rgb(212, 175, 55));
                paint.setTextAlign(Paint.Align.CENTER);
                paint.setTypeface(Typeface.create(
                        "sans-serif-light", Typeface.NORMAL));

                paint.setTextSize(width * 0.15f);

                String time = new SimpleDateFormat(
                        "hh:mm:ss a", Locale.ENGLISH
                ).format(new Date());

                canvas.drawText(
                        time,
                        width / 2f,
                        height * 0.43f,
                        paint
                );

                paint.setTextSize(width * 0.045f);

                String date = new SimpleDateFormat(
                        "EEEE, dd MMMM yyyy", Locale.ENGLISH
                ).format(new Date());

                canvas.drawText(
                        date,
                        width / 2f,
                        height * 0.50f,
                        paint
                );

                paint.setTextSize(width * 0.055f);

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
