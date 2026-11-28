package com.meldi.live;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import java.util.Random;

public class MeldiWallpaperService extends WallpaperService {

    @Override
    public Engine onCreateEngine() {
        return new MeldiEngine();
    }

    private class MeldiEngine extends Engine {

        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Random random = new Random();
        private boolean visible = false;
        private float[] x = new float[45];
        private float[] y = new float[45];
        private int width, height;

        MeldiEngine() {
            for (int i = 0; i < 45; i++) {
                x[i] = random.nextFloat();
                y[i] = random.nextFloat();
            }
        }

        private final Runnable drawRunner = new Runnable() {
            @Override
            public void run() {
                drawFrame();
            }
        };

        @Override
        public void onSurfaceChanged(SurfaceHolder holder,
                int format, int w, int h) {
            super.onSurfaceChanged(holder, format, w, h);
            width = w;
            height = h;
            drawFrame();
        }

        @Override
        public void onVisibilityChanged(boolean isVisible) {
            visible = isVisible;
            if (visible) {
                drawFrame();
            } else {
                handler.removeCallbacks(drawRunner);
            }
        }

        private void drawFrame() {
            handler.removeCallbacks(drawRunner);

            if (!visible || width == 0 || height == 0) return;

            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;

            try {
                canvas = holder.lockCanvas();
                if (canvas != null) {
                    canvas.drawColor(Color.rgb(8, 7, 15));

                    paint.setColor(Color.rgb(255, 190, 50));
                    paint.setTextSize(75);
                    paint.setTextAlign(Paint.Align.CENTER);
                    canvas.drawText("MELDI", width / 2f, height * 0.48f, paint);

                    paint.setTextSize(25);
                    paint.setColor(Color.WHITE);
                    canvas.drawText("LIVE WALLPAPER",
                            width / 2f, height * 0.53f, paint);

                    paint.setColor(Color.rgb(255, 190, 50));
                    for (int i = 0; i < 45; i++) {
                        float px = x[i] * width;
                        float py = y[i] * height;

                        canvas.drawCircle(px, py, 3, paint);

                        y[i] -= 0.0015f;
                        if (y[i] < 0) y[i] = 1;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }

            handler.postDelayed(drawRunner, 40);
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(drawRunner);
            super.onSurfaceDestroyed(holder);
        }

        @Override
        public void onDestroy() {
            visible = false;
            handler.removeCallbacks(drawRunner);
            super.onDestroy();
        }
    }
}
