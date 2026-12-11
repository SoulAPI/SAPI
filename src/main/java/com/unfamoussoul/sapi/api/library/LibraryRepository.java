package com.unfamoussoul.sapi.api.library;

import org.jetbrains.annotations.NotNull;

/**
 * Maven-репозиторий, из которого загружается библиотека.
 * Соответствует удалённому репозиторию aether ({@code RemoteRepository}).
 *
 * @param id  уникальный идентификатор репозитория (например "central")
 * @param url адрес репозитория (например "<a href="https://repo1.maven.org/maven2/">https://repo1.maven.org/maven2/</a>")
 */
public record LibraryRepository(@NotNull String id, @NotNull String url) {

    /**
     * Зеркало Maven Central по умолчанию.
     */
    public static final LibraryRepository MAVEN_CENTRAL =
            new LibraryRepository("central", "https://repo.maven.apache.org/maven2/");
}
