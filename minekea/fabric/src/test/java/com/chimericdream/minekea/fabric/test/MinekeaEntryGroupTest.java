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
    void buildingAndStorageFoldersHaveTheirOwnGroups() {
        assertEquals(Optional.of(MinekeaEntryGroup.DYED_BLOCKS), groupOf("minekea", "building/dyed/stone_bricks/red"));
        assertEquals(Optional.of(MinekeaEntryGroup.FRAMED_PLANKS), groupOf("minekea", "building/general/framed_planks/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.WAX_BLOCKS), groupOf("minekea", "building/general/wax/red"));
        assertEquals(Optional.of(MinekeaEntryGroup.WAX), groupOf("minekea", "ingredients/wax/red"));
        assertEquals(Optional.of(MinekeaEntryGroup.COMPRESSED_DYES), groupOf("minekea", "storage/dyes/red"));
        assertEquals(Optional.of(MinekeaEntryGroup.VOTIVE_CANDLES), groupOf("minekea", "decorations/candles/red_votive_candle"));
    }

    @Test
    void containerAndFurnitureFoldersHaveTheirOwnGroups() {
        assertEquals(Optional.of(MinekeaEntryGroup.BARRELS), groupOf("minekea", "containers/barrels/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.CRATES), groupOf("minekea", "containers/crates/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.CRATES), groupOf("minekea", "containers/crates/trapped/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.ARMOIRES), groupOf("minekea", "furniture/armoires/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.BOOKSHELVES), groupOf("minekea", "furniture/bookshelves/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.BOOKSHELF_DOORS), groupOf("minekea", "furniture/doors/bookshelves/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.BOOKSHELF_TRAPDOORS), groupOf("minekea", "furniture/trapdoors/bookshelves/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.DISPLAY_CASES), groupOf("minekea", "furniture/display_cases/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.DISPLAY_CASES), groupOf("minekea", "furniture/display_cases/stripped/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.CHAIRS), groupOf("minekea", "furniture/seating/chairs/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.STOOLS), groupOf("minekea", "furniture/seating/stools/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.PILLOWS), groupOf("minekea", "furniture/pillows/red"));
        assertEquals(Optional.of(MinekeaEntryGroup.SHELVES), groupOf("minekea", "furniture/shelves/floating/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.SHELVES), groupOf("minekea", "furniture/shelves/supported/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.SHUTTERS), groupOf("minekea", "furniture/shutters/oak"));
        assertEquals(Optional.of(MinekeaEntryGroup.TABLES), groupOf("minekea", "furniture/tables/oak"));
    }

    @Test
    void itemsOutsideTheGroupFoldersAreNotGrouped() {
        assertEquals(Optional.empty(), groupOf("minekea", "building/general/basalt_bricks"));
        assertEquals(Optional.empty(), groupOf("minekea", "storage/compressed/apple"));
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
