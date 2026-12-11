package com.unfamoussoul.sapi.api.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * Глобальный региональный шедулер ({@code Bukkit.getGlobalRegionScheduler()}).
 */
@SuppressWarnings("unused")
public final class GlobalTaskScheduler {

    private final ModuleTaskTracker tracker;

    GlobalTaskScheduler(@NotNull ModuleTaskTracker tracker) {
        this.tracker = tracker;
    }

    /**
     * Выполнить задачу на ближайшем тике.
     */
    @NotNull
    public ScheduledTask run(@NotNull Runnable task) {
        return run(t -> task.run());
    }

    /**
     * Выполнить задачу на ближайшем тике.
     */
    @NotNull
    public ScheduledTask run(@NotNull Consumer<ScheduledTask> task) {
        return trackOneShot(action -> Bukkit.getGlobalRegionScheduler().run(tracker.plugin(), action), task);
    }

    /**
     * Выполнить задачу через {@code delayTicks} тиков.
     */
    @NotNull
    public ScheduledTask runDelayed(@NotNull Runnable task, long delayTicks) {
        return runDelayed(t -> task.run(), delayTicks);
    }

    /**
     * Выполнить задачу через {@code delayTicks} тиков.
     */
    @NotNull
    public ScheduledTask runDelayed(@NotNull Consumer<ScheduledTask> task, long delayTicks) {
        return trackOneShot(action -> Bukkit.getGlobalRegionScheduler().runDelayed(tracker.plugin(), action, delayTicks), task);
    }

    /**
     * Повторять задачу каждые {@code periodTicks} тиков, начиная через {@code initialDelayTicks}.
     */
    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Runnable task, long initialDelayTicks, long periodTicks) {
        return runAtFixedRate(t -> task.run(), initialDelayTicks, periodTicks);
    }

    /**
     * Повторять задачу каждые {@code periodTicks} тиков, начиная через {@code initialDelayTicks}.
     */
    @NotNull
    public ScheduledTask runAtFixedRate(@NotNull Consumer<ScheduledTask> task, long initialDelayTicks, long periodTicks) {
        ScheduledTask scheduled = Bukkit.getGlobalRegionScheduler()
                .runAtFixedRate(tracker.plugin(), task, initialDelayTicks, periodTicks);
        tracker.track(scheduled);
        return scheduled;
    }

    private ScheduledTask trackOneShot(
            @NotNull java.util.function.Function<Consumer<ScheduledTask>, ScheduledTask> scheduleFn,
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
