package com.chimericdream.opus.test.core;

import com.chimericdream.opus.core.Diagnostic;
import com.chimericdream.opus.core.Diagnostics;
import com.chimericdream.opus.core.book.Book;
import com.chimericdream.opus.core.book.BookLoader;
import com.chimericdream.opus.core.book.BookMeta;
import com.chimericdream.opus.core.book.BookNode;
import com.chimericdream.opus.core.book.BookSource;
import com.chimericdream.opus.core.book.LinkTarget;
import com.chimericdream.opus.core.model.Block;
import com.chimericdream.opus.core.model.Inline;
import com.chimericdream.opus.core.tools.ValidateBook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModConditionTest {
    private final Diagnostics diag = new Diagnostics();

    private Book load(BookSource.MapSource src, String... mods) {
        Set<String> loaded = Set.of(mods);
        return BookLoader.load("opus:test", src, BookMeta.empty("Test Book"), diag, loaded::contains);
    }

    private static List<String> ids(BookNode node) {
        return node.children().stream().map(BookNode::id).toList();
    }

    private static String text(BookNode node) {
        return node.document().plainText();
    }

    private static BookSource.MapSource guide() {
        return new BookSource.MapSource()
            .with("index.md", """
                * [Blocks](01-blocks/index.md)
                * [Crops](02-crops/index.md): wart and more
                * [Moved](03-moved.md)

                Read about [wart](02-crops/wart.md) first.
                """)
            .with("01-blocks/index.md", "---\ntitle: Blocks\n---\n* [Bricks](01-bricks.md)\n* [Beams](02-beams.md)\n")
            .with("01-blocks/01-bricks.md", "---\nunless_mod: cobblicious\ntags: [stone]\n---\n# Bricks\n\nSmooth basalt.\n")
            .with("01-blocks/02-beams.md", "# Beams\n\nWood.\n")
            .with("02-crops/index.md", "---\ntitle: Crops\nunless_mod: cobblicious\n---\nFarming.\n")
            .with("02-crops/wart.md", "# Wart\n")
            .with("02-crops/deep/more.md", "# More\n")
            .with("03-moved.md", "---\nif_mod: cobblicious\n---\n# Moved\n\n[Bricks](01-blocks/01-bricks.md)\n");
    }

    @Test
    void conditionsAreAnsweredByWhichModsAreLoaded() {
        Book without = load(guide());
        assertEquals(List.of("blocks", "crops"), ids(without.root()));
        assertEquals(List.of("blocks/bricks", "blocks/beams"), ids(without.find("blocks")));

        Book with = load(guide(), "cobblicious");
        assertEquals(List.of("blocks", "moved"), ids(with.root()));
        assertEquals(List.of("blocks/beams"), ids(with.find("blocks")));
        assertNull(with.find("crops/wart"));
        assertNull(with.find("crops/deep"), "a removed chapter takes its sub-folders with it");
        assertEquals(List.of(), diag.all());
    }

    @Test
    void listsNeedEveryIfModAndNoUnlessMod() {
        BookSource.MapSource src = new BookSource.MapSource()
            .with("both.md", "---\nif_mod: [aa, bb]\n---\nx\n")
            .with("neither.md", "---\nunless_mod: [aa, bb]\n---\nx\n");

        assertEquals(List.of("neither"), ids(load(src).root()));
        assertEquals(List.of(), ids(load(src, "aa").root()));
        assertEquals(List.of("both"), ids(load(src, "aa", "bb").root()));
    }

    @Test
    void linksToRemovedPagesAreTidiedAndNotBroken() {
        Book book = load(guide(), "cobblicious");

        Block.ListBlock home = assertInstanceOf(Block.ListBlock.class, book.root().document().blocks().get(0));
        assertEquals(2, home.items().size(), "the crops line is dropped");
        assertTrue(text(book.root()).contains("Read about wart first."));
        assertFalse(links(book.root()).contains("02-crops/wart.md"));

        Block.ListBlock blocks = assertInstanceOf(Block.ListBlock.class, book.find("blocks").document().blocks().get(0));
        assertEquals(1, blocks.items().size());

        assertInstanceOf(LinkTarget.Excluded.class, book.resolve(book.root(), "02-crops/wart.md"));
        assertInstanceOf(LinkTarget.Excluded.class, book.resolve(book.root(), "02-crops/"));
        assertInstanceOf(LinkTarget.Excluded.class, book.resolve(book.root(), "/blocks/bricks"));
        assertInstanceOf(LinkTarget.Broken.class, book.resolve(book.root(), "/blocks/nothing"));
        assertFalse(diag.hasErrors(), diag.all().toString());
    }

    private static List<String> links(BookNode node) {
        java.util.List<String> out = new java.util.ArrayList<>();
        node.document().forEachInline(i -> {
            if (i instanceof Inline.Link link) {
                out.add(link.destination());
            }
        });
        return out;
    }

    @Test
    void removedPagesAreNotSearchableOrTagged() {
        assertFalse(load(guide()).search("smooth").isEmpty());

        Book book = load(guide(), "cobblicious");
        assertTrue(book.search("smooth").isEmpty());
        assertFalse(book.tags().containsKey("stone"));
    }

    @Test
    void aReplacementPageCanReuseTheAlias() {
        BookSource.MapSource src = new BookSource.MapSource()
            .with("index.md", "[Bricks](/bricks)\n")
            .with("old.md", "---\nunless_mod: cobblicious\naliases: [bricks]\n---\nOld.\n")
            .with("new.md", "---\nif_mod: cobblicious\naliases: [bricks]\n---\nNew.\n");

        for (Book book : List.of(load(src), load(src, "cobblicious"))) {
            LinkTarget.Page page = assertInstanceOf(LinkTarget.Page.class, book.resolve(book.root(), "/bricks"));
            assertNotNull(page.node());
        }
        assertEquals(List.of(), diag.all());
    }

    @Test
    void aFolderWithoutAnIndexGoesWhenAllItsPagesDo() {
        BookSource.MapSource src = new BookSource.MapSource()
            .with("extras/one.md", "---\nif_mod: cobblicious\n---\nx\n");

        assertEquals(List.of(), ids(load(src).root()));
        assertEquals(List.of("extras"), ids(load(src, "cobblicious").root()));
    }

    @Test
    void theHomePageIgnoresConditions() {
        Book book = load(new BookSource.MapSource().with("index.md", "---\nif_mod: cobblicious\n---\nHello.\n"));

        assertTrue(text(book.root()).contains("Hello."));
        assertEquals(1, diag.warningCount());
    }

    @Test
    void fencesKeepOrDropPartOfAPage() {
        BookSource.MapSource src = new BookSource.MapSource().with("index.md", """
            Always.

            :::unless_mod cobblicious
            Before the move.

            :::if_mod forwardingaddress
            With forwarding.
            :::
            :::

            :::if_mod cobblicious
            After the move.
            :::
            """);

        String without = text(load(src).root());
        assertTrue(without.contains("Always."));
        assertTrue(without.contains("Before the move."));
        assertFalse(without.contains("With forwarding."));
        assertFalse(without.contains("After the move."));
        assertFalse(without.contains(":::"));

        assertTrue(text(load(src, "forwardingaddress").root()).contains("With forwarding."));

        String with = text(load(src, "cobblicious", "forwardingaddress").root());
        assertTrue(with.contains("After the move."));
        assertFalse(with.contains("Before the move."));
        assertFalse(with.contains("With forwarding."), "a fence inside a dropped fence stays dropped");
        assertEquals(List.of(), diag.all());
    }

    @Test
    void aFenceCanRemoveOneItemFromAList() {
        Book book = load(new BookSource.MapSource().with("index.md", "* one\n:::if_mod cobblicious\n* two\n:::\n* three\n"));

        Block.ListBlock list = assertInstanceOf(Block.ListBlock.class, book.root().document().blocks().get(0));
        assertEquals(1, book.root().document().blocks().size());
        assertEquals(2, list.items().size());
    }

    @Test
    void fencesInCodeBlocksAreLeftAlone() {
        Book book = load(new BookSource.MapSource().with("index.md", """
            ````markdown
            :::if_mod cobblicious
            ```
            :::
            ````
            """));

        Block.Code code = assertInstanceOf(Block.Code.class, book.root().document().blocks().get(0));
        assertEquals(":::if_mod cobblicious\n```\n:::", code.text());
        assertEquals(List.of(), diag.all());
    }

    @Test
    void inlineCodeAtTheStartOfALineDoesNotOpenACodeBlock() {
        Book book = load(new BookSource.MapSource().with("index.md", "```x``` is code.\n\n:::if_mod cobblicious\nHidden.\n:::\n"));

        assertFalse(text(book.root()).contains("Hidden."));
    }

    @Test
    void fenceMistakesAreReportedWithTheirLine() {
        load(new BookSource.MapSource().with("index.md", "---\ntitle: T\n---\n:::tabs\n:::if_mod cobblicious\n[x](nope.md)\n"), "cobblicious");

        assertTrue(diag.all().stream().anyMatch(d -> d.severity() == Diagnostic.Severity.WARNING && d.line() == 4));
        assertTrue(diag.all().stream().anyMatch(d -> d.severity() == Diagnostic.Severity.ERROR && d.line() == 5));
        assertTrue(diag.all().stream().anyMatch(d -> d.message().contains("nope.md") && d.line() == 6), "line numbers survive the fence");
    }

    @Test
    void theValidatorChecksEveryCombination(@TempDir Path dir) throws IOException {
        Path book = dir.resolve("assets/mypack/opus-books/b");
        write(book, "book.yml", "title: B\n");
        write(book, "en_us/index.md", "Home.\n");
        write(book, "en_us/without.md", "---\nunless_mod: aa\n---\n[x](gone-one.md)\n");
        write(book, "en_us/with.md", "---\nif_mod: aa\n---\n[x](gone-two.md)\n\n:::if_mod bb\n[x](gone-three.md)\n:::\n");

        String all = validate(dir.toString());
        assertTrue(all.contains("gone-one.md") && all.contains("gone-two.md") && all.contains("gone-three.md"), all);
        assertTrue(all.contains("2 pages") && all.contains("3 errors"), all);

        String one = validate(dir.toString(), "--mods=aa");
        assertTrue(one.contains("gone-two.md"), one);
        assertFalse(one.contains("gone-one.md") || one.contains("gone-three.md"), one);
    }

    private static void write(Path root, String file, String text) throws IOException {
        Path p = root.resolve(file);
        Files.createDirectories(p.getParent());
        Files.writeString(p, text);
    }

    private static String validate(String... args) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ValidateBook.run(args, new PrintStream(out, true, StandardCharsets.UTF_8), System.err);
        return out.toString(StandardCharsets.UTF_8);
    }
}
