package dev.local.ecranallume;

import android.app.Activity;
import android.app.UiModeManager;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Les paramètres, et leurs deux écrans de choix (USB, mode). */
public class SettingsActivity extends Activity {
    private static final String PAGE = "page";
    private LinearLayout list;

    @Override
    protected void onResume() {
        super.onResume();
        build();
    }

    private void build() {
        String page = getIntent().getStringExtra(PAGE);
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            v.setPadding(dp(12), bars.top + dp(8), dp(12), bars.bottom + dp(24));
            return insets;
        });

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        ImageView back = Ui.icon(this, R.drawable.ic_arrow_left, R.color.text);
        back.setPadding(dp(12), dp(12), dp(12), dp(12));
        back.setBackground(Ui.pill(this, 0, 24));
        back.setContentDescription("Retour");
        back.setOnClickListener(v -> finish());
        header.addView(back, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView title = Ui.text(this, 22, 500, R.color.text,
                "usb".equals(page) ? "Comportement USB" : "mode".equals(page) ? "Mode"
                        : "about".equals(page) ? "À propos" : "Paramètres");
        title.setPadding(dp(8), 0, 0, 0);
        header.addView(title);
        list.addView(header, new LinearLayout.LayoutParams(-1, dp(56)));

        if ("usb".equals(page)) {
            section("Quand le câble est débranché");
            boolean auto = Awake.autoOff(this);
            choice("Rétablir la veille normale", "L'écran pourra s'éteindre automatiquement.",
                    auto, () -> Awake.setAutoOff(this, true));
            choice("Garder l'écran allumé", "L'écran restera allumé après le débranchement.",
                    !auto, () -> Awake.setAutoOff(this, false));
        } else if ("mode".equals(page)) {
            section("Une fois activé, garder l'écran allumé");
            int current = Awake.minutes(this);
            for (int m : new int[] {0, 15, 30, 60, 120}) {
                choice(modeName(m), null, m == current, () -> Awake.setMinutes(this, m));
            }
        } else if ("about".equals(page)) {
            PowerButton logo = new PowerButton(this);
            logo.setOn(true, false);
            logo.setClickable(false);
            logo.setFocusable(false);
            logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(96), dp(80));
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            lp.topMargin = dp(48);
            list.addView(logo, lp);
            TextView name = Ui.text(this, 24, 600, R.color.text, "StayOn");
            name.setGravity(Gravity.CENTER);
            name.setPadding(0, dp(20), 0, dp(4));
            list.addView(name, new LinearLayout.LayoutParams(-1, -2));
            TextView v = Ui.text(this, 15, 400, R.color.muted, "Version " + version());
            v.setGravity(Gravity.CENTER);
            list.addView(v, new LinearLayout.LayoutParams(-1, -2));
            Ui.credit(this, list, 32);
        } else {
            section("Apparence");
            themes();
            section("Fonctionnement");
            link(R.drawable.ic_usb, "Comportement USB",
                    Awake.autoOff(this) ? "Rétablir la veille normale" : "Garder l'écran allumé",
                    () -> open("usb"));
            link(R.drawable.ic_timer, "Mode", modeName(Awake.minutes(this)), () -> open("mode"));
            section("Notifications et réglages rapides");
            link(R.drawable.ic_bell, "Notifications", "Gérer dans Android", () -> startActivity(
                    new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())));
            link(R.drawable.ic_grid, "Tuile des réglages rapides", Awake.hasTile(this)
                    ? "Ajoutée" : "À ajouter depuis l'écran d'accueil", null);
            section("À propos");
            link(R.drawable.ic_info, "StayOn", "Version " + version(), () -> open("about"));
            Ui.credit(this, list, 24);
        }

        ScrollView scroll = new ScrollView(this);
        scroll.addView(list);
        setContentView(scroll);
    }

    private static String modeName(int minutes) {
        return minutes == 0 ? "Permanent"
                : "Temporaire · " + (minutes < 60 ? minutes + " min" : minutes / 60 + " h");
    }

    private void theme(int mode) {
        Awake.setTheme(this, mode);
        getSystemService(UiModeManager.class).setApplicationNightMode(mode);
    }

    private void open(String page) {
        startActivity(new Intent(this, SettingsActivity.class).putExtra(PAGE, page));
    }

    private void section(String name) {
        TextView t = Ui.text(this, 14, 500, R.color.muted, name);
        t.setPadding(dp(16), dp(24), dp(16), dp(8));
        list.addView(t);
    }

    private String version() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (android.content.pm.PackageManager.NameNotFoundException e) {
            return "";
        }
    }

    /** Sélecteur segmenté Clair / Sombre / Système. */
    private void themes() {
        LinearLayout track = new LinearLayout(this);
        track.setPadding(dp(4), dp(4), dp(4), dp(4));
        track.setBackground(Ui.box(this, false, 28));
        int[] modes = {UiModeManager.MODE_NIGHT_NO, UiModeManager.MODE_NIGHT_YES,
                UiModeManager.MODE_NIGHT_AUTO};
        String[] names = {"Clair", "Sombre", "Système"};
        for (int i = 0; i < 3; i++) {
            int mode = modes[i];
            boolean selected = Awake.theme(this) == mode;
            TextView t = Ui.text(this, 15, selected ? 500 : 400,
                    selected ? R.color.on_accent : R.color.text, names[i]);
            t.setGravity(Gravity.CENTER);
            t.setBackground(Ui.pill(this, selected ? getColor(R.color.accent) : 0, 24));
            t.setSelected(selected);
            t.setOnClickListener(v -> {
                theme(mode);
                build();
            });
            track.addView(t, new LinearLayout.LayoutParams(0, -1, 1));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(56));
        p.setMargins(dp(12), 0, dp(12), 0);
        list.addView(track, p);
    }

    private void choice(String label, String description, boolean selected, Runnable pick) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(20), dp(16), dp(20), dp(16));
        row.setMinimumHeight(dp(60));
        row.setBackground(Ui.box(this, selected, 20));
        View dot = new View(this);
        android.graphics.drawable.GradientDrawable ring = new android.graphics.drawable.GradientDrawable();
        ring.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        ring.setColor(selected ? getColor(R.color.accent) : 0);
        ring.setStroke(dp(selected ? 6 : 2), getColor(selected ? R.color.accent : R.color.muted));
        if (selected) {
            ring.setColor(getColor(R.color.on_accent));
        }
        dot.setBackground(ring);
        row.addView(dot, new LinearLayout.LayoutParams(dp(22), dp(22)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(16), 0, 0, 0);
        texts.addView(Ui.text(this, 16, 500, R.color.text, label));
        if (description != null) {
            TextView d = Ui.text(this, 14, 400, R.color.muted, description);
            d.setPadding(0, dp(4), 0, 0);
            texts.addView(d);
        }
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        row.setSelected(selected);
        row.setStateDescription(selected ? "Sélectionné" : "Non sélectionné");
        row.setOnClickListener(v -> {
            pick.run();
            build();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(12), dp(6), dp(12), dp(6));
        list.addView(row, p);
    }

    private void link(int icon, String label, String value, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(68));
        row.addView(Ui.icon(this, icon, R.color.link), new LinearLayout.LayoutParams(dp(24), dp(24)));
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(20), 0, dp(12), 0);
        texts.addView(Ui.text(this, 17, 500, R.color.text, label));
        texts.addView(Ui.text(this, 14, 400, R.color.muted, value));
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1));
        if (action != null) {
            row.addView(Ui.icon(this, R.drawable.ic_chevron_right, R.color.muted),
                    new LinearLayout.LayoutParams(dp(24), dp(24)));
            row.setBackground(Ui.pill(this, 0, 20));
            row.setOnClickListener(v -> action.run());
        }
        list.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private int dp(int value) {
        return Ui.dp(this, value);
    }
}
