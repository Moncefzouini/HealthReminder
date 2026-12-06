package com.example.healthreminder.data;

import com.example.healthreminder.R;

import java.util.ArrayList;

/**
 * Données d’interface partagées en mémoire, réinitialisées à l’arrêt du processus.
 */
public final class HabitStore {
    public static String firstName = "Moncef";
    public static final int[] CATEGORIES = {R.string.category_water, R.string.category_sport, R.string.category_sleep, R.string.category_other};
    public static final int[] FREQUENCIES = {R.string.daily, R.string.weekdays, R.string.weekly};
    public static final ArrayList<Habit> habits = new ArrayList<>();

    static {
        habits.add(new Habit("Boire de l’eau", 0, 0, true));
        habits.add(new Habit("Marcher 30 minutes", 1, 0, false));
        habits.add(new Habit("Dormir à heure régulière", 2, 0, false));
    }

    private HabitStore() {
    }

    public static class Habit {
        public String name;
        public int category, frequency;
        public boolean done;

        public Habit(String name, int category, int frequency, boolean done) {
            this.name = name;
            this.category = category;
            this.frequency = frequency;
            this.done = done;
        }
    }

    public static int completed() {
        int count = 0;
        for (Habit h : habits)
            if (h.done)
                count++;
        return count;
    }
}
