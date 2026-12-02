
package com.example.findprofessionals;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.media.SoundPool;
import android.os.SystemClock;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class AnimationClass extends SurfaceView implements Runnable {

    private volatile boolean isRunning = false;
    private Thread animationThread;

    private final SurfaceHolder holder = getHolder();

    // Colors
    private static final int BACKGROUND = Color.rgb(245, 247, 252);
    private static final int PRIMARY = Color.rgb(120, 101, 232);
    private static final int SECONDARY = Color.rgb(108, 92, 231);
    private static final int DARK = Color.rgb(33, 27, 58);
    private static final int GREY = Color.rgb(135, 146, 168);
    private static final int LIGHT_PURPLE = Color.rgb(238, 233, 255);
    private static final int BORDER = Color.rgb(233, 229, 250);
    private static final int WHITE = Color.WHITE;
    private static final int GREEN = Color.rgb(63, 176, 139);

    // Paint
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // Professional profile images
    private Bitmap personWithCamera;
    private Bitmap smilingPerson;

    // Sound
    private SoundPool soundPool;
    private int soundId;
    private boolean soundLoaded = false;
    private boolean soundPlayed = false;

    // Animation
    private long startTime;
    private static final long ANIMATION_DURATION = 7000;

    private float density;

    public AnimationClass(Context context) {
        super(context);

        density = getResources().getDisplayMetrics().density;

        // Load existing images
        personWithCamera = BitmapFactory.decodeResource(getResources(), R.raw.person_with_camera);

        smilingPerson = BitmapFactory.decodeResource(getResources(), R.raw.smile_persone);

        // Load sound
        soundPool = new SoundPool.Builder().setMaxStreams(20).build();

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> {
            if (status == 0) {
                soundLoaded = true;
            }
        });

        soundId = soundPool.load(context, R.raw.ding_at_the_start, 1);

        setFocusable(true);
    }

    // Convert dp to pixels
    private float dp(float value) {
        return value;
    }

    // Start animation
    public synchronized void Start_Animation() {

        if (animationThread != null && animationThread.isAlive()) {
            return;
        }

        isRunning = true;
        startTime = SystemClock.uptimeMillis();

        soundPlayed = false;

        animationThread = new Thread(this);
        animationThread.start();
    }

    // Stop animation
    public synchronized void Cancel_Animation() {
        isRunning = false;
    }

    @Override
    public void run() {

        while (isRunning) {

            if (!holder.getSurface().isValid()) {
                sleepFrame();
                continue;
            }

            Canvas canvas = null;

            try {

                canvas = holder.lockCanvas();

                if (canvas != null) {

                    float width = canvas.getWidth() / density;
                    float height = canvas.getHeight() / density;

                    canvas.save();
                    canvas.scale(density, density);

                    long elapsed = SystemClock.uptimeMillis() - startTime;

                    drawBackground(canvas, width, height);

                    drawLogo(canvas, width, height, elapsed);

                    drawTitle(canvas, width, height, elapsed);

                    drawProfessionalCards(canvas, width, height, elapsed);

                    drawFooter(canvas, width, height, elapsed);

                    canvas.restore();
                }

            } finally {

                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }

            sleepFrame();
        }
    }

    private void sleepFrame() {
        try {
            Thread.sleep(16);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            isRunning = false;
        }
    }

    // Smooth animation between 0 and 1
    private float smooth(float value) {

        value = Math.max(0, Math.min(1, value));

        return value * value * (3 - 2 * value);
    }
    // Fast animation with a small overshoot
    private float easeOutBack(float value) {
        value = Math.max(0, Math.min(1, value));

        float c1 = 1.70158f;
        float c3 = c1 + 1;

        return 1 + c3 * (float) Math.pow(value - 1, 3)
                + c1 * (float) Math.pow(value - 1, 2);
    }

    // Keep alpha between 0 and 1
    private float clamp(float value) {
        return Math.max(0, Math.min(1, value));
    }

    // Background
    private void drawBackground(
            Canvas canvas, float width, float height) {

        canvas.drawColor(BACKGROUND);

        paint.clearShadowLayer();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(239, 235, 255));

        canvas.drawCircle(
                width * 0.9f,
                height * 0.15f,
                dp(100),
                paint);

        paint.setColor(Color.rgb(237, 243, 255));

        canvas.drawCircle(
                width * 0.08f,
                height * 0.78f,
                dp(85),
                paint);
    }

    // Logo
    private void drawLogo(Canvas canvas, float width, float height, long elapsed) {

        float progress = easeOutBack(elapsed / 1000f);

        if (progress <= 0) return;

        float centerX = width / 2;
        float centerY = height * 0.25f;

        float radius = dp(38) * progress;

        paint.setAlpha(255);
        paint.setColor(PRIMARY);
        paint.setStyle(Paint.Style.FILL);

        canvas.drawCircle(centerX, centerY, radius, paint);

        // Search icon
        paint.setColor(WHITE);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(3.5f));
        paint.setStrokeCap(Paint.Cap.ROUND);

        canvas.drawCircle(
                centerX - dp(4),
                centerY - dp(4),
                dp(11),
                paint);

        canvas.drawLine(
                centerX + dp(4),
                centerY + dp(4),
                centerX + dp(14),
                centerY + dp(14),
                paint);

        paint.setStyle(Paint.Style.FILL);
    }

    // Main title
    private void drawTitle(
            Canvas canvas, float width, float height, long elapsed) {

        float progress = smooth((elapsed - 500) / 1000f);

        if (progress <= 0) return;

        float centerX = width / 2;
        float y = height * 0.25f + dp(65);

        paint.setAlpha((int) (255 * progress));
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(
                Typeface.DEFAULT, Typeface.BOLD));

        paint.setTextSize(dp(25));
        paint.setColor(DARK);

        canvas.drawText(
                "FindProfessionals",
                centerX,
                y,
                paint);

        paint.setTypeface(Typeface.DEFAULT);
        paint.setTextSize(dp(13));
        paint.setColor(GREY);

        canvas.drawText(
                "Find the right person for every job.",
                centerX,
                y + dp(27),
                paint);

        paint.setAlpha(255);
    }

    // Professional cards
    private void drawProfessionalCards(Canvas canvas, float width, float height, long elapsed) {

        // First card appears quickly
        float progress = easeOutBack((elapsed - 1300) / 450f);

        if (progress <= 0) return;

        float centerX = width / 2;

        float cardWidth = Math.min(width - dp(48), dp(310));
        float cardHeight = dp(82);

        float startY = height * 0.52f;

        // Bigger movement from below
        float offset = dp(65) * (1 - progress);

        drawProfileCard(
                canvas,
                centerX,
                startY + offset,
                cardWidth,
                cardHeight,
                personWithCamera,
                "Professional",
                "Available for your needs",
                4.9f,
                progress
        );

        // Second card appears shortly after
        float secondProgress =
                easeOutBack((elapsed - 1750) / 450f);

        if (secondProgress > 0) {

            drawProfileCard(
                    canvas,
                    centerX,
                    startY + cardHeight + dp(14)
                            + dp(65) * (1 - secondProgress),
                    cardWidth,
                    cardHeight,
                    smilingPerson,
                    "Verified Specialist",
                    "Trusted by customers",
                    5.0f,
                    secondProgress
            );
        }

        // Play sound when cards appear
        if (progress > 0.5f && !soundPlayed) {

            if (soundLoaded) {
                soundPool.play(soundId, 1.0f, 1.0f, 1, 0, 1);
            }

            soundPlayed = true;
        }
    }

    private void drawRoundedBitmap(
            Canvas canvas,
            Bitmap bitmap,
            RectF destination,
            float radius,
            int alpha) {

        if (bitmap == null || bitmap.isRecycled()) return;

        int bitmapWidth = bitmap.getWidth();
        int bitmapHeight = bitmap.getHeight();

        float destinationRatio =
                destination.width() / destination.height();

        float bitmapRatio =
                (float) bitmapWidth / bitmapHeight;

        Rect source;

        // Crop the image from the center without stretching
        if (bitmapRatio > destinationRatio) {

            int cropWidth = (int) (bitmapHeight * destinationRatio);
            int left = (bitmapWidth - cropWidth) / 2;

            source = new Rect(
                    left,
                    0,
                    left + cropWidth,
                    bitmapHeight
            );

        } else {

            int cropHeight = (int) (bitmapWidth / destinationRatio);
            int top = (bitmapHeight - cropHeight) / 2;

            source = new Rect(
                    0,
                    top,
                    bitmapWidth,
                    top + cropHeight
            );
        }

        Path clipPath = new Path();

        clipPath.addRoundRect(
                destination,
                radius,
                radius,
                Path.Direction.CW
        );

        canvas.save();
        canvas.clipPath(clipPath);

        paint.setAlpha(alpha);
        paint.setStyle(Paint.Style.FILL);
        paint.setFilterBitmap(true);

        canvas.drawBitmap(
                bitmap,
                source,
                destination,
                paint
        );

        canvas.restore();
    }

    private void drawProfileCard(Canvas canvas, float centerX, float centerY, float cardWidth, float cardHeight, Bitmap image, String name, String description, float rating, float alpha) {

        float left = centerX - cardWidth / 2;
        float top = centerY;

        float visible = clamp(alpha);

        // Small rotation while entering
        float rotation = (1 - visible) * 7f;

        // Slight zoom effect
        float scale = 0.88f + 0.12f * visible;

        canvas.save();

        canvas.translate(centerX, centerY);
        canvas.rotate(rotation);
        canvas.scale(scale, scale);
        canvas.translate(-centerX, -centerY);

        RectF card = new RectF(
                left, top,
                left + cardWidth,
                top + cardHeight);

        paint.setAlpha((int) (255 * visible));
        paint.setColor(WHITE);
        paint.setStyle(Paint.Style.FILL);

        canvas.drawRoundRect(card, dp(19), dp(19), paint);

        paint.setColor(BORDER);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(1));

        canvas.drawRoundRect(
                card, dp(19), dp(19), paint);

        paint.setStyle(Paint.Style.FILL);

        // Profile image
        float imageSize = dp(52);

        RectF imageRect = new RectF(
                left + dp(14),
                top + dp(15),
                left + dp(14) + imageSize,
                top + dp(15) + imageSize);

        paint.setColor(LIGHT_PURPLE);

        canvas.drawRoundRect(
                imageRect, dp(15), dp(15), paint);

        drawRoundedBitmap(
                canvas,
                image,
                imageRect,
                dp(15),
                (int) (255 * visible)
        );

        // Name
        paint.setAlpha((int) (255 * visible));
        paint.setColor(DARK);
        paint.setTextSize(dp(14));
        paint.setTypeface(Typeface.create(
                Typeface.DEFAULT, Typeface.BOLD));
        paint.setTextAlign(Paint.Align.LEFT);

        float textX = left + dp(84);

        canvas.drawText(
                name,
                textX,
                top + dp(35),
                paint);

        // Description
        paint.setColor(GREY);
        paint.setTextSize(dp(10));
        paint.setTypeface(Typeface.DEFAULT);

        canvas.drawText(
                description,
                textX,
                top + dp(54),
                paint);

        // Rating
        paint.setColor(PRIMARY);
        paint.setTextSize(dp(11));
        paint.setTypeface(Typeface.create(
                Typeface.DEFAULT, Typeface.BOLD));

        paint.setTextAlign(Paint.Align.RIGHT);

        canvas.drawText(
                "★ " + rating,
                left + cardWidth - dp(14),
                top + dp(32),
                paint);

        paint.setAlpha(255);
        paint.setTextAlign(Paint.Align.LEFT);

        canvas.restore();
    }

    // Final message
    private void drawFooter(Canvas canvas, float width, float height, long elapsed) {

        float progress = easeOutBack((elapsed - 2800) / 600f);

        if (progress <= 0) return;

        float centerX = width / 2;
        float y = height * 0.52f + dp(88) * 2 + dp(48);

        // Success circle
        paint.setAlpha((int) (255 * progress));
        paint.setColor(Color.rgb(228, 245, 240));
        paint.setStyle(Paint.Style.FILL);

        canvas.drawCircle(
                centerX, y, dp(15) * progress, paint);

        // Checkmark
        paint.setColor(GREEN);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(dp(2.5f));
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        Path check = new Path();

        check.moveTo(centerX - dp(6), y);
        check.lineTo(centerX - dp(1), y + dp(5));
        check.lineTo(centerX + dp(7), y - dp(5));

        canvas.drawPath(check, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTypeface(Typeface.create(
                Typeface.DEFAULT, Typeface.BOLD));

        paint.setTextSize(dp(15));
        paint.setColor(DARK);

        canvas.drawText(
                "Your search starts here",
                centerX,
                y + dp(38),
                paint);

        paint.setTextSize(dp(12));
        paint.setTypeface(Typeface.DEFAULT);
        paint.setColor(GREY);

        canvas.drawText(
                "Discover. Connect. Get things done.",
                centerX,
                y + dp(61),
                paint);

        paint.setAlpha(255);
    }

    // Release resources
    public void Release() {

        Cancel_Animation();

        if (personWithCamera != null) {
            personWithCamera.recycle();
            personWithCamera = null;
        }

        if (smilingPerson != null) {
            smilingPerson.recycle();
            smilingPerson = null;
        }
    }
}
