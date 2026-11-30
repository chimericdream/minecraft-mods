package com.chimericdream.minekea.compat.rei;

import java.util.Optional;
import net.minecraft.resources.Identifier;

import static com.chimericdream.minekea.ModInfo.MOD_ID;

/**
 * The groups of Minekea items that REI can collapse into one entry in its item list.
 * <p>
 * Each group owns one folder of item ids. A new block in that folder joins the group with no code
 * change. A folder can be inside the folder of another group. The block then belongs to the inner
 * group.
 * <p>
 * This class does not use REI, so it is safe to load when REI is not installed.
 * <p>
 * The order of the constants does not change the order of the groups in REI. REI puts each group
 * where its first item is in the item list. That order comes from the item registry, or from the
 * names when the player sorts by name.
 */
public enum MinekeaEntryGroup {
    // Building blocks
    COMPRESSED_BLOCKS("compressed_blocks", "building/compressed/", "Minekea Compressed Blocks"),
    STAIRS("stairs", "building/stairs/", "Minekea Stairs"),
    VERTICAL_STAIRS("vertical_stairs", "building/stairs/vertical/", "Minekea Vertical Stairs"),
    BOOKSHELF_STAIRS("bookshelf_stairs", "building/stairs/bookshelves/", "Minekea Bookshelf Stairs"),
    VERTICAL_BOOKSHELF_STAIRS("vertical_bookshelf_stairs", "building/stairs/bookshelves/vertical/", "Minekea Vertical Bookshelf Stairs"),
    SLABS("slabs", "building/slabs/", "Minekea Slabs"),
    VERTICAL_SLABS("vertical_slabs", "building/slabs/vertical/", "Minekea Vertical Slabs"),
    BOOKSHELF_SLABS("bookshelf_slabs", "building/slabs/bookshelves/", "Minekea Bookshelf Slabs"),
    VERTICAL_BOOKSHELF_SLABS("vertical_bookshelf_slabs", "building/slabs/bookshelves/vertical/", "Minekea Vertical Bookshelf Slabs"),
    COVERS("covers", "building/covers/", "Minekea Covers"),
    BEAMS("beams", "building/beams/", "Minekea Beams"),
    FRAMED_PLANKS("framed_planks", "building/general/framed_planks/", "Minekea Framed Planks"),
    DYED_BLOCKS("dyed_blocks", "building/dyed/", "Minekea Dyed Blocks"),

    // Wax and dyes
    WAX("wax", "ingredients/wax/", "Minekea Wax"),
    WAX_BLOCKS("wax_blocks", "building/general/wax/", "Minekea Wax Blocks"),
    COMPRESSED_DYES("compressed_dyes", "storage/dyes/", "Minekea Compressed Dyes"),

    // Containers
    BARRELS("barrels", "containers/barrels/", "Minekea Barrels"),
    // The trapped crates are in a folder inside this one, so they are in this group too.
    CRATES("crates", "containers/crates/", "Minekea Crates"),

    // Bookshelf furniture
    BOOKSHELVES("bookshelves", "furniture/bookshelves/", "Minekea Bookshelves"),
    BOOKSHELF_DOORS("bookshelf_doors", "furniture/doors/bookshelves/", "Minekea Bookshelf Doors"),
    BOOKSHELF_TRAPDOORS("bookshelf_trapdoors", "furniture/trapdoors/bookshelves/", "Minekea Bookshelf Trapdoors"),

    // Storage and display furniture
    ARMOIRES("armoires", "furniture/armoires/", "Minekea Armoires"),
    // The plain and stripped display cases.
    DISPLAY_CASES("display_cases", "furniture/display_cases/", "Minekea Display Cases"),
    // The floating and supported shelves.
    SHELVES("shelves", "furniture/shelves/", "Minekea Shelves"),

    // Tables and seating
    TABLES("tables", "furniture/tables/", "Minekea Tables"),
    CHAIRS("chairs", "furniture/seating/chairs/", "Minekea Chairs"),
    STOOLS("stools", "furniture/seating/stools/", "Minekea Stools"),
    PILLOWS("pillows", "furniture/pillows/", "Minekea Pillows"),

    // Windows and decorations
    // The open shutter halves match too, but REI hides them (c:hidden_from_recipe_viewers).
    SHUTTERS("shutters", "furniture/shutters/", "Minekea Shutters"),
    VOTIVE_CANDLES("votive_candles", "decorations/candles/", "Minekea Votive Candles");

    private final String name;
    private final String pathPrefix;
    private final String englishName;

    MinekeaEntryGroup(String name, String pathPrefix, String englishName) {
        this.name = name;
        this.pathPrefix = pathPrefix;
        this.englishName = englishName;
    }

    /**
     * @return the group id that REI stores in the player's collapsed-state settings
     */
    public Identifier groupId() {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    public String translationKey() {
        return "rei." + MOD_ID + ".group." + name;
    }

    public String englishName() {
        return englishName;
    }

    /**
     * @param itemId the registry id of an item
     * @return the group that the item belongs to, if it belongs to one
     */
    public static Optional<MinekeaEntryGroup> of(Identifier itemId) {
        if (!MOD_ID.equals(itemId.getNamespace())) {
            return Optional.empty();
        }

        String path = itemId.getPath();
        MinekeaEntryGroup best = null;

        // Some folders are inside other folders, so the longest matching folder wins.
        for (MinekeaEntryGroup group : values()) {
            if (path.startsWith(group.pathPrefix) && (best == null || group.pathPrefix.length() > best.pathPrefix.length())) {
                best = group;
            }
        }

        if (best != null) {
            return Optional.of(best);
        }

        return Optional.empty();
    }
}
