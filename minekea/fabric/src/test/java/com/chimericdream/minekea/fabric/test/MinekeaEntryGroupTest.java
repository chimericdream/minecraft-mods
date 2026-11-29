package com.chimericdream.minekea.fabric.test;

import com.chimericdream.minekea.compat.rei.MinekeaEntryGroup;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Pure string logic, so it needs no Minecraft bootstrap and no REI.
public class MinekeaEntryGroupTest {
    private static final Path GENERATED_ITEMS = Path.of("..", "common", "src", "main", "generated", "assets", "minekea", "items");

    private static Optional<MinekeaEntryGroup> groupOf(String namespace, String path) {
        return MinekeaEntryGroup.of(Identifier.fromNamespaceAndPath(namespace, path));
    }

    @Test
    void stairsHaveFourGroups() {
        assertEquals(Optional.of(MinekeaEntryGroup.STAIRS), groupOf("minekea", "building/stairs/oak_log"));
        assertEquals(Optional.of(MinekeaEntryGroup.VERTICAL_STAIRS), groupOf("minekea", "building/stairs/vertical/oak_log"));
        assertEquals(Optional.of(MinekeaEntryGroup.BOOKSHELF_STAIRS), groupOf("minekea", "building/stairs/bookshelves/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.VERTICAL_BOOKSHELF_STAIRS), groupOf("minekea", "building/stairs/bookshelves/vertical/oak"));
    }

    @Test
    void slabsHaveFourGroups() {
        assertEquals(Optional.of(MinekeaEntryGroup.SLABS), groupOf("minekea", "building/slabs/oak_log"));
        assertEquals(Optional.of(MinekeaEntryGroup.VERTICAL_SLABS), groupOf("minekea", "building/slabs/vertical/oak_log"));
        assertEquals(Optional.of(MinekeaEntryGroup.BOOKSHELF_SLABS), groupOf("minekea", "building/slabs/bookshelves/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.VERTICAL_BOOKSHELF_SLABS), groupOf("minekea", "building/slabs/bookshelves/vertical/oak"));
    }

    @Test
    void everyCompressionLevelIsInTheCompressedGroup() {
        for (int level = 1; level <= 9; level++) {
            assertEquals(
                Optional.of(MinekeaEntryGroup.COMPRESSED_BLOCKS),
                groupOf("minekea", "building/compressed/oak_planks/" + level + "x")
            );
        }
    }

    @Test
    void coversAndBeamsHaveTheirOwnGroups() {
        assertEquals(Optional.of(MinekeaEntryGroup.COVERS), groupOf("minekea", "building/covers/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.BEAMS), groupOf("minekea", "building/beams/oak_log"));
    }

    @Test
    void itemsOutsideTheGroupFoldersAreNotGrouped() {
        assertEquals(Optional.empty(), groupOf("minekea", "furniture/shutters/oak"));
        assertEquals(Optional.empty(), groupOf("minekea", "building/walls/stone_bricks"));
        assertEquals(Optional.empty(), groupOf("minekea", "building/stairs"));
    }

    @Test
    void itemsFromOtherModsAreNotGrouped() {
        assertEquals(Optional.empty(), groupOf("minecraft", "building/stairs/oak_log"));
        assertEquals(Optional.empty(), groupOf("cobblicious", "building/beams/basalt_bricks"));
    }

    /**
     * A folder rename would leave a group empty with no error. This test reads the generated item
     * models, so it fails when a group no longer matches any item.
     */
    @Test
    void everyGroupMatchesAtLeastOneGeneratedItem() throws IOException {
        Set<MinekeaEntryGroup> found = EnumSet.noneOf(MinekeaEntryGroup.class);

        try (Stream<Path> files = Files.walk(GENERATED_ITEMS)) {
            files
                .filter(path -> path.toString().endsWith(".json"))
                .map(path -> GENERATED_ITEMS.relativize(path).toString().replace('\\', '/'))
                .map(relative -> relative.substring(0, relative.length() - ".json".length()))
                .forEach(itemPath -> groupOf("minekea", itemPath).ifPresent(found::add));
        }

        assertEquals(EnumSet.allOf(MinekeaEntryGroup.class), found);
    }

    @Test
    void groupIdsAndTranslationKeysAreUnique() {
        long ids = Stream.of(MinekeaEntryGroup.values()).map(MinekeaEntryGroup::groupId).distinct().count();
        long keys = Stream.of(MinekeaEntryGroup.values()).map(MinekeaEntryGroup::translationKey).distinct().count();

        assertEquals(MinekeaEntryGroup.values().length, ids);
        assertEquals(MinekeaEntryGroup.values().length, keys);
        assertTrue(MinekeaEntryGroup.COVERS.translationKey().startsWith("rei.minekea.group."));
    }
}
