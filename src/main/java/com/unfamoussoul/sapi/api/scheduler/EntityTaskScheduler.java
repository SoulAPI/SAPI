package com.unfamoussoul.sapi.api.scheduler;

import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Шедулер сущности ({@code entity.getScheduler()}) - задачи следуют за сущностью между
 * регионами. Время задаётся в тиках. Каждый метод принимает {@code retired}-колбэк,
 * который выполняется, если сущность была удалена до запуска задачи.
 * <p>
 * Планирование может вернуть {@code null}, если сущность уже удалена (retired) в момент
 * вызова - в этом случае задача не регистрируется.
 */
@SuppressWarnings("unused")
public final class EntityTaskScheduler {

    private final ModuleTaskTracker tracker;
    private final Entity entity;

    EntityTaskScheduler(@NotNull ModuleTaskTracker tracker, @NotNull Entity entity) {
        this.tracker = tracker;
        this.entity = entity;
    }

    /**
     * Выполнить задачу на ближайшем тике сущности.
     */
    @Nullable
    public ScheduledTask run(@NotNull Runnable task, @NotNull Runnable retired) {
        return run(t -> task.run(), retired);
    }

    /**
     * Выполнить задачу на ближайшем тике сущности.
     */
    @Nullable
    public ScheduledTask run(@NotNull Consumer<ScheduledTask> task, @NotNull Runnable retired) {
        EntityScheduler scheduler = entity.getScheduler();
        return trackOneShot(action -> scheduler.run(tracker.plugin(), action, retired), task);
    }

    /**
     * Выполнить задачу через {@code delayTicks} тиков.
     */
    @Nullable
    public ScheduledTask runDelayed(@NotNull Runnable task, @NotNull Runnable retired, long delayTicks) {
        return runDelayed(t -> task.run(), retired, delayTicks);
    }

    /**
     * Выполнить задачу через {@code delayTicks} тиков.
     */
    @Nullable
    public ScheduledTask runDelayed(@NotNull Consumer<ScheduledTask> task, @NotNull Runnable retired, long delayTicks) {
        EntityScheduler scheduler = entity.getScheduler();
        return trackOneShot(action -> scheduler.runDelayed(tracker.plugin(), action, retired, delayTicks), task);
    }

    /**
     * Повторять задачу каждые {@code periodTicks} тиков, начиная через {@code initialDelayTicks}.
     */
    @Nullable
    public ScheduledTask runAtFixedRate(@NotNull Runnable task, @NotNull Runnable retired, long initialDelayTicks, long periodTicks) {
        return runAtFixedRate(t -> task.run(), retired, initialDelayTicks, periodTicks);
    }

    /**
     * Повторять задачу каждые {@code periodTicks} тиков, начиная через {@code initialDelayTicks}.
     */
    @Nullable
    public ScheduledTask runAtFixedRate(@NotNull Consumer<ScheduledTask> task, @NotNull Runnable retired, long initialDelayTicks, long periodTicks) {
        ScheduledTask scheduled = entity.getScheduler()
                .runAtFixedRate(tracker.plugin(), task, retired, initialDelayTicks, periodTicks);
        if (scheduled != null) {
            tracker.track(scheduled);
        }
        return scheduled;
    }

    @Nullable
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
        if (task != null) {
            tracker.track(task);
        }
        return task;
    }
}
