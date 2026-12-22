package com.chimericdream.opus.core.book;

import com.chimericdream.opus.core.Diagnostics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Applies {@code :::if_mod} and {@code :::unless_mod} fences to a page's Markdown before it is parsed.
 *
 * <p>Lines that don't apply (and the fence lines themselves) are blanked rather than removed, so line numbers in
 * diagnostics still match the file. Anything inside a code block is left alone.
 */
final class ModFences {
    private static final Pattern CODE_FENCE = Pattern.compile("^\\s*(`{3,}|~{3,})(.*)$");
    private static final Pattern OPEN = Pattern.compile("^ {0,3}:::\\s*(if_mod|unless_mod)(?:\\s+(.*?))?\\s*$");
    private static final Pattern CLOSE = Pattern.compile("^ {0,3}:::\\s*$");
    private static final Pattern OTHER = Pattern.compile("^ {0,3}:::.*$");

    private record Open(boolean passes, int line) {
    }

    private ModFences() {
    }

    /**
     * @param firstLine 1-based line of {@code markdown}'s first line within its file
     * @param mentioned collects every mod id a fence names
     */
    static String apply(String markdown, String path, int firstLine, Predicate<String> modLoaded, Set<String> mentioned, Diagnostics diagnostics) {
        if (!markdown.contains(":::")) {
            return markdown;
        }

        String[] lines = markdown.split("\n", -1);
        Deque<Open> open = new ArrayDeque<>();
        String codeFence = null;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            boolean shown = open.stream().allMatch(Open::passes);
            Matcher code = CODE_FENCE.matcher(line);

            if (codeFence != null) {
                // A code block ends at a fence of the same character, at least as long, with nothing after it.
                if (code.matches() && code.group(1).startsWith(codeFence) && code.group(2).isBlank()) {
                    codeFence = null;
                }
            } else if (code.matches() && !(code.group(1).startsWith("`") && code.group(2).contains("`"))) {
                // Backticks after the opening run make it inline code, not a block.
                codeFence = code.group(1);
            } else {
                Matcher opening = OPEN.matcher(line);
                if (opening.matches()) {
                    open.push(new Open(passes(opening.group(1), opening.group(2), path, firstLine + i, modLoaded, mentioned, diagnostics), firstLine + i));
                    lines[i] = "";
                    continue;
                }
                if (CLOSE.matcher(line).matches() && !open.isEmpty()) {
                    open.pop();
                    lines[i] = "";
                    continue;
                }
                if (shown && OTHER.matcher(line).matches()) {
                    diagnostics.warn(path, firstLine + i, "'" + line.strip() + "' is not a fence Opus knows; it is shown as text");
                }
            }

            if (!shown) {
                lines[i] = "";
            }
        }

        open.forEach(o -> diagnostics.error(path, o.line(), "fence is never closed with ':::'"));

        return String.join("\n", lines);
    }

    private static boolean passes(String key, String ids, String path, int line, Predicate<String> modLoaded, Set<String> mentioned, Diagnostics diagnostics) {
        List<String> mods = new ArrayList<>();
        if (ids != null) {
            for (String id : ids.split("[,\\s]+")) {
                if (!id.isEmpty()) {
                    ModCondition.checkId(id, path, line, diagnostics);
                    mods.add(id);
                }
            }
        }

        if (mods.isEmpty()) {
            diagnostics.warn(path, line, "':::" + key + "' names no mod");
            return true;
        }

        mentioned.addAll(mods);
        ModCondition condition = key.equals(ModCondition.IF_MOD)
            ? new ModCondition(mods, List.of())
            : new ModCondition(List.of(), mods);

        return condition.test(modLoaded);
    }
}
