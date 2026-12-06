package com.example.healthreminder.ui.tracking;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.healthreminder.R;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.util.ArrayList;

public class SuiviActivity extends ScreenActivity {
    private int kind;
    private LocalDate date;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_suivi);
        applyInsets();
        UiSession.initialize(this);
        kind = UiSession.kindIndex(getIntent().getStringExtra("typeSuivi"));
        String initialDate = state == null ? getIntent().getStringExtra("selectedDate") : state.getString("date");
        try {
            date = initialDate == null ? LocalDate.now() : LocalDate.parse(initialDate);
        } catch (RuntimeException error) {
            date = LocalDate.now();
        }
        if (state != null) {
            kind = state.getInt("kind", kind);
        }
        Spinner kinds = findViewById(R.id.tracking_kind);
        UiKit.spinner(this, kinds, UiSession.TITLES);
        kinds.setSelection(kind);
        kinds.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                kind = position;
                render();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        findViewById(R.id.tracking_date).setOnClickListener(view ->
                UiKit.chooseDate(this, date, selected -> {
                    date = selected;
                    render();
                }));
        findViewById(R.id.add_measure).setOnClickListener(view -> openForm());
        findViewById(R.id.quick_add).setOnClickListener(view -> {
            UiSession.measures.add(new UiSession.Measure(0, date, 250, ""));
            render();
        });
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString("date", date.toString());
        state.putInt("kind", kind);
        super.onSaveInstanceState(state);
    }

    private void render() {
        double total = UiSession.total(kind, date);
        String unit = getString(UiSession.UNITS[kind]);
        ((Button) findViewById(R.id.tracking_date)).setText(UiKit.date(date));
        ((TextView) findViewById(R.id.tracking_total)).setText(getString(
                R.string.ui_measure_format, UiKit.number(total), unit));
        ((TextView) findViewById(R.id.tracking_goal)).setText(getString(
                R.string.ui_goal_format, UiKit.number(total), UiKit.number(UiSession.goals[kind]), unit));
        ((ProgressBar) findViewById(R.id.tracking_progress)).setProgress(
                (int) Math.min(100, 100 * total / UiSession.goals[kind]));
        findViewById(R.id.quick_add).setVisibility(kind == 0 ? View.VISIBLE : View.GONE);
        LinearLayout list = findViewById(R.id.tracking_entries);
        list.removeAllViews();
        for (UiSession.Measure entry : new ArrayList<>(UiSession.measures)) {
            if (entry.kind != kind || !entry.date.equals(date)) {
                continue;
            }
            String value = getString(R.string.ui_measure_format, UiKit.number(entry.value), unit);
            View row = UiKit.card(this, list, value,
                    entry.detail.isEmpty() ? getString(UiSession.TITLES[kind]) : entry.detail);
            View delete = row.findViewById(R.id.entry_delete);
            delete.setVisibility(View.VISIBLE);
            delete.setOnClickListener(view -> UiKit.delete(this, value, () -> {
                UiSession.measures.remove(entry);
                render();
            }));
        }
        TextView empty = findViewById(R.id.tracking_empty);
        empty.setText(R.string.ui_empty);
        empty.setVisibility(list.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void openForm() {
        View form = getLayoutInflater().inflate(R.layout.dialog_measure, null);
        EditText amount = form.findViewById(R.id.measure_amount);
        EditText note = form.findViewById(R.id.measure_note);
        form.findViewById(R.id.measure_amount_group).setVisibility(kind == 1 ? View.GONE : View.VISIBLE);
        form.findViewById(R.id.measure_activity_group).setVisibility(kind == 2 ? View.VISIBLE : View.GONE);
        form.findViewById(R.id.measure_sleep_group).setVisibility(kind == 1 ? View.VISIBLE : View.GONE);
        amount.setHint(kind == 0 ? R.string.ui_value_ml : R.string.ui_value_minutes);
        Spinner activity = form.findViewById(R.id.measure_activity);
        UiKit.spinner(this, activity, R.string.ui_walk, R.string.ui_running,
                R.string.ui_cycling, R.string.ui_other_activity);
        Button bedtime = form.findViewById(R.id.measure_bed);
        Button wake = form.findViewById(R.id.measure_wake);
        UiKit.time(this, bedtime, "23:00");
        UiKit.time(this, wake, "06:00");
        int title = kind == 0 ? R.string.ui_water_form :
                kind == 1 ? R.string.ui_sleep_form : R.string.ui_activity_form;
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setView(form)
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.save, null).create();
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    double value;
                    String detail = note.getText().toString().trim();
                    if (kind == 1) {
                        long minutes = Duration.between(LocalTime.parse(bedtime.getText()),
                                LocalTime.parse(wake.getText())).toMinutes();
                        if (minutes < 0) {
                            minutes += 24 * 60;
                        }
                        if (minutes == 0) {
                            wake.setError(getString(R.string.ui_same_times));
                            return;
                        }
                        value = minutes / 60.0;
                        detail = getString(R.string.ui_sleep_note, bedtime.getText(), wake.getText())
                                + (detail.isEmpty() ? "" : " · " + detail);
                    } else {
                        value = UiKit.positive(amount);
                        if (value <= 0 || value > 100000) {
                            amount.setError(getString(R.string.ui_invalid_value));
                            return;
                        }
                        if (kind == 2) {
                            detail = activity.getSelectedItem() + (detail.isEmpty() ? "" : " · " + detail);
                        }
                    }
                    UiSession.measures.add(new UiSession.Measure(kind, date, value, detail));
                    dialog.dismiss();
                    render();
                }));
        dialog.show();
    }
}
