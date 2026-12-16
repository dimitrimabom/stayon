package dev.local.ecranallume;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.widget.Switch;
import android.widget.TextView;

/** Éléments communs aux écrans. */
final class Ui {
    private Ui() {}

    static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    static TextView text(Context c, int sp, int weight, int color, String value) {
        TextView view = new TextView(c);
        view.setTextSize(sp);
        view.setTextColor(c.getColor(color));
        view.setTypeface(Typeface.create(
                Typeface.create("google-sans", Typeface.NORMAL), weight, false));
        view.setText(value);
        return view;
    }

    static RippleDrawable pill(Context c, int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(c, radius));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(-1);
        mask.setCornerRadius(dp(c, radius));
        return new RippleDrawable(ColorStateList.valueOf(0x22808080), shape, mask);
    }

    static android.widget.ImageView icon(Context c, int res, int color) {
        android.widget.ImageView view = new android.widget.ImageView(c);
        view.setImageResource(res);
        view.setImageTintList(ColorStateList.valueOf(c.getColor(color)));
        return view;
    }

    /** Fond arrondi, avec un contour ambre quand l'élément est actif. */
    static RippleDrawable box(Context c, boolean active, int radius) {
        RippleDrawable ripple = pill(c, c.getColor(active ? R.color.tint : R.color.surface), radius);
        GradientDrawable shape = (GradientDrawable) ripple.getDrawable(0);
        shape.setStroke(dp(c, active ? 2 : 1), c.getColor(active ? R.color.accent : R.color.line));
        return ripple;
    }

    /** Ajoute « Developed by altplus », qui ouvre le site. */
    static void credit(android.app.Activity a, android.widget.LinearLayout parent, int topMargin) {
        android.widget.LinearLayout row = new android.widget.LinearLayout(a);
        row.setGravity(android.view.Gravity.CENTER);
        row.setPadding(dp(a, 16), 0, dp(a, 16), 0);
        row.setBackground(pill(a, 0, 24));
        row.addView(text(a, 14, 400, R.color.muted, "Developed by "));
        row.addView(text(a, 14, 500, R.color.link, "altplus"));
        android.widget.LinearLayout.LayoutParams ip =
                new android.widget.LinearLayout.LayoutParams(dp(a, 14), dp(a, 14));
        ip.setMarginStart(dp(a, 6));
        row.addView(icon(a, R.drawable.ic_external, R.color.link), ip);
        row.setContentDescription("Developed by altplus, ouvrir le site");
        row.setOnClickListener(v -> {
            try {
                a.startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("https://altplus.dev")));
            } catch (android.content.ActivityNotFoundException e) {
                android.widget.Toast.makeText(a, "Aucun navigateur disponible",
                        android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        android.widget.LinearLayout.LayoutParams p =
                new android.widget.LinearLayout.LayoutParams(-2, dp(a, 48));
        p.gravity = android.view.Gravity.CENTER_HORIZONTAL;
        p.topMargin = dp(a, topMargin);
        parent.addView(row, p);
    }

    static void tint(Context c, Switch s) {
        int[][] states = {{android.R.attr.state_checked}, {}};
        s.setThumbTintList(new ColorStateList(states, new int[] {-1, c.getColor(R.color.muted)}));
        s.setTrackTintList(new ColorStateList(states,
                new int[] {c.getColor(R.color.accent), c.getColor(R.color.line)}));
        s.setTrackTintMode(android.graphics.PorterDuff.Mode.SRC_IN);
    }
}
