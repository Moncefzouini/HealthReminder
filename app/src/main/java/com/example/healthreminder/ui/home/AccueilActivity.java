package com.example.healthreminder.ui.home;

import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.auth.LoginActivity;
import com.example.healthreminder.ui.habits.HabitudesActivity;

import android.widget.ProgressBar;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import com.example.healthreminder.ui.tracking.SuiviActivity;
import com.example.healthreminder.ui.medications.MedicamentsActivity;
import com.example.healthreminder.ui.reminders.RappelsActivity;
import com.example.healthreminder.ui.history.HistoriqueActivity;
import com.example.healthreminder.ui.statistics.StatistiquesActivity;
import com.example.healthreminder.ui.profile.ProfilActivity;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AccueilActivity extends ScreenActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_accueil);
        applyInsets();
        UiSession.initialize(this);
        ((TextView) findViewById(R.id.greeting)).setText(getString(R.string.greeting, HabitStore.firstName));
        ((TextView) findViewById(R.id.today_date)).setText(new SimpleDateFormat("EEEE d MMMM yyyy", Locale.FRENCH).format(new Date()));
        findViewById(R.id.manage_button).setOnClickListener(v -> startActivity(new Intent(this, HabitudesActivity.class)));
        findViewById(R.id.logout_button).setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
        findViewById(R.id.water_card).setOnClickListener(view -> openTracking(0));
        findViewById(R.id.sleep_card).setOnClickListener(view -> openTracking(1));
        findViewById(R.id.physical_card).setOnClickListener(view -> openTracking(2));
        findViewById(R.id.nav_medications).setOnClickListener(view -> startActivity(new Intent(this, MedicamentsActivity.class)));
        findViewById(R.id.nav_reminders).setOnClickListener(view -> startActivity(new Intent(this, RappelsActivity.class)));
        findViewById(R.id.nav_history).setOnClickListener(view -> startActivity(new Intent(this, HistoriqueActivity.class)));
        findViewById(R.id.nav_statistics).setOnClickListener(view -> startActivity(new Intent(this, StatistiquesActivity.class)));
        findViewById(R.id.nav_profile).setOnClickListener(view -> startActivity(new Intent(this, ProfilActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        renderHabits();
        renderSummary();
    }

    private void renderHabits() {
        LinearLayout list = findViewById(R.id.dashboard_habits);
        list.removeAllViews();
        ((TextView) findViewById(R.id.habit_summary)).setText(getString(R.string.habit_progress, HabitStore.completed(), HabitStore.habits.size()));
        if (HabitStore.habits.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.empty_dashboard);
            list.addView(empty);
        }
        for (HabitStore.Habit habit : HabitStore.habits) {
            View row = getLayoutInflater().inflate(R.layout.item_habit, list, false);
            ((TextView) row.findViewById(R.id.habit_title)).setText(habit.name);
            ((TextView) row.findViewById(R.id.habit_subtitle)).setText(getString(R.string.habit_details, getString(HabitStore.CATEGORIES[habit.category]), getString(HabitStore.FREQUENCIES[habit.frequency])));
            row.findViewById(R.id.habit_actions).setVisibility(View.GONE);
            row.findViewById(R.id.reminder_button).setVisibility(View.GONE);
            CheckBox check = row.findViewById(R.id.habit_check);
            check.setChecked(habit.done);
            check.setContentDescription(getString(R.string.habit_done_label, habit.name));
            check.setOnCheckedChangeListener((button, done) -> {
                habit.done = done;
                ((TextView) findViewById(R.id.habit_summary)).setText(getString(R.string.habit_progress, HabitStore.completed(), HabitStore.habits.size()));
            });
            list.addView(row);
        }
    }

    private void openTracking(int kind) {
        startActivity(new Intent(this, SuiviActivity.class).putExtra("typeSuivi", UiSession.KINDS[kind]));
    }

    private void renderSummary() {
        int[] valueIds = {R.id.home_water_value, R.id.home_sleep_value, R.id.home_activity_value};
        int[] progressIds = {R.id.home_water_progress, R.id.home_sleep_progress, R.id.home_activity_progress};
        for (int kind = 0; kind < 3; kind++) {
            double total = UiSession.total(kind, LocalDate.now());
            ((TextView) findViewById(valueIds[kind])).setText(getString(R.string.ui_goal_format,
                    UiKit.number(total), UiKit.number(UiSession.goals[kind]), getString(UiSession.UNITS[kind])));
            ((ProgressBar) findViewById(progressIds[kind])).setProgress(
                    (int) Math.min(100, total * 100 / UiSession.goals[kind]));
        }
        String name = UiSession.fullName.isEmpty() ? HabitStore.firstName : UiSession.fullName.split("\\s+")[0];
        ((TextView) findViewById(R.id.greeting)).setText(getString(R.string.greeting, name));
        ArrayList<UiSession.Reminder> active = new ArrayList<>();
        for (UiSession.Reminder reminder : UiSession.reminders) {
            if (reminder.active) {
                active.add(reminder);
            }
        }
        active.sort(Comparator.comparing(reminder -> reminder.time));
        int[] reminderIds = {R.id.home_reminder_one, R.id.home_reminder_two};
        for (int i = 0; i < reminderIds.length; i++) {
            TextView label = findViewById(reminderIds[i]);
            label.setVisibility(i < active.size() || i == 0 ? View.VISIBLE : View.GONE);
            label.setText(i < active.size() ? active.get(i).time + " · " + active.get(i).name
                    : getString(R.string.ui_no_reminders));
        }
    }

}
