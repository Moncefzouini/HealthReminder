package com.example.healthreminder.ui.reminders;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import com.example.healthreminder.R;
import com.example.healthreminder.data.HabitStore;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import java.util.ArrayList;

public class RappelsActivity extends ScreenActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_rappels);
        applyInsets();
        UiSession.initialize(this);
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        findViewById(R.id.add_reminder).setOnClickListener(view -> openForm(null));
        render();
        if (state == null && getIntent().hasExtra("reminderLabel")) {
            openForm(null);
        }
    }

    private void render() {
        LinearLayout list = findViewById(R.id.reminder_list);
        list.removeAllViews();
        ((TextView) findViewById(R.id.reminder_count)).setText(
                getString(R.string.ui_total_format, UiSession.reminders.size()));
        TextView empty = findViewById(R.id.reminder_empty);
        empty.setText(R.string.ui_empty_reminders);
        empty.setVisibility(UiSession.reminders.isEmpty() ? View.VISIBLE : View.GONE);
        for (UiSession.Reminder reminder : new ArrayList<>(UiSession.reminders)) {
            View row = UiKit.card(this, list, reminder.name,
                    getString(R.string.ui_reminder_format, reminder.time,
                            getString(HabitStore.FREQUENCIES[reminder.frequency]), typeLabel(reminder.type)));
            Switch active = row.findViewById(R.id.entry_toggle);
            active.setVisibility(View.VISIBLE);
            active.setChecked(reminder.active);
            active.setOnCheckedChangeListener((button, checked) -> reminder.active = checked);
            row.findViewById(R.id.entry_edit).setVisibility(View.VISIBLE);
            row.findViewById(R.id.entry_edit).setOnClickListener(view -> openForm(reminder));
            row.findViewById(R.id.entry_delete).setVisibility(View.VISIBLE);
            row.findViewById(R.id.entry_delete).setOnClickListener(view ->
                    UiKit.delete(this, reminder.name, () -> {
                        UiSession.reminders.remove(reminder);
                        render();
                    }));
        }
    }

    private String typeLabel(int type) {
        return getString(new int[]{R.string.ui_link_general,
                R.string.ui_link_habit, R.string.ui_link_medication}[type]);
    }

    private void openForm(UiSession.Reminder existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_reminder, null);
        EditText name = form.findViewById(R.id.reminder_name);
        Button time = form.findViewById(R.id.reminder_time);
        Spinner type = form.findViewById(R.id.reminder_type);
        Spinner frequency = form.findViewById(R.id.reminder_frequency);
        Switch active = form.findViewById(R.id.reminder_active);
        UiKit.spinner(this, type, R.string.ui_link_general, R.string.ui_link_habit, R.string.ui_link_medication);
        UiKit.spinner(this, frequency, HabitStore.FREQUENCIES);
        String suggestedTime = getIntent().getStringExtra("reminderTime");
        UiKit.time(this, time, existing != null ? existing.time : suggestedTime == null ? "09:00" : suggestedTime);
        active.setChecked(existing == null || existing.active);
        if (existing != null) {
            name.setText(existing.name);
            type.setSelection(existing.type);
            frequency.setSelection(existing.frequency);
        } else {
            name.setText(getIntent().getStringExtra("reminderLabel"));
            type.setSelection(getIntent().getIntExtra("reminderType", 0));
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.ui_add_reminder : R.string.ui_edit_reminder)
                .setView(form).setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null).create();
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String value = name.getText().toString().trim();
                    if (value.isEmpty()) {
                        name.setError(getString(R.string.ui_required));
                        return;
                    }
                    if (existing == null) {
                        UiSession.reminders.add(new UiSession.Reminder(value, time.getText().toString(),
                                type.getSelectedItemPosition(), frequency.getSelectedItemPosition(), active.isChecked()));
                    } else {
                        existing.name = value;
                        existing.time = time.getText().toString();
                        existing.type = type.getSelectedItemPosition();
                        existing.frequency = frequency.getSelectedItemPosition();
                        existing.active = active.isChecked();
                    }
                    dialog.dismiss();
                    render();
                }));
        dialog.show();
    }
}
