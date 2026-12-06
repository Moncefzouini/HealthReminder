package com.example.healthreminder.ui.common;

import android.content.Context;
import com.example.healthreminder.R;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** État de présentation uniquement : aucun stockage, aucun réseau ni service système. */
public final class UiSession {
    public static final String[] KINDS = {"hydratation", "sommeil", "activite"};
    public static final int[] TITLES = {R.string.water_title, R.string.sleep_title, R.string.activity_title};
    public static final int[] UNITS = {R.string.ui_water_unit, R.string.ui_sleep_unit, R.string.ui_activity_unit};
    public static final double[] goals = {2000, 8, 30};
    public static final List<Measure> measures = new ArrayList<>();
    public static final List<Medication> medications = new ArrayList<>();
    public static final List<Reminder> reminders = new ArrayList<>();
    public static String fullName = "";
    public static String email = "";
    public static boolean notifications = true;
    public static boolean vibration = true;
    private static boolean initialized;

    private UiSession() { }

    public static void initialize(Context context) {
        if (initialized) {
            return;
        }
        initialized = true;
        double[] water = {1250, 1800, 1500, 2000, 1750, 1600, 1900};
        double[] sleep = {7, 7.5, 8, 6.5, 7.5, 8, 7};
        double[] activity = {20, 30, 45, 15, 25, 40, 30};
        for (int day = 0; day < 7; day++) {
            LocalDate date = LocalDate.now().minusDays(day);
            measures.add(new Measure(0, date, water[day], ""));
            measures.add(new Measure(1, date, sleep[day], day == 0 ? "23:00 → 06:00" : ""));
            measures.add(new Measure(2, date, activity[day], context.getString(R.string.ui_walk)));
        }
        medications.add(new Medication(context.getString(R.string.ui_medication_example),
                context.getString(R.string.ui_prescription_example), "08:00", true));
        reminders.add(new Reminder(context.getString(R.string.ui_reminder_water_example), "15:00", 1, 0, true));
        reminders.add(new Reminder(context.getString(R.string.ui_reminder_walk_example), "18:00", 1, 0, true));
    }

    public static int kindIndex(String kind) {
        for (int i = 0; i < KINDS.length; i++) {
            if (KINDS[i].equals(kind)) {
                return i;
            }
        }
        return 0;
    }

    public static double total(int kind, LocalDate date) {
        double result = 0;
        for (Measure entry : measures) {
            if (entry.kind == kind && entry.date.equals(date)) {
                result += entry.value;
            }
        }
        return result;
    }

    public static class Measure {
        public final int kind;
        public final LocalDate date;
        public final double value;
        public final String detail;

        public Measure(int kind, LocalDate date, double value, String detail) {
            this.kind = kind;
            this.date = date;
            this.value = value;
            this.detail = detail;
        }
    }

    public static class Medication {
        public String name;
        public String dosage;
        public String time;
        public boolean reminder;
        public boolean taken;

        public Medication(String name, String dosage, String time, boolean reminder) {
            this.name = name;
            this.dosage = dosage;
            this.time = time;
            this.reminder = reminder;
        }
    }

    public static class Reminder {
        public String name;
        public String time;
        public int type;
        public int frequency;
        public boolean active;

        public Reminder(String name, String time, int type, int frequency, boolean active) {
            this.name = name;
            this.time = time;
            this.type = type;
            this.frequency = frequency;
            this.active = active;
        }
    }
}
