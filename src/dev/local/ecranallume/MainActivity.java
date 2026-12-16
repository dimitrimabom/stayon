package dev.local.ecranallume;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.ContentObserver;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {
    private PowerButton power;
    private TextView headline, detail, action, state;
    private Switch toggle;
    private LinearLayout control;

    /** Suit les changements faits depuis la tuile ou les réglages. */
    private final ContentObserver observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
        @Override
        public void onChange(boolean selfChange) {
            render(true);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
            v.setPadding(dp(24), bars.top + dp(8), dp(24), bars.bottom + dp(24));
            return insets;
        });

        FrameLayout header = new FrameLayout(this);
        header.addView(Ui.text(this, 22, 600, R.color.text, "StayOn"),
                new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_VERTICAL));
        ImageButton settings = new ImageButton(this);
        settings.setImageResource(R.drawable.ic_settings);
        settings.setImageTintList(ColorStateList.valueOf(getColor(R.color.text)));
        settings.setBackground(Ui.pill(this, 0, 24));
        settings.setContentDescription("Paramètres");
        settings.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        header.addView(settings, new FrameLayout.LayoutParams(dp(48), dp(48),
                Gravity.END | Gravity.CENTER_VERTICAL));
        root.addView(header, new LinearLayout.LayoutParams(-1, dp(56)));

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        center.setGravity(Gravity.CENTER);

        power = new PowerButton(this);
        power.setOnClickListener(this::flip);
        center.addView(power, new LinearLayout.LayoutParams(dp(128), dp(108)));

        headline = Ui.text(this, 28, 600, R.color.text, "");
        headline.setPadding(0, dp(32), 0, dp(8));
        center.addView(headline, new LinearLayout.LayoutParams(-2, -2));
        detail = Ui.text(this, 16, 400, R.color.muted, "");
        detail.setGravity(Gravity.CENTER);
        detail.setMaxWidth(dp(270));
        center.addView(detail, new LinearLayout.LayoutParams(-2, -2));

        control = new LinearLayout(this);
        control.setGravity(Gravity.CENTER_VERTICAL);
        control.setPadding(dp(24), 0, dp(16), 0);
        control.setBackground(Ui.pill(this, getColor(R.color.surface), 32));
        control.setOnClickListener(this::flip);
        state = Ui.text(this, 17, 500, R.color.text, "");
        control.addView(state, new LinearLayout.LayoutParams(0, -2, 1));
        toggle = new Switch(this);
        Ui.tint(this, toggle);
        toggle.setClickable(false);
        toggle.setFocusable(false);
        control.addView(toggle);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, dp(64));
        cp.topMargin = dp(48);
        center.addView(control, cp);

        // Un seul bouton d'installation, pour l'étape qui reste à faire.
        action = Ui.text(this, 16, 500, R.color.on_accent, "");
        action.setGravity(Gravity.CENTER);
        action.setBackground(Ui.pill(this, getColor(R.color.accent), 28));
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(-1, dp(56));
        ap.topMargin = dp(12);
        center.addView(action, ap);
        root.addView(center, new LinearLayout.LayoutParams(-1, 0, 1));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void flip(View v) {
        if (!Settings.System.canWrite(this)) {
            askPermission();
            return;
        }
        v.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        Awake.toggle(this);
        render(true);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getContentResolver().registerContentObserver(
                Settings.System.getUriFor(Settings.System.SCREEN_OFF_TIMEOUT), false, observer);
        Awake.syncService(this);
        render(false);
    }

    @Override
    protected void onPause() {
        getContentResolver().unregisterContentObserver(observer);
        super.onPause();
    }

    private void render(boolean animate) {
        boolean allowed = Settings.System.canWrite(this);
        boolean on = Awake.isOn(this);
        boolean tile = Awake.hasTile(this);

        power.setOn(on, animate);
        toggle.setChecked(on);
        state.setText(on ? "Activé" : "Désactivé");
        control.setBackground(Ui.box(this, on, 32));
        headline.setText(on ? "Reste allumé" : "Veille normale");
        String until = Awake.until(this);
        detail.setText(!allowed ? "Autorisez l'application à régler la mise en veille."
                : !on ? "L'écran s'éteint après " + Awake.duration(this) + "."
                : until != null ? "L'écran reste allumé jusqu'à " + until + "."
                : "L'écran ne s'éteindra pas automatiquement.");

        if (!allowed) {
            action.setText("Autoriser l'application");
            action.setOnClickListener(v -> askPermission());
        } else if (!tile) {
            action.setText("Ajouter aux réglages rapides");
            action.setOnClickListener(v -> addTile());
        }
        action.setVisibility(allowed && tile ? View.GONE : View.VISIBLE);
    }

    private void askPermission() {
        startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + getPackageName())));
    }

    private void addTile() {
        getSystemService(StatusBarManager.class).requestAddTileService(
                new ComponentName(this, AwakeTileService.class),
                "StayOn",
                Icon.createWithResource(this, R.drawable.ic_tile),
                getMainExecutor(),
                result -> {
                    if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED
                            || result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                        Awake.setTile(this, true);
                        render(false);
                    }
                });
    }

    private int dp(int value) {
        return Ui.dp(this, value);
    }
}
