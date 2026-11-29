package com.chimericdream.minekea.compat.rei;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.entry.CollapsibleEntryRegistry;
import me.shedaniel.rei.api.common.entry.EntryStack;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Roughly Enough Items support. REI loads this class only when REI is installed, and only on the client.
 * <p>
 * Fabric names this class in the {@code rei_client} entrypoint of {@code fabric.mod.json}. NeoForge
 * finds the subclass that has the {@code @REIPluginClient} annotation.
 * <p>
 * Minekea hides the open shutter halves with the {@code c:hidden_from_recipe_viewers} item tag.
 * REI reads that tag by itself, so this class does not hide anything.
 */
public class MinekeaReiPlugin implements REIClientPlugin {
    @Override
    public void registerCollapsibleEntries(CollapsibleEntryRegistry registry) {
        Map<MinekeaEntryGroup, List<EntryStack<ItemStack>>> members = new EnumMap<>(MinekeaEntryGroup.class);

        for (Item item : BuiltInRegistries.ITEM) {
            MinekeaEntryGroup.of(BuiltInRegistries.ITEM.getKey(item))
                .ifPresent(group -> members.computeIfAbsent(group, key -> new ArrayList<>()).add(EntryStacks.of(item)));
        }

        members.forEach((group, stacks) ->
            registry.group(group.groupId(), Component.translatable(group.translationKey()), stacks)
        );
    }
}
