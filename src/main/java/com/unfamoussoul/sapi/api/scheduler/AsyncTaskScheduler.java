package com.unfamoussoul.sapi.api.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Асинхронный шедулер ({@code Bukkit.getAsyncScheduler()}) - задачи выполняются вне
 * тикающих потоков. Время задаётся в {@link TimeUnit}. Все задачи хранятся в модуле и
 * отменяются при его выгрузке.
 */
@SuppressWarnings("unused")
public final class AsyncTaskScheduler {

    private final ModuleTaskTracker tracker;

    AsyncTaskScheduler(@NotNull ModuleTaskTracker tracker) {
        this.tracker = tracker;
    }

    /**
     * Выполнить задачу как можно скорее в асинхронном потоке.
     */
    @NotNull
    public ScheduledTask runNow(@NotNull Runnable task) {
        return runNow(t -> task.run());
    }

    /**
     * Выполнить задачу как можно скорее в асинхронном потоке.
     */
    @NotNull
    public ScheduledTask runNow(@NotNull Consumer<ScheduledTask> task) {
        return trackOneShot(action -> Bukkit.getAsyncScheduler().runNow(tracker.plugin(), action), task);
    }

    /**
     * Выполнить задачу через {@code delay} единиц {@code unit}.
     */
    @NotNull
    public ScheduledTask runDelayed(@NotNull Runnable task, long delay, @NotNull TimeUnit unit) {
        return runDelayed(t -> task.run(), delay, unit);
    }

    /**
     * Выполнить задачу через {@code delay} единиц {@code unit}.
     */
    @NotNull
    public ScheduledTask runDelayed(@NotNull Consumer<ScheduledTask> task, long delay, @NotNull TimeUnit unit) {
        return trackOneShot(action -> Bukkit.getAsyncScheduler().runDelayed(tracker.plugin(), action, delay, unit), task);
    }

    /**
     * Повторять задачу каждые {@code period} единиц {@code unit}, начиная через {@code initialDelay}.
     */
    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Runnable task, long initialDelay, long period, @NotNull TimeUnit unit) {
        return runAtFixedRate(t -> task.run(), initialDelay, period, unit);
    }

    /**
     * Повторять задачу каждые {@code period} единиц {@code unit}, начиная через {@code initialDelay}.
     */
    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Consumer<ScheduledTask> task, long initialDelay, long period, @NotNull TimeUnit unit) {
        ScheduledTask scheduled = Bukkit.getAsyncScheduler()
                .runAtFixedRate(tracker.plugin(), task::accept, initialDelay, period, unit);
        tracker.track(scheduled);
        return scheduled;
    }

    private ScheduledTask trackOneShot(
            @NotNull Function<Consumer<ScheduledTask>, ScheduledTask> scheduleFn,
            @NotNull Consumer<ScheduledTask> action
    ) {
        ScheduledTask[] holder = new ScheduledTask[1];
        ScheduledTask task = scheduleFn.apply(t -> {
            try {
                action.accept(t);
            } finally {
                tracker.untrack(holder[0] != null ? holder[0] : t);
            }
        });
        holder[0] = task;
        tracker.track(task);
        return task;
    }
}
