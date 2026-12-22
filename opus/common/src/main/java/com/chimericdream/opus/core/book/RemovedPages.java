package com.chimericdream.opus.core.book;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/**
 * What a mod condition left out of a book. We only remember how these pages could be linked to, so a link to one can
 * be told apart from a broken link.
 */
final class RemovedPages {
    private final Set<String> files = new TreeSet<>();
    private final Set<String> rawPaths = new TreeSet<>();
    private final Set<String> ids = new TreeSet<>();
    private final Set<String> aliases = new TreeSet<>();

    /** @param file the page's path in the book, such as {@code 01-blocks/02-bricks.md} */
    void add(String file, List<String> pageAliases) {
        files.add(file);
        aliases.addAll(pageAliases);

        String raw = Book.stripMd(file);
        rawPaths.add(raw);
        ids.add(Book.stripDecorations(raw));

        // The folders above it may have gone too. Loaded folders win when a link is resolved, so it's safe to list them all.
        for (int slash = raw.lastIndexOf('/'); slash > 0; slash = raw.lastIndexOf('/', slash - 1)) {
            String dir = raw.substring(0, slash);
            rawPaths.add(dir);
            ids.add(Book.stripDecorations(dir));
        }
    }

    boolean matches(String normalizedPath) {
        return rawPaths.contains(normalizedPath)
            || ids.contains(Book.stripDecorations(normalizedPath))
            || aliases.contains(normalizedPath);
    }

    Set<String> files() {
        return Collections.unmodifiableSet(files);
    }
}
