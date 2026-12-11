package com.unfamoussoul.sapi.api.scheduler;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;

/**
 * API шедулеров для модулей.
 * <p>
 * Все задачи, зарегистрированные через этот фасад, автоматически отменяются при
 * выгрузке модуля.
 * <pre><code>
 *     getScheduler().global().runAtFixedRate(task -&gt; tick(), 0L, 20L);
 *     getScheduler().async().runDelayed(() -&gt; heavyIo(), 5, TimeUnit.SECONDS);
 *     getScheduler().region(spawn).run(() -&gt; buildStructure());
 *     getScheduler().entity(player).runAtFixedRate(task -&gt; checkPlayer(), () -&gt; {}, 0L, 40L);
 * </code></pre>
 *
 * @see GlobalTaskScheduler
 * @see AsyncTaskScheduler
 * @see RegionTaskScheduler
 * @see EntityTaskScheduler
 */
@SuppressWarnings("unused")
public final class ModuleScheduler {

    private final ModuleTaskTracker tracker;
    private final GlobalTaskScheduler global;
    private final AsyncTaskScheduler async;

    public ModuleScheduler(@NotNull ModuleTaskTracker tracker) {
        this.tracker = tracker;
        this.global = new GlobalTaskScheduler(tracker);
        this.async = new AsyncTaskScheduler(tracker);
    }

    /**
     * Глобальный шедулер.
     */
    @NotNull
    public GlobalTaskScheduler global() {
        return global;
    }

    /**
     * Асинхронный шедулер.
     */
    @NotNull
    public AsyncTaskScheduler async() {
        return async;
    }

    /**
     * Региональный шедулер по локации.
     */
    @NotNull
    public RegionTaskScheduler region(@NotNull Location location) {
        return new RegionTaskScheduler(tracker, location);
    }

    /**
     * Региональный шедулер по номерам чанка.
     */
    @NotNull
    public RegionTaskScheduler region(@NotNull World world, int chunkX, int chunkZ) {
        return new RegionTaskScheduler(tracker, world, chunkX, chunkZ);
    }

    /**
     * Шедулер сущности.
     */
    @NotNull
    public EntityTaskScheduler entity(@NotNull Entity entity) {
        return new EntityTaskScheduler(tracker, entity);
    }

    /**
     * Отменить все зарегистрированные модулем задачи. Вызывается автоматически при
     * выгрузке модуля.
     */
    public void cancelAll() {
        tracker.cancelAll();
    }
}
