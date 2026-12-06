package com.example.healthreminder.ui.habits;

import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;

import android.app.AlertDialog;
import android.content.Intent;
import com.example.healthreminder.ui.reminders.RappelsActivity;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

public class HabitudesActivity extends ScreenActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_habitudes);
        applyInsets();
        findViewById(R.id.home_button).setOnClickListener(v -> finish());
        findViewById(R.id.add_button).setOnClickListener(v -> openForm(null));
        renderHabits();
    }

    private void renderHabits() {
        LinearLayout list = findViewById(R.id.habits_list);
        list.removeAllViews();
        findViewById(R.id.empty_state).setVisibility(HabitStore.habits.isEmpty() ? View.VISIBLE : View.GONE);
        updateCount();
        for (HabitStore.Habit habit : HabitStore.habits) {
            View row = getLayoutInflater().inflate(R.layout.item_habit, list, false);
            ((TextView) row.findViewById(R.id.habit_title)).setText(habit.name);
            ((TextView) row.findViewById(R.id.habit_subtitle)).setText(getString(R.string.habit_details, getString(HabitStore.CATEGORIES[habit.category]), getString(HabitStore.FREQUENCIES[habit.frequency])));
            CheckBox check = row.findViewById(R.id.habit_check);
            check.setChecked(habit.done);
            check.setContentDescription(getString(R.string.habit_done_label, habit.name));
            check.setOnCheckedChangeListener((button, done) -> {
                habit.done = done;
                updateCount();
            });
            row.findViewById(R.id.edit_button).setOnClickListener(v -> openForm(habit));
            row.findViewById(R.id.delete_button).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.delete_habit).setMessage(getString(R.string.delete_confirmation, habit.name))
                .setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.delete, (dialog, which) -> {
                    HabitStore.habits.remove(habit);
                    renderHabits();
                }).show());
            row.findViewById(R.id.reminder_button).setOnClickListener(view -> startActivity(
                    new Intent(this, RappelsActivity.class)
                            .putExtra("reminderLabel", habit.name)
                            .putExtra("reminderType", 1)));
            list.addView(row);
        }
    }

    private void updateCount() {
        ((TextView) findViewById(R.id.habits_count)).setText(getString(R.string.habit_progress, HabitStore.completed(), HabitStore.habits.size()));
    }

    private void openForm(HabitStore.Habit existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_habit, null);
        EditText name = form.findViewById(R.id.habit_name_input);
        Spinner category = form.findViewById(R.id.category_spinner), frequency = form.findViewById(R.id.frequency_spinner);
        fillSpinner(category, HabitStore.CATEGORIES);
        fillSpinner(frequency, HabitStore.FREQUENCIES);
        if (existing != null) {
            name.setText(existing.name);
            category.setSelection(existing.category);
            frequency.setSelection(existing.frequency);
        }
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(existing == null ? R.string.add_habit : R.string.edit_habit)
            .setView(form).setNegativeButton(R.string.cancel, null).setPositiveButton(R.string.save, null).create();
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = name.getText().toString().trim();
            if (value.isEmpty()) {
                name.setError(getString(R.string.required_habit));
                name.requestFocus();
                return;
            }
            if (existing == null)
                HabitStore.habits.add(new HabitStore.Habit(value, category.getSelectedItemPosition(), frequency.getSelectedItemPosition(), false));
            else {
                existing.name = value;
                existing.category = category.getSelectedItemPosition();
                existing.frequency = frequency.getSelectedItemPosition();
            }
            renderHabits();
            dialog.dismiss();
        }));
        dialog.show();
        if (dialog.getWindow() != null)
            dialog.getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
    }

    private void fillSpinner(Spinner spinner, int[] resources) {
        String[] labels = new String[resources.length];
        for (int i = 0; i < labels.length; i++)
            labels[i] = getString(resources[i]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }
}
