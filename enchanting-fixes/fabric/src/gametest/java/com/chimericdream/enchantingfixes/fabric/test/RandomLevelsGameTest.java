package com.chimericdream.enchantingfixes.fabric.test;

import com.chimericdream.enchantingfixes.config.EnchantingFixesConfig;
import com.chimericdream.enchantingfixes.enchantment.MaxLevels;
import com.chimericdream.enchantingfixes.enchantment.RandomLevels.Mode;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantable;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.chimericdream.enchantingfixes.fabric.test.TestStacks.enchantment;

/**
 * The Random Enchantment Levels setting, with Sharpness at a configured maximum of 50. Vanilla Sharpness has a
 * maximum of V.
 */
@SuppressWarnings("unused")
public class RandomLevelsGameTest {
    private static final int ROLLS = 500;

    private static void withMode(Mode mode, Runnable test) {
        withConfig(mode, Map.of("minecraft:sharpness", 50), test);
    }

    private static void withConfig(Mode mode, Map<String, Integer> levels, Runnable test) {
        EnchantingFixesConfig config = EnchantingFixesConfig.CONFIG.instance();
        Map<String, Integer> maxLevels = config.maxLevels;
        Mode previous = config.randomLevels;
        config.maxLevels = levels;
        config.randomLevels = mode;
        try {
            test.run();
        } finally {
            config.maxLevels = maxLevels;
            config.randomLevels = previous;
        }
    }

    /** The highest Sharpness level from {@value #ROLLS} rolls of {@code enchant_randomly}. */
    private static int highestLootLevel(GameTestHelper context) {
        Holder<Enchantment> sharpness = enchantment(context, Enchantments.SHARPNESS);
        LootItemFunction function = EnchantRandomlyFunction.randomEnchantment().withEnchantment(sharpness).build();
        LootContext lootContext = new LootContext.Builder(new LootParams.Builder(context.getLevel()).create(LootContextParamSets.EMPTY))
            .create(Optional.empty());

        int highest = 0;
        for (int i = 0; i < ROLLS; i++) {
            ItemStack stack = function.apply(new ItemStack(Items.DIAMOND_SWORD), lootContext);
            highest = Math.max(highest, stack.getEnchantments().getLevel(sharpness));
        }

        return highest;
    }

    /**
     * The Sharpness level that the enchanting table and {@code enchant_with_levels} pick at an enchanting power.
     * Each Sharpness level has a cost range from 1 + 11 * (level - 1) to 21 + 11 * (level - 1). The game picks the
     * highest level up to the cap whose range contains the power.
     */
    private static int costBasedLevel(GameTestHelper context, int power) {
        Holder<Enchantment> sharpness = enchantment(context, Enchantments.SHARPNESS);
        List<EnchantmentInstance> results = EnchantmentHelper.getAvailableEnchantmentResults(power, new ItemStack(Items.DIAMOND_SWORD), Stream.of(sharpness));
        return results.isEmpty() ? 0 : results.getFirst().level();
    }

    /**
     * The highest enchanting power of the table for an item. {@code getEnchantmentCost} gives at most 30, with 15
     * bookshelves. {@code selectEnchantment} then adds 1, two rolls of up to a quarter of the enchantability, and a
     * bonus of just under 15%.
     */
    private static int highestTablePower(Enchantable enchantable) {
        int power = 30 + 1 + 2 * (enchantable.value() / 4);
        return Math.round(power + power * 0.15F);
    }

    /** The enchanting table's enchantments that have one level in vanilla, or the ones that have more. */
    private static List<Holder<Enchantment>> tableEnchantments(GameTestHelper context, boolean singleLevel) {
        return context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
            .getOrThrow(EnchantmentTags.IN_ENCHANTING_TABLE)
            .stream()
            .filter(enchantment -> (enchantment.value().definition().maxLevel() == 1) == singleLevel)
            .toList();
    }

    /** Every level that the table can offer for these enchantments, on every item and at every enchanting power. */
    private static List<EnchantmentInstance> tableResults(List<Holder<Enchantment>> enchantments) {
        return BuiltInRegistries.ITEM.stream()
            .map(ItemStack::new)
            .filter(stack -> stack.has(DataComponents.ENCHANTABLE))
            .flatMap(stack -> IntStream.rangeClosed(1, highestTablePower(stack.get(DataComponents.ENCHANTABLE)))
                .boxed()
                .flatMap(power -> EnchantmentHelper.getAvailableEnchantmentResults(power, stack, enchantments.stream()).stream()))
            .toList();
    }

    private static Map<String, Integer> maxLevels(List<Holder<Enchantment>> enchantments, int level) {
        return enchantments.stream().collect(Collectors.toMap(Holder::getRegisteredName, enchantment -> level));
    }

    @GameTest
    public void theTableGoesAtMostFourLevelsAboveVanilla(GameTestHelper context) {
        List<Holder<Enchantment>> enchantments = tableEnchantments(context, false);
        withConfig(Mode.INSANE, maxLevels(enchantments, MaxLevels.MAX_LEVEL), () -> {
            List<EnchantmentInstance> results = tableResults(enchantments);
            int most = results.stream()
                .mapToInt(result -> result.level() - result.enchantment().value().definition().maxLevel())
                .max()
                .orElse(0);
            context.assertValueEqual(most, 4, Component.literal("levels above the vanilla maximum"));

            int projectileProtection = results.stream()
                .filter(result -> result.enchantment().is(Enchantments.PROJECTILE_PROTECTION))
                .mapToInt(EnchantmentInstance::level)
                .max()
                .orElse(0);
            context.assertValueEqual(projectileProtection, 8, Component.literal("highest Projectile Protection"));
        });
        context.succeed();
    }

    /** Single-level enchantments have the same cost at every level, so the table starts at the maximum. */
    @GameTest
    public void theTableOffersTheFullMaximumOfSingleLevelEnchantments(GameTestHelper context) {
        List<Holder<Enchantment>> enchantments = tableEnchantments(context, true);
        context.assertFalse(enchantments.isEmpty(), Component.literal("the table has single-level enchantments"));
        withConfig(Mode.INSANE, maxLevels(enchantments, 10), () -> {
            List<EnchantmentInstance> results = tableResults(enchantments);
            for (Holder<Enchantment> enchantment : enchantments) {
                int highest = results.stream()
                    .filter(result -> result.enchantment().equals(enchantment))
                    .mapToInt(EnchantmentInstance::level)
                    .max()
                    .orElse(0);
                context.assertValueEqual(highest, 10, Component.literal(enchantment.getRegisteredName()));
            }
        });
        context.succeed();
    }

    @GameTest
    public void offUsesTheVanillaMaximum(GameTestHelper context) {
        withMode(Mode.OFF, () -> {
            context.assertValueEqual(highestLootLevel(context), 5, Component.literal("highest loot level"));
            // Without the cap, a power of 60 gives level VI (56 to 76).
            context.assertValueEqual(costBasedLevel(context, 60), 5, Component.literal("cost-based level"));
        });
        context.succeed();
    }

    @GameTest
    public void balancedAllowsTwoLevelsAboveVanilla(GameTestHelper context) {
        withMode(Mode.BALANCED, () -> {
            context.assertValueEqual(highestLootLevel(context), 7, Component.literal("highest loot level"));
            // Without the cap, a power of 80 gives level VIII (78 to 98).
            context.assertValueEqual(costBasedLevel(context, 80), 7, Component.literal("cost-based level"));
        });
        context.succeed();
    }

    @GameTest
    public void insaneUsesTheConfiguredMaximum(GameTestHelper context) {
        withMode(Mode.INSANE, () -> {
            int highest = highestLootLevel(context);
            context.assertTrue(highest > 7 && highest <= 50, Component.literal("highest loot level " + highest + " should be from VIII to L"));
            // Level XIX costs from 199 to 219.
            context.assertValueEqual(costBasedLevel(context, 200), 19, Component.literal("cost-based level"));
        });
        context.succeed();
    }
}
