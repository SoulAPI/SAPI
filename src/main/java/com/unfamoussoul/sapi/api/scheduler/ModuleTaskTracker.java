package com.unfamoussoul.sapi.api.scheduler;

import com.unfamoussoul.sapi.module.SAPIModule;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

/**
 * Мост между публичным {@link ModuleScheduler} и внутренним трекингом задач модуля.
 * <p>
 * Реализуется на стороне плагина: хранит зарегистрированные {@link ScheduledTask} и
 * отменяет их при выгрузке модуля. Не нужно взаимодействовать с этим
 * интерфейсом напрямую - он используется через
 * {@link SAPIModule#getScheduler()}.
 */
public interface ModuleTaskTracker {

    @NotNull
    Plugin plugin();

    /**
     * Зарегистрировать задачу для автоматической отмены при выгрузке модуля.
     */
    void track(@NotNull ScheduledTask task);

    /**
     * Снять задачу с трекинга (одноразовые задачи снимают себя после выполнения).
     */
    void untrack(@NotNull ScheduledTask task);

    /**
     * Отменить и снять с трекинга все зарегистрированные задачи.
     */
    void cancelAll();
}
