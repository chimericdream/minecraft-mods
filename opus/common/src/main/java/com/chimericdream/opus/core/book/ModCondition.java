package com.chimericdream.opus.core.book;

import com.chimericdream.opus.core.Diagnostics;
import com.chimericdream.opus.core.frontmatter.Frontmatter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Which mods a page (or part of a page) depends on. Every {@code ifMods} entry must be loaded and no
 * {@code unlessMods} entry may be.
 */
record ModCondition(List<String> ifMods, List<String> unlessMods) {
    static final String IF_MOD = "if_mod";
    static final String UNLESS_MOD = "unless_mod";

    static final ModCondition ALWAYS = new ModCondition(List.of(), List.of());

    private static final Pattern MOD_ID = Pattern.compile("[a-z][a-z0-9_\\-]{1,63}");

    boolean isAlways() {
        return ifMods.isEmpty() && unlessMods.isEmpty();
    }

    boolean test(Predicate<String> modLoaded) {
        return ifMods.stream().allMatch(modLoaded) && unlessMods.stream().noneMatch(modLoaded);
    }

    List<String> mods() {
        List<String> out = new ArrayList<>(ifMods);
        out.addAll(unlessMods);
        return out;
    }

    static ModCondition of(Frontmatter fm, String path, Diagnostics diagnostics) {
        List<String> ifMods = read(fm, IF_MOD, path, diagnostics);
        List<String> unlessMods = read(fm, UNLESS_MOD, path, diagnostics);
        return ifMods.isEmpty() && unlessMods.isEmpty() ? ALWAYS : new ModCondition(ifMods, unlessMods);
    }

    private static List<String> read(Frontmatter fm, String key, String path, Diagnostics diagnostics) {
        if (!fm.keys().contains(key)) {
            return List.of();
        }

        List<String> ids = fm.stringList(key);
        if (ids.isEmpty()) {
            diagnostics.warn(path, 0, "'" + key + "' names no mod");
        }
        ids.forEach(id -> checkId(id, path, 0, diagnostics));

        return ids;
    }

    static void checkId(String id, String path, int line, Diagnostics diagnostics) {
        if (!MOD_ID.matcher(id).matches()) {
            diagnostics.warn(path, line, "'" + id + "' is not a mod id");
        }
    }
}
