package de.enwaffel.pge;

import java.util.PriorityQueue;

public final class Timer {

    private static final PriorityQueue<Task> TASKS = new PriorityQueue<>();

    private static float now = 0f;
    private static long nextId = 0;

    private Timer() {}

    public static Task after(float delay, Runnable runnable) {
        return schedule(delay, 0f, runnable);
    }

    public static Task every(float interval, Runnable runnable) {
        return every(interval, interval, runnable);
    }

    public static Task every(float initialDelay, float interval, Runnable runnable) {
        if (interval <= 0f) {
            throw new IllegalArgumentException("interval must be > 0, got " + interval);
        }
        return schedule(initialDelay, interval, runnable);
    }

    public static void cancelAll() {
        TASKS.clear();
    }

    private static Task schedule(float delay, float interval, Runnable runnable) {
        Task task = new Task(now + delay, interval, nextId++, runnable);
        TASKS.add(task);
        return task;
    }

    static void update(float delta) {
        now += delta;

        Task task;
        while ((task = TASKS.peek()) != null && task.fireTime <= now) {
            TASKS.poll();

            if (task.cancelled) continue;

            try {
                task.runnable.run();
            } catch (Throwable t) {
                t.printStackTrace(System.err);
            }

            if (task.interval > 0f && !task.cancelled) {
                task.fireTime += task.interval;
                TASKS.add(task);
            }
        }
    }

    public static final class Task implements Comparable<Task> {

        private float fireTime;
        private final float interval;
        private final long id;
        private final Runnable runnable;
        private boolean cancelled = false;

        private Task(float fireTime, float interval, long id, Runnable runnable) {
            this.fireTime = fireTime;
            this.interval = interval;
            this.id = id;
            this.runnable = runnable;
        }

        public void cancel() {
            cancelled = true;
        }

        public boolean isCancelled() {
            return cancelled;
        }

        @Override
        public int compareTo(Task o) {
            int c = Float.compare(fireTime, o.fireTime);
            return c != 0 ? c : Long.compare(id, o.id);
        }

    }

}
