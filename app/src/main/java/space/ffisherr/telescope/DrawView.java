package space.ffisherr.telescope;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import androidx.annotation.NonNull;

import java.util.Locale;

public class DrawView extends SurfaceView implements SurfaceHolder.Callback {

    private DrawThread drawThread;

    public DrawView(Context context, AttributeSet attributeSet) {
        super(context);
        getHolder().addCallback(this);
    }


    @Override
    public void surfaceCreated(@NonNull SurfaceHolder holder) {
        drawThread = new DrawThread(getHolder());
        drawThread.setRunning(true);
        drawThread.start();
    }

    @Override
    public void surfaceChanged(@NonNull SurfaceHolder holder, int format, int width, int height) {

    }

    @Override
    public void surfaceDestroyed(@NonNull SurfaceHolder holder) {
        boolean retry = true;
        drawThread.setRunning(false);
        while (retry) {
            try {
                drawThread.join();
                retry = false;
            } catch (InterruptedException e) {
                System.err.println(e.getMessage());
            }
        }
    }

    class DrawThread extends Thread {
        private boolean running = false;
        private SurfaceHolder surfaceHolder;

        public DrawThread(SurfaceHolder surfaceHolder) {
            this.surfaceHolder = surfaceHolder;
        }

        public void setRunning(boolean running) {
            this.running = running;
        }

        @Override
        public void run() {
            Canvas canvas;
            while (running) {
                canvas = null;
                try {
                    canvas = surfaceHolder.lockCanvas(null);
                    if (canvas == null) {
                        continue;
                    }
                    drawMap(canvas);
                } finally {
                    if (canvas != null) {
                        surfaceHolder.unlockCanvasAndPost(canvas);
                    }
                }
            }
        }

        private void drawMap(Canvas canvas) {
            final int width = getWidth();
            final int height = getHeight();
            final float radius = height / 3f;
            final float cx = width / 2f;
            final float cy = height / 2f;
            final Paint paint = createDefaultPaint(Color.BLUE);
            canvas.drawColor(Color.WHITE);
            canvas.drawCircle(cx, cy, radius, paint);
            drawLine(canvas, cx, cy, radius);
        }

        private void drawLine(Canvas canvas, float startX, float startY, float length) {
            final Paint paint = createDefaultPaint(Color.YELLOW);
            paint.setStrokeWidth(20);
            canvas.drawLine(startX, startY, startX, startY - length, paint);
        }

        private Paint createDefaultPaint(int color) {
            final Paint paint = new Paint();
            paint.setColor(color);
            paint.setStrokeWidth(5);
            paint.setStyle(Paint.Style.FILL);
            paint.setAntiAlias(true);
            return paint;
        }

    }

}
