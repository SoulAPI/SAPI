package com.unfamoussoul.sapi.api.library;

import com.unfamoussoul.sapi.module.SAPIModule;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Описание зависимости, которую модуль подгружает в рантайме через
 * {@link SAPIModule#loadLibrary(LibraryDependency)}.
 * <p>
 * Зависимость скачивается при запуске модуля на сервер вместе с транзитными зависимостями.
 * <pre><code>
 *     loadLibrary(LibraryDependency.builder("net.dv8tion:JDA:6.5.0")
 *             .mavenCentral()
 *             .repository("jitpack", "https://jitpack.io")
 *             .build());
 * </code></pre>
 */
@SuppressWarnings("unused")
public final class LibraryDependency {

    private final String coordinates;
    private final List<LibraryRepository> repositories;

    private LibraryDependency(@NotNull String coordinates, @NotNull List<LibraryRepository> repositories) {
        this.coordinates = coordinates;
        this.repositories = Collections.unmodifiableList(repositories);
    }

    /**
     * Координаты артефакта в формате {@code group:artifact:version}.
     */
    @NotNull
    public String coordinates() {
        return coordinates;
    }

    /**
     * Репозитории, из которых будет резолвиться артефакт.
     */
    @NotNull
    public List<LibraryRepository> repositories() {
        return repositories;
    }

    /**
     * Создать билдер зависимости.
     *
     * @param coordinates координаты артефакта {@code group:artifact:version}
     */
    @NotNull
    public static Builder builder(@NotNull String coordinates) {
        return new Builder(coordinates);
    }

    /**
     * Билдер {@link LibraryDependency}.
     */
    public static final class Builder {

        private final String coordinates;
        private final List<LibraryRepository> repositories = new ArrayList<>();

        private Builder(@NotNull String coordinates) {
            this.coordinates = coordinates;
        }

        /**
         * Добавить репозиторий.
         *
         * @param id  идентификатор репозитория
         * @param url адрес репозитория
         */
        @NotNull
        public Builder repository(@NotNull String id, @NotNull String url) {
            repositories.add(new LibraryRepository(id, url));
            return this;
        }

        /**
         * Добавить репозиторий.
         */
        @NotNull
        public Builder repository(@NotNull LibraryRepository repository) {
            repositories.add(repository);
            return this;
        }

        /**
         * Добавить Maven Central.
         */
        @NotNull
        public Builder mavenCentral() {
            repositories.add(LibraryRepository.MAVEN_CENTRAL);
            return this;
        }

        /**
         * Собрать {@link LibraryDependency}. Если репозитории не заданы, используется Maven Central.
         */
        @NotNull
        public LibraryDependency build() {
            if (repositories.isEmpty()) {
                repositories.add(LibraryRepository.MAVEN_CENTRAL);
            }
            return new LibraryDependency(coordinates, repositories);
        }
    }
}
