package com.chimericdream.pillagertweaks.merchant;

import com.chimericdream.pillagertweaks.ModInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.TradeSet;
import org.jspecify.annotations.Nullable;

/**
 * The professions that a pacified pillager can take.
 *
 * <p>Each profession has three parts of data, all keyed by its {@link #id()}:
 * <ul>
 *   <li>a trade set, {@code data/pillagertweaks/trade_set/<id>.json};</li>
 *   <li>an item tag with the conversion items, {@code data/pillagertweaks/tags/item/conversion_items/<id>.json};</li>
 *   <li>a skin, {@code assets/pillagertweaks/textures/entity/pillager/<id>.png};</li>
 *   <li>an outer layer for the skin, {@code assets/pillagertweaks/textures/entity/pillager/<id>_overlay.png}.</li>
 * </ul>
 */
public enum PillagerProfession {
    QUARRELWRIGHT("quarrelwright"),
    VENOMMONGER("venommonger"),
    FENCE("fence");

    private final String id;
    private final ResourceKey<TradeSet> tradeSet;
    private final TagKey<Item> conversionItems;
    private final Identifier texture;
    private final Identifier overlayTexture;
    private final Component title;

    PillagerProfession(String id) {
        this.id = id;
        this.tradeSet = ResourceKey.create(Registries.TRADE_SET, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, id));
        this.conversionItems = TagKey.create(
            BuiltInRegistries.ITEM.key(),
            Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "conversion_items/" + id)
        );
        this.texture = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "textures/entity/pillager/" + id + ".png");
        this.overlayTexture = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "textures/entity/pillager/" + id + "_overlay.png");
        this.title = Component.translatable("text.pillagertweaks.profession." + id);
    }

    /**
     * @return the name that is stored in the entity data and in the save file
     */
    public String id() {
        return this.id;
    }

    public ResourceKey<TradeSet> tradeSet() {
        return this.tradeSet;
    }

    /**
     * @return the skin that a pillager with this profession wears
     */
    public Identifier texture() {
        return this.texture;
    }

    /**
     * @return the texture of the outer layer (hat, sleeves, trousers, jacket, and extra parts) of this profession
     */
    public Identifier overlayTexture() {
        return this.overlayTexture;
    }

    /**
     * @return the name of the profession, which is also the title of the trade screen
     */
    public Component title() {
        return this.title;
    }

    public boolean isConversionItem(ItemStack stack) {
        return stack.is(this.conversionItems);
    }

    /**
     * @return the profession with this {@link #id()}, or {@code null} for an empty or unknown id
     */
    @Nullable
    public static PillagerProfession byId(@Nullable String id) {
        if (id == null || id.isEmpty()) {
            return null;
        }

        for (PillagerProfession profession : values()) {
            if (profession.id.equals(id)) {
                return profession;
            }
        }

        return null;
    }

    /**
     * @return the first profession that accepts this item as its conversion item, or {@code null} when there is none
     */
    @Nullable
    public static PillagerProfession fromConversionItem(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        for (PillagerProfession profession : values()) {
            if (profession.isConversionItem(stack)) {
                return profession;
            }
        }

        return null;
    }
}
