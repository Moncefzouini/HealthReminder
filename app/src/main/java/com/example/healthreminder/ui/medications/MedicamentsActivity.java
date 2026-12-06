package com.example.healthreminder.ui.medications;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import com.example.healthreminder.R;
import com.example.healthreminder.ui.common.ScreenActivity;
import com.example.healthreminder.ui.common.UiKit;
import com.example.healthreminder.ui.common.UiSession;
import com.example.healthreminder.ui.reminders.RappelsActivity;
import java.util.ArrayList;

public class MedicamentsActivity extends ScreenActivity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_medicaments);
        applyInsets();
        UiSession.initialize(this);
        findViewById(R.id.ui_back).setOnClickListener(view -> finish());
        findViewById(R.id.add_medication).setOnClickListener(view -> openForm(null));
        render();
    }

    private void render() {
        LinearLayout list = findViewById(R.id.medication_list);
        list.removeAllViews();
        ((TextView) findViewById(R.id.medication_count)).setText(
                getString(R.string.ui_total_format, UiSession.medications.size()));
        TextView empty = findViewById(R.id.medication_empty);
        empty.setText(R.string.ui_empty_medications);
        empty.setVisibility(UiSession.medications.isEmpty() ? View.VISIBLE : View.GONE);
        for (UiSession.Medication medication : new ArrayList<>(UiSession.medications)) {
            View row = UiKit.card(this, list, medication.name,
                    getString(R.string.ui_medication_format, medication.time, medication.dosage));
            Switch taken = row.findViewById(R.id.entry_toggle);
            taken.setText(R.string.ui_taken);
            taken.setVisibility(View.VISIBLE);
            taken.setChecked(medication.taken);
            taken.setOnCheckedChangeListener((button, checked) -> medication.taken = checked);
            row.findViewById(R.id.entry_edit).setVisibility(View.VISIBLE);
            row.findViewById(R.id.entry_edit).setOnClickListener(view -> openForm(medication));
            row.findViewById(R.id.entry_delete).setVisibility(View.VISIBLE);
            row.findViewById(R.id.entry_delete).setOnClickListener(view ->
                    UiKit.delete(this, medication.name, () -> {
                        UiSession.medications.remove(medication);
                        render();
                    }));
            row.findViewById(R.id.entry_reminder).setVisibility(View.VISIBLE);
            row.findViewById(R.id.entry_reminder).setOnClickListener(view -> startActivity(
                    new Intent(this, RappelsActivity.class)
                            .putExtra("reminderLabel", medication.name)
                            .putExtra("reminderTime", medication.time)
                            .putExtra("reminderType", 2)));
        }
    }

    private void openForm(UiSession.Medication existing) {
        View form = getLayoutInflater().inflate(R.layout.dialog_medication, null);
        EditText name = form.findViewById(R.id.medication_name);
        EditText dosage = form.findViewById(R.id.medication_dosage);
        Button time = form.findViewById(R.id.medication_time);
        Switch reminder = form.findViewById(R.id.medication_reminder);
        UiKit.time(this, time, existing == null ? "08:00" : existing.time);
        reminder.setChecked(existing == null || existing.reminder);
        if (existing != null) {
            name.setText(existing.name);
            dosage.setText(existing.dosage);
        }
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.ui_add_medication : R.string.ui_edit_medication)
                .setView(form).setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null).create();
        dialog.setOnShowListener(unused -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String value = name.getText().toString().trim();
                    if (value.isEmpty()) {
                        name.setError(getString(R.string.ui_required));
                        return;
                    }
                    String indication = dosage.getText().toString().trim();
                    if (indication.isEmpty()) {
                        dosage.setError(getString(R.string.ui_required));
                        return;
                    }
                    if (existing == null) {
                        UiSession.medications.add(new UiSession.Medication(value, indication,
                                time.getText().toString(), reminder.isChecked()));
                    } else {
                        existing.name = value;
                        existing.dosage = indication;
                        existing.time = time.getText().toString();
                        existing.reminder = reminder.isChecked();
                    }
                    dialog.dismiss();
                    render();
                }));
        dialog.show();
    }
}
