package com.chimericdream.opus.core.book;

import com.chimericdream.opus.core.Diagnostics;
import com.chimericdream.opus.core.frontmatter.Frontmatter;
import com.chimericdream.opus.core.markdown.MarkdownParser;
import com.chimericdream.opus.core.model.Block;
import com.chimericdream.opus.core.model.Document;
import com.chimericdream.opus.core.model.Inline;
import com.chimericdream.opus.core.model.Style;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;

/**
 * Builds a {@link Book} from a {@link BookSource}: folders become chapters, Markdown files become pages, and a
 * folder's {@code index.md} is that chapter's own page. Problems never abort the load; they are recorded in the
 * {@link Diagnostics} and the rest of the book still loads.
 *
 * <p>Pages, chapters and parts of pages that depend on a mod are left out here, so nothing further along (contents,
 * search, tags, page arrows) has to know about conditions.
 */
public final class BookLoader {
    private static final Set<String> KNOWN_KEYS = Set.of(
        "title", "icon", "order", "tags", "summary", "description", "hidden", "requires", "aliases", "since",
        ModCondition.IF_MOD, ModCondition.UNLESS_MOD
    );

    private final Diagnostics diagnostics;
    private final Map<String, BookNode> chapters = new LinkedHashMap<>();

    private final Predicate<String> modLoaded;
    private final Set<String> conditionMods = new TreeSet<>();
    private final RemovedPages removed = new RemovedPages();

    private BookLoader(Predicate<String> modLoaded, Diagnostics diagnostics) {
        this.modLoaded = modLoaded;
        this.diagnostics = diagnostics;
    }

    /** Loads the book as it looks with no other mods installed. */
    public static Book load(String bookId, BookSource source, BookMeta meta, Diagnostics diagnostics) {
        return load(bookId, source, meta, diagnostics, mod -> false);
    }

    /** @param modLoaded answers {@code if_mod} and {@code unless_mod} conditions */
    public static Book load(String bookId, BookSource source, BookMeta meta, Diagnostics diagnostics, Predicate<String> modLoaded) {
        return new BookLoader(modLoaded, diagnostics).run(bookId, source, meta);
    }

    private Book run(String bookId, BookSource source, BookMeta meta) {
        BookNode root = new BookNode("", BookNode.Kind.CHAPTER, "", "");
        root.setTitle(meta.title() != null ? meta.title() : bookId);
        root.setIcon(IconRef.parse(meta.icon()));
        root.setSummary(meta.description());
        chapters.put("", root);

        List<String> files = source.list().stream()
            .filter(f -> f.toLowerCase(Locale.ROOT).endsWith(".md"))
            .filter(f -> !isPrivate(f))
            .sorted()
            .toList();

        Map<String, Frontmatter> frontmatter = new LinkedHashMap<>();
        for (String file : files) {
            frontmatter.put(file, Frontmatter.parse(source.readText(file).orElse(""), diagnostics, file));
        }

        // index.md sorts after numbered pages, so chapter conditions have to be read before any page is added.
        Set<String> removedDirs = removedDirs(frontmatter);

        for (String file : files) {
            Frontmatter fm = frontmatter.get(file);
            String dir = dirOf(file);
            boolean index = isIndex(file);

            // Run the fences even on a page we drop, so their mistakes are reported and their mods are listed.
            String body = ModFences.apply(fm.body(), file, fm.bodyStartLine(), modLoaded, conditionMods, diagnostics);

            boolean excluded = isWithin(dir, removedDirs);
            if (!index) {
                ModCondition condition = ModCondition.of(fm, file, diagnostics);
                conditionMods.addAll(condition.mods());
                excluded = excluded || !condition.test(modLoaded);
            }
            if (excluded) {
                removed.add(file, fm.stringList("aliases"));
                continue;
            }

            BookNode chapter = chapter(dir);
            String name = file.substring(file.lastIndexOf('/') + 1);

            BookNode node;
            if (index) {
                node = chapter;
            } else {
                String id = Book.stripDecorations(Book.stripMd(file));
                node = new BookNode(id, BookNode.Kind.PAGE, dir, name);
                node.setTitle(humanize(Book.stripPrefix(Book.stripMd(name))));
                node.setOrder(Book.numericPrefix(name));
                chapter.addChild(node);
            }

            fill(node, fm, body, file);
        }

        root.sortChildren(
            Comparator.comparingDouble((BookNode n) -> n.order() != null ? n.order() : Double.MAX_VALUE)
                .thenComparing(n -> n.sourceName().toLowerCase(Locale.ROOT))
        );

        chapters.values().forEach(BookLoader::listContentsIfNoPage);

        Book book = new Book(bookId, meta, root, removed, conditionMods, diagnostics);
        book.validateLinks(diagnostics);
        return book;
    }

    /**
     * A folder with no {@code index.md} still gets a page: a list of what is inside it, linked, so selecting the
     * chapter is never a dead end. (Search ignores these generated pages.)
     */
    private static void listContentsIfNoPage(BookNode chapter) {
        if (chapter.sourcePath() != null) {
            return;
        }

        List<Block.ListItem> items = new ArrayList<>();
        for (BookNode child : chapter.children()) {
            if (child.hidden()) {
                continue;
            }

            List<Inline> line = new ArrayList<>();
            line.add(new Inline.Link("/" + child.id(), null, List.of(new Inline.Text(child.title(), Style.PLAIN)), 0));
            if (child.summary() != null && !child.summary().isBlank()) {
                line.add(new Inline.Text(" - " + child.summary(), Style.PLAIN));
            }
            items.add(new Block.ListItem(null, List.of(new Block.Paragraph(line))));
        }

        if (!items.isEmpty()) {
            chapter.setDocument(new Document(List.of(new Block.ListBlock(false, 1, items))));
        }
    }

    /** Files or folders starting with {@code _} or {@code .} are drafts/private and never loaded. */
    private static boolean isPrivate(String path) {
        for (String segment : path.split("/")) {
            if (segment.startsWith("_") || segment.startsWith(".")) {
                return true;
            }
        }

        return false;
    }

    /** The folders whose own {@code index.md} condition fails. The home page's condition is ignored. */
    private Set<String> removedDirs(Map<String, Frontmatter> frontmatter) {
        Set<String> out = new TreeSet<>();
        frontmatter.forEach((file, fm) -> {
            if (!isIndex(file)) {
                return;
            }

            ModCondition condition = ModCondition.of(fm, file, diagnostics);
            conditionMods.addAll(condition.mods());

            String dir = dirOf(file);
            if (dir.isEmpty()) {
                if (!condition.isAlways()) {
                    diagnostics.warn(file, 0, "the home page is always shown; its mod condition is ignored");
                }
            } else if (!condition.test(modLoaded)) {
                out.add(dir);
            }
        });

        return out;
    }

    private static boolean isIndex(String file) {
        return file.substring(file.lastIndexOf('/') + 1).equalsIgnoreCase("index.md");
    }

    private static String dirOf(String file) {
        int slash = file.lastIndexOf('/');
        return slash < 0 ? "" : file.substring(0, slash);
    }

    private static boolean isWithin(String dir, Set<String> dirs) {
        return dirs.stream().anyMatch(d -> dir.equals(d) || dir.startsWith(d + "/"));
    }

    private BookNode chapter(String dir) {
        BookNode existing = chapters.get(dir);
        if (existing != null) {
            return existing;
        }

        int slash = dir.lastIndexOf('/');
        String parentDir = slash < 0 ? "" : dir.substring(0, slash);
        String name = slash < 0 ? dir : dir.substring(slash + 1);

        BookNode parent = chapter(parentDir);
        BookNode node = new BookNode(Book.stripDecorations(dir), BookNode.Kind.CHAPTER, dir, name);
        node.setTitle(humanize(Book.stripPrefix(name)));
        node.setOrder(Book.numericPrefix(name));
        parent.addChild(node);
        chapters.put(dir, node);
        return node;
    }

    private void fill(BookNode node, Frontmatter fm, String body, String path) {
        for (String key : fm.keys()) {
            if (!KNOWN_KEYS.contains(key) && !key.startsWith("x-")) {
                diagnostics.warn(path, 0, "unknown frontmatter key '" + key + "'");
            }
        }

        Document parsed = MarkdownParser.parse(body, path, fm.bodyStartLine(), diagnostics);
        List<Block> blocks = new ArrayList<>(parsed.blocks());

        // A leading '# Title' is the page title, so the renderer does not draw it twice.
        String fmTitle = fm.string("title");
        if (!blocks.isEmpty() && blocks.get(0) instanceof Block.Heading h && h.level() == 1) {
            String text = Inline.plainText(h.content()).strip();
            if (fmTitle == null || fmTitle.strip().equals(text)) {
                blocks.remove(0);
                if (fmTitle == null) {
                    fmTitle = text;
                }
            }
        }

        if (fmTitle != null && !fmTitle.isBlank()) {
            node.setTitle(fmTitle.strip());
        }

        String summary = fm.string("summary") != null ? fm.string("summary") : fm.string("description");
        if (summary != null) {
            node.setSummary(summary.strip());
        }
        if (fm.string("icon") != null) {
            node.setIcon(IconRef.parse(fm.string("icon")));
        }
        if (fm.number("order") != null) {
            node.setOrder(fm.number("order"));
        }

        node.setTags(fm.stringList("tags").stream().map(t -> t.toLowerCase(Locale.ROOT)).distinct().toList());
        node.setHidden(fm.bool("hidden", false));
        node.setRequires(fm.stringList("requires"));
        node.setAliases(fm.stringList("aliases"));
        node.setSince(fm.string("since"));
        node.setSourcePath(path);
        node.setDocument(new Document(blocks));
    }

    static String humanize(String name) {
        StringBuilder sb = new StringBuilder();
        for (String word : name.split("[-_\\s]+")) {
            if (word.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }

        return sb.length() == 0 ? name : sb.toString();
    }
}
