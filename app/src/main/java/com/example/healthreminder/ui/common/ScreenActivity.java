package com.example.healthreminder.ui.common;

import com.example.healthreminder.R;

import android.app.Activity;
import android.content.Context;
import android.content.res.Configuration;
import android.view.View;
import android.view.WindowInsets;
import java.util.Locale;

/**
 * Mise en page commune aux écrans : barres système et clavier.
 */
public abstract class ScreenActivity extends Activity {
    @Override
    protected void attachBaseContext(Context base) {
        // Les composants Android natifs suivent la langue française des écrans.
        Configuration configuration = new Configuration(base.getResources().getConfiguration());
        configuration.setLocale(Locale.FRENCH);
        super.attachBaseContext(base.createConfigurationContext(configuration));
    }

    protected void applyInsets() {
        View root = findViewById(R.id.screen_root);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(false);
            root.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                int keyboard = insets.getInsets(WindowInsets.Type.ime()).bottom;
                view.setPadding(bars.left, bars.top, bars.right, Math.max(bars.bottom, keyboard));
                return insets;
            });
            root.requestApplyInsets();
        } else
            root.setFitsSystemWindows(true);
    }
}
