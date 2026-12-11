package com.unfamoussoul.sapi.api.scheduler;

import io.papermc.paper.threadedregions.scheduler.RegionScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiFunction;
import java.util.function.Consumer;

/**
 * Региональный шедулер ({@code Bukkit.getRegionScheduler()}), привязанный к региону
 * конкретной локации или чанка.
 */
@SuppressWarnings("unused")
public final class RegionTaskScheduler {

    private final ModuleTaskTracker tracker;
    private final Location location;
    private final World world;
    private final int chunkX;
    private final int chunkZ;

    RegionTaskScheduler(@NotNull ModuleTaskTracker tracker, @NotNull Location location) {
        this.tracker = tracker;
        this.location = location;
        this.world = null;
        this.chunkX = 0;
        this.chunkZ = 0;
    }

    RegionTaskScheduler(@NotNull ModuleTaskTracker tracker, @NotNull World world, int chunkX, int chunkZ) {
        this.tracker = tracker;
        this.location = null;
        this.world = world;
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
    }

    /**
     * Выполнить задачу на ближайшем тике региона.
     */
    @NotNull
    public ScheduledTask run(@NotNull Runnable task) {
        return run(t -> task.run());
    }

    /**
     * Выполнить задачу на ближайшем тике региона.
     */
    @NotNull
    public ScheduledTask run(@NotNull Consumer<ScheduledTask> task) {
        RegionScheduler scheduler = Bukkit.getRegionScheduler();
        return trackOneShot((plugin, action) -> location != null
                ? scheduler.run(plugin, location, action)
                : scheduler.run(plugin, world, chunkX, chunkZ, action), task);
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
        RegionScheduler scheduler = Bukkit.getRegionScheduler();
        return trackOneShot((plugin, action) -> location != null
                ? scheduler.runDelayed(plugin, location, action, delayTicks)
                : scheduler.runDelayed(plugin, world, chunkX, chunkZ, action, delayTicks), task);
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
        RegionScheduler scheduler = Bukkit.getRegionScheduler();
        ScheduledTask scheduled = location != null
                ? scheduler.runAtFixedRate(tracker.plugin(), location, task::accept, initialDelayTicks, periodTicks)
                : scheduler.runAtFixedRate(tracker.plugin(), world, chunkX, chunkZ, task::accept, initialDelayTicks, periodTicks);
        tracker.track(scheduled);
        return scheduled;
    }

    private ScheduledTask trackOneShot(
            @NotNull BiFunction<org.bukkit.plugin.Plugin, Consumer<ScheduledTask>, ScheduledTask> scheduleFn,
            @NotNull Consumer<ScheduledTask> action
    ) {
        ScheduledTask[] holder = new ScheduledTask[1];
        ScheduledTask task = scheduleFn.apply(tracker.plugin(), t -> {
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
