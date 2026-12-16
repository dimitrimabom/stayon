package dev.local.ecranallume;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.widget.Button;

/** Le symbole central : ambre et œil ouvert quand l'écran reste allumé, œil fermé sinon. */
final class PowerButton extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint amber = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path eye = new Path();
    private float level;
    private ValueAnimator animator;

    PowerButton(Context context) {
        super(context);
        setClickable(true);
        setFocusable(true);
        setContentDescription("Garder l'écran allumé");
    }

    void setOn(boolean value, boolean animate) {
        if (animator != null) animator.cancel();
        setStateDescription(value ? "Activé" : "Désactivé");
        float target = value ? 1f : 0f;
        if (!animate) {
            level = target;
            invalidate();
            return;
        }
        animator = ValueAnimator.ofFloat(level, target).setDuration(300);
        animator.addUpdateListener(a -> {
            level = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    @Override
    public CharSequence getAccessibilityClassName() {
        return Button.class.getName();
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        float scale = isPressed() ? 0.96f : 1f;
        animate().scaleX(scale).scaleY(scale).setDuration(100).start();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), s = getHeight(), corner = s * 0.4f;
        Context c = getContext();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(c.getColor(R.color.surface));
        canvas.drawRoundRect(0, 0, w, s, corner, corner, paint);
        amber.setColor(c.getColor(R.color.accent));
        amber.setAlpha((int) (255 * level));
        canvas.drawRoundRect(0, 0, w, s, corner, corner, amber);

        int ink = (int) new ArgbEvaluator().evaluate(level,
                c.getColor(R.color.muted), c.getColor(R.color.on_accent));
        float u = w * 0.56f / 24f;
        canvas.save();
        canvas.translate(w / 2 - 12 * u, s / 2 - 12 * u);
        canvas.scale(u, u);
        paint.setColor(ink);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.7f);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        float top = 20.4f - 16.8f * level;
        eye.reset();
        eye.moveTo(2, 12);
        eye.cubicTo(7, top, 17, top, 22, 12);
        eye.cubicTo(17, 20.4f, 7, 20.4f, 2, 12);
        eye.close();
        canvas.drawPath(eye, paint);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(12, 12, 3.2f * level, paint);
        canvas.restore();
    }
}
