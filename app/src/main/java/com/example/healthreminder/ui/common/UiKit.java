package com.example.healthreminder.ui.common;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import com.example.healthreminder.R;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/** Petits composants réutilisables pour les interfaces. */
public final class UiKit {
    private UiKit() { }

    public static String number(double value) {
        return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.FRANCE)).format(value);
    }

    public static String date(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));
    }

    public static void text(View root, int id, String value) {
        ((TextView) root.findViewById(id)).setText(value);
    }

    public static void spinner(Activity activity, Spinner spinner, int... labels) {
        String[] values = new String[labels.length];
        for (int i = 0; i < labels.length; i++) {
            values[i] = activity.getString(labels[i]);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(activity, android.R.layout.simple_spinner_item, values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    public static void time(Activity activity, Button button, String initial) {
        button.setText(initial);
        button.setOnClickListener(view -> {
            String[] parts = button.getText().toString().split(":");
            new TimePickerDialog(activity, (picker, hour, minute) ->
                    button.setText(String.format(Locale.ROOT, "%02d:%02d", hour, minute)),
                    Integer.parseInt(parts[0]), Integer.parseInt(parts[1]), true).show();
        });
    }

    public static void chooseDate(Activity activity, LocalDate current, Consumer<LocalDate> callback) {
        new DatePickerDialog(activity, (picker, year, month, day) ->
                callback.accept(LocalDate.of(year, month + 1, day)),
                current.getYear(), current.getMonthValue() - 1, current.getDayOfMonth()).show();
    }

    public static View card(Activity activity, ViewGroup parent, String title, String detail) {
        View row = activity.getLayoutInflater().inflate(R.layout.item_ui_entry, parent, false);
        text(row, R.id.entry_title, title);
        text(row, R.id.entry_detail, detail);
        row.findViewById(R.id.entry_toggle).setVisibility(View.GONE);
        row.findViewById(R.id.entry_edit).setVisibility(View.GONE);
        row.findViewById(R.id.entry_delete).setVisibility(View.GONE);
        row.findViewById(R.id.entry_reminder).setVisibility(View.GONE);
        parent.addView(row);
        return row;
    }

    public static void delete(Activity activity, String name, Runnable action) {
        new AlertDialog.Builder(activity).setTitle(R.string.ui_delete_title)
                .setMessage(activity.getString(R.string.delete_confirmation, name))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> action.run()).show();
    }

    public static double positive(EditText field) {
        try {
            double value = Double.parseDouble(field.getText().toString().trim().replace(',', '.'));
            return Double.isFinite(value) && value > 0 ? value : -1;
        } catch (NumberFormatException error) {
            return -1;
        }
    }
}
