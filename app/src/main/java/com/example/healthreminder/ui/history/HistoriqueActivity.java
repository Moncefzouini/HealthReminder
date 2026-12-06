package com.example.healthreminder.ui.history;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CalendarView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import com.example.healthreminder.ui.habits.HabitudesActivity;
import com.example.healthreminder.ui.tracking.SuiviActivity;
import java.time.LocalDate;
import java.time.ZoneId;

public class HistoriqueActivity extends ScreenActivity {
    private LocalDate date = LocalDate.now();
    private int filter;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_historique);
        applyInsets();
        UiSession.initialize(this);
        if (state != null) {
            date = LocalDate.parse(state.getString("date", date.toString()));
            filter = state.getInt("filter");
        }
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        CalendarView calendar = findViewById(R.id.history_calendar);
        calendar.setDate(date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli());
        calendar.setOnDateChangeListener((view, year, month, day) -> {
            date = LocalDate.of(year, month + 1, day);
            render();
        });
        Spinner categories = findViewById(R.id.history_filter);
        UiKit.spinner(this, categories, R.string.ui_history_all, R.string.water_title,
                R.string.sleep_title, R.string.activity_title, R.string.ui_habits_filter);
        categories.setSelection(filter);
        categories.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filter = position;
                render();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putString("date", date.toString());
        state.putInt("filter", filter);
        super.onSaveInstanceState(state);
    }

    private void render() {
        ((TextView) findViewById(R.id.history_date)).setText(UiKit.date(date));
        LinearLayout list = findViewById(R.id.history_list);
        list.removeAllViews();
        for (UiSession.Measure entry : UiSession.measures) {
            if (!entry.date.equals(date) || (filter != 0 && filter != entry.kind + 1)) {
                continue;
            }
            String detail = getString(R.string.ui_measure_format,
                    UiKit.number(entry.value), getString(UiSession.UNITS[entry.kind]));
            View row = UiKit.card(this, list, getString(UiSession.TITLES[entry.kind]),
                    detail + (entry.detail.isEmpty() ? "" : " · " + entry.detail));
            row.setContentDescription(getString(UiSession.TITLES[entry.kind]) + ", " + detail);
            row.setFocusable(true);
            row.setOnClickListener(view -> startActivity(new Intent(this, SuiviActivity.class)
                    .putExtra("typeSuivi", UiSession.KINDS[entry.kind])
                    .putExtra("selectedDate", date.toString())));
        }
        if ((filter == 0 || filter == 4) && date.equals(LocalDate.now())) {
            for (HabitStore.Habit habit : HabitStore.habits) {
                View row = UiKit.card(this, list, habit.name,
                        getString(HabitStore.CATEGORIES[habit.category]) + " · "
                                + getString(habit.done ? R.string.done : R.string.ui_not_done));
                row.setFocusable(true);
                row.setOnClickListener(view -> startActivity(new Intent(this, HabitudesActivity.class)));
            }
        }
        TextView empty = findViewById(R.id.history_empty);
        empty.setText(R.string.ui_empty);
        empty.setVisibility(list.getChildCount() == 0 ? View.VISIBLE : View.GONE);
    }
}
