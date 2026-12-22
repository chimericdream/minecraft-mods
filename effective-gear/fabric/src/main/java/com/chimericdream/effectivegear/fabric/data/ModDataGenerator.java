package com.chimericdream.effectivegear.fabric.data;

import com.chimericdream.effectivegear.item.armor.Trims;
import com.chimericdream.effectivegear.fabric.villager.EffectiveGearVillagerTradeProvider;
import com.chimericdream.effectivegear.fabric.worldgen.EffectiveGearTrimProvider;
import com.chimericdream.effectivegear.villager.ModTradeSets;
import com.chimericdream.effectivegear.villager.ModVillagerTrades;
import com.chimericdream.lib.trims.ArmorTrimAtlasProvider;
import com.chimericdream.lib.trims.TrimMaterialConfig;
import com.chimericdream.lib.trims.TrimMaterialRegistryHelper;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class ModDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();

        pack.addProvider(EffectiveGearTrimProvider::new);
        pack.addProvider((FabricDataGenerator.Pack.Factory<ArmorTrimAtlasProvider>) output -> new ArmorTrimAtlasProvider(output, Trims.MATERIALS));
        pack.addProvider(EffectiveGearVillagerTradeProvider::new);
        pack.addProvider(EffectiveGearLangProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder) {
        registryBuilder.add(Registries.TRIM_MATERIAL, context -> TrimMaterialRegistryHelper.bootstrap(context, Trims.MATERIALS));
        registryBuilder.add(Registries.VILLAGER_TRADE, ModVillagerTrades::bootstrap);
        registryBuilder.add(Registries.TRADE_SET, ModTradeSets::bootstrap);
    }

    private static class EffectiveGearLangProvider extends FabricLanguageProvider {
        protected EffectiveGearLangProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
            super(dataOutput, registryLookup);
        }

        @Override
        public void generateTranslations(HolderLookup.@NonNull Provider registryLookup, @NonNull TranslationBuilder translationBuilder) {
            for (TrimMaterialConfig material : Trims.MATERIALS) {
                translationBuilder.add(material.translationKey(), material.displayName());
            }

            translationBuilder.add("key.category.effectivegear.keybinds", "Effective Gear");
            translationBuilder.add("key.effectivegear.abilities.use", "Use Trim Ability");

            translationBuilder.add("enchantment.effectivegear.preserving", "Preserving");
            translationBuilder.add("enchantment.effectivegear.preserving.desc", "Leaf blocks broken with these shears keep their color when dropped.");
            translationBuilder.add("item.effectivegear.preserving.tooltip", "Color Preserved");

            translationBuilder.add("advancements.effectivegear.root.title", "Effective Gear");
            translationBuilder.add("advancements.effectivegear.root.desc", "Small quality-of-life tweaks and bonuses for your armor, weapons, and tools");
            translationBuilder.add("advancements.effectivegear.colors_that_pop.title", "Colors that Pop");
            translationBuilder.add("advancements.effectivegear.colors_that_pop.desc", "Break a leaf block with shears enchanted with Preserving");

            translationBuilder.add("advancements.effectivegear.guide_book.title", "Read the Trim");
            translationBuilder.add("advancements.effectivegear.guide_book.desc", "Craft a book and an iron helmet to get the Effective Gear Guide");
        }
    }
}
