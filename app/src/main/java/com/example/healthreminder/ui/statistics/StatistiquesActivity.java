package com.example.healthreminder.ui.statistics;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class StatistiquesActivity extends ScreenActivity {
    private Spinner period;
    private Spinner kind;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_statistiques);
        applyInsets();
        UiSession.initialize(this);
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        period = findViewById(R.id.stats_period);
        kind = findViewById(R.id.stats_kind);
        UiKit.spinner(this, period, R.string.ui_week, R.string.ui_month);
        UiKit.spinner(this, kind, UiSession.TITLES);
        AdapterView.OnItemSelectedListener listener = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                render();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        };
        period.setOnItemSelectedListener(listener);
        kind.setOnItemSelectedListener(listener);
        render();
    }

    private void render() {
        int days = period.getSelectedItemPosition() == 0 ? 7 : 30;
        int metric = Math.max(0, kind.getSelectedItemPosition());
        double[] values = new double[days];
        String[] labels = new String[days];
        double[] totals = new double[3];
        int[] recordedDays = new int[3];
        DateTimeFormatter labelFormat = DateTimeFormatter.ofPattern(days == 7 ? "EE" : "dd", Locale.FRENCH);
        for (int i = 0; i < days; i++) {
            LocalDate date = LocalDate.now().minusDays(days - 1 - i);
            labels[i] = date.format(labelFormat);
            values[i] = UiSession.total(metric, date);
            for (int type = 0; type < 3; type++) {
                double value = UiSession.total(type, date);
                totals[type] += value;
                if (value > 0) {
                    recordedDays[type]++;
                }
            }
        }
        ((ProgressChartView) findViewById(R.id.stats_chart)).setData(values, labels);
        ((TextView) findViewById(R.id.stats_chart_title)).setText(getString(
                R.string.ui_chart_title_format, getString(UiSession.TITLES[metric]), getString(UiSession.UNITS[metric])));
        ((TextView) findViewById(R.id.stats_chart_summary)).setText(
                getString(R.string.ui_recorded_days, recordedDays[metric], days));
        setValue(R.id.stats_water, totals[0] / Math.max(1, recordedDays[0]), R.string.ui_water_unit);
        setValue(R.id.stats_sleep, totals[1] / Math.max(1, recordedDays[1]), R.string.ui_sleep_unit);
        setValue(R.id.stats_activity, totals[2], R.string.ui_activity_unit);
        ((TextView) findViewById(R.id.stats_habits)).setText(getString(
                R.string.habit_progress, HabitStore.completed(), HabitStore.habits.size()));
    }

    private void setValue(int id, double value, int unit) {
        ((TextView) findViewById(id)).setText(getString(
                R.string.ui_measure_format, UiKit.number(value), getString(unit)));
    }
}
