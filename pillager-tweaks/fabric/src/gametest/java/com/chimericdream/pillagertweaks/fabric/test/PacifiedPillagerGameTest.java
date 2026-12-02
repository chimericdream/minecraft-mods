package com.chimericdream.pillagertweaks.fabric.test;

import com.chimericdream.lib.ai.TemptByItemsGoal;
import com.chimericdream.pillagertweaks.config.PillagerTweaksConfig;
import com.chimericdream.pillagertweaks.pillager.PacifiedPillagers;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.monster.illager.AbstractIllager.IllagerArmPose;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * Coverage for the Pacified pillagers setting.
 *
 * <p>Each behaviour has a control test with an armed pillager. A control test makes sure the mob under test really
 * reacts to a pillager in this setup. Without it, a pass could mean only that the mob never noticed the pillager.
 */
@SuppressWarnings("unused")
public class PacifiedPillagerGameTest {
    private static final BlockPos MOB_POS = new BlockPos(1, 2, 1);
    private static final BlockPos PILLAGER_POS = new BlockPos(5, 2, 5);
    private static final int WAIT_TICKS = 100;
    // Tests share one world. The padding keeps a player in one test from luring a mob in the next test.
    private static final int LURE_TEST_PADDING = 40;

    private static void buildFloor(GameTestHelper context) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                context.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
            }
        }
    }

    private static Pillager spawnPillager(GameTestHelper context, boolean armed) {
        Pillager pillager = context.spawnWithNoFreeWill(EntityTypes.PILLAGER, PILLAGER_POS);
        pillager.setItemSlot(EquipmentSlot.MAINHAND, armed ? new ItemStack(Items.CROSSBOW) : ItemStack.EMPTY);
        pillager.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

        return pillager;
    }

    /**
     * Runs {@code body} with the setting forced on or off. The setting is restored when the body ends, so one test
     * does not change another.
     */
    private static void withSetting(boolean enabled, Runnable body) {
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();
        boolean previous = config.enablePacifiedPillagers;

        config.enablePacifiedPillagers = enabled;

        try {
            body.run();
        } finally {
            config.enablePacifiedPillagers = previous;
        }
    }

    /**
     * Runs {@code check} after the wait, with Pacified pillagers on for the whole time. Tests that use this one always
     * turn the setting on, so tests that run side by side do not undo each other.
     */
    private static void checkAfterWait(GameTestHelper context, Runnable check) {
        checkAfterWait(context, false, check);
    }

    /**
     * Same as {@link #checkAfterWait(GameTestHelper, Runnable)}, and it can also turn Lure pacified pillagers on. Tests
     * run side by side, so no test that uses this method may need the lure to be off. Tests of the "off" case call
     * {@link PacifiedPillagers#canBeTempted} in one step instead.
     */
    private static void checkAfterWait(GameTestHelper context, boolean lure, Runnable check) {
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();
        boolean previousPacified = config.enablePacifiedPillagers;
        boolean previousLure = config.enablePillagerTemptation;

        config.enablePacifiedPillagers = true;
        config.enablePillagerTemptation = lure || previousLure;

        context.runAfterDelay(WAIT_TICKS, () -> {
            try {
                check.run();
            } finally {
                config.enablePacifiedPillagers = previousPacified;
                config.enablePillagerTemptation = previousLure;
            }
        });
    }

    /**
     * Spawns a pillager with its normal goals, then removes every goal except the lure goal. The pillager then moves
     * only when the lure moves it.
     */
    private static Pillager spawnLureOnlyPillager(GameTestHelper context, boolean armed) {
        Pillager pillager = context.spawn(EntityTypes.PILLAGER, MOB_POS);
        pillager.setItemSlot(EquipmentSlot.MAINHAND, armed ? new ItemStack(Items.CROSSBOW) : ItemStack.EMPTY);
        pillager.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
        pillager.getGoalSelector().removeAllGoals(goal -> !(goal instanceof TemptByItemsGoal));

        return pillager;
    }

    private static ServerPlayer spawnPlayerHolding(GameTestHelper context, ItemStack held) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        Vec3 pos = Vec3.atBottomCenterOf(context.absolutePos(PILLAGER_POS));
        player.setPos(pos.x, pos.y, pos.z);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);

        return player;
    }

    private static ItemStack ominousBanner(GameTestHelper context) {
        return Raid.getOminousBannerInstance(context.getLevel().registryAccess().lookupOrThrow(Registries.BANNER_PATTERN));
    }

    @GameTest
    public void unarmedPillagerIsNotSeenAsEnemy(GameTestHelper context) {
        Pillager unarmed = spawnPillager(context, false);

        withSetting(true, () -> {
            if (unarmed.canBeSeenAsEnemy()) {
                context.fail("a pillager without a crossbow should not count as an enemy when the setting is on");
            }

            if (unarmed.isPreventingPlayerRest(context.getLevel(), context.makeMockServerPlayerInLevel())) {
                context.fail("a pillager without a crossbow should not stop a player from sleeping when the setting is on");
            }
        });

        withSetting(false, () -> {
            if (!unarmed.canBeSeenAsEnemy()) {
                context.fail("with the setting off, an unarmed pillager should still count as an enemy");
            }

            if (!unarmed.isPreventingPlayerRest(context.getLevel(), context.makeMockServerPlayerInLevel())) {
                context.fail("with the setting off, an unarmed pillager should still stop a player from sleeping");
            }
        });

        context.succeed();
    }

    @GameTest
    public void pacifiedPillagerLowersItsArmsEvenWhenAggressive(GameTestHelper context) {
        Pillager unarmed = spawnPillager(context, false);
        unarmed.setAggressive(true);

        withSetting(true, () -> {
            if (unarmed.getArmPose() != IllagerArmPose.NEUTRAL) {
                context.fail("a pacified pillager should use the neutral arm pose, but it used " + unarmed.getArmPose());
            }
        });

        withSetting(false, () -> {
            if (unarmed.getArmPose() != IllagerArmPose.ATTACKING) {
                context.fail("with the setting off, an aggressive unarmed pillager should keep the vanilla pose, but it used " + unarmed.getArmPose());
            }
        });

        Pillager armed = spawnPillager(context, true);
        armed.setAggressive(true);

        withSetting(true, () -> {
            if (armed.getArmPose() != IllagerArmPose.CROSSBOW_HOLD) {
                context.fail("a pillager with a crossbow should keep the crossbow pose, but it used " + armed.getArmPose());
            }
        });

        context.succeed();
    }

    @GameTest
    public void armedPillagerIsStillAnEnemy(GameTestHelper context) {
        Pillager armed = spawnPillager(context, true);

        withSetting(true, () -> {
            if (!armed.canBeSeenAsEnemy()) {
                context.fail("a pillager with a crossbow should count as an enemy");
            }

            if (!armed.isPreventingPlayerRest(context.getLevel(), context.makeMockServerPlayerInLevel())) {
                context.fail("a pillager with a crossbow should stop a player from sleeping");
            }

            // The crossbow can be in either hand. Vanilla's attack goal accepts both.
            armed.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            armed.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.CROSSBOW));

            if (!armed.canBeSeenAsEnemy()) {
                context.fail("a pillager with a crossbow in its off hand should count as an enemy");
            }
        });

        context.succeed();
    }

    @GameTest
    public void pillagerIsArmedAgainWhenItPicksUpACrossbow(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);

        withSetting(true, () -> {
            if (pillager.canBeSeenAsEnemy()) {
                context.fail("the unarmed pillager should not count as an enemy");
            }

            pillager.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));

            if (!pillager.canBeSeenAsEnemy()) {
                context.fail("the pillager should count as an enemy again after it gets a crossbow");
            }
        });

        context.succeed();
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void ironGolemIgnoresUnarmedPillager(GameTestHelper context) {
        buildFloor(context);

        IronGolem golem = context.spawn(EntityTypes.IRON_GOLEM, MOB_POS);
        Pillager pillager = spawnPillager(context, false);

        checkAfterWait(context, () -> {
            if (golem.getTarget() != null) {
                context.fail("the iron golem should not target a pillager without a crossbow, but it targets " + golem.getTarget());
            }

            if (pillager.getHealth() < pillager.getMaxHealth()) {
                context.fail("the iron golem should not hurt a pillager without a crossbow");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void ironGolemStillAttacksArmedPillager(GameTestHelper context) {
        buildFloor(context);

        IronGolem golem = context.spawn(EntityTypes.IRON_GOLEM, MOB_POS);
        Pillager pillager = spawnPillager(context, true);

        checkAfterWait(context, () -> {
            // The golem can kill the pillager before the wait ends, so a hurt pillager counts too.
            boolean attacked = golem.getTarget() == pillager || pillager.getHealth() < pillager.getMaxHealth();

            if (!attacked) {
                context.fail("the iron golem should attack a pillager that has a crossbow");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void villagerIsNotScaredOfUnarmedPillager(GameTestHelper context) {
        buildFloor(context);

        Villager villager = context.spawn(EntityTypes.VILLAGER, MOB_POS);
        spawnPillager(context, false);

        checkAfterWait(context, () -> {
            if (villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)) {
                context.fail("the villager should not see a pillager without a crossbow as hostile");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void villagerIsStillScaredOfArmedPillager(GameTestHelper context) {
        buildFloor(context);

        Villager villager = context.spawn(EntityTypes.VILLAGER, MOB_POS);
        spawnPillager(context, true);

        checkAfterWait(context, () -> {
            if (!villager.getBrain().hasMemoryValue(MemoryModuleType.NEAREST_HOSTILE)) {
                context.fail("the villager should see a pillager that has a crossbow as hostile");
            }

            context.succeed();
        });
    }

    @GameTest
    public void lureItemsAreEmeraldsEmeraldBlocksAndOminousBanners(GameTestHelper context) {
        Pillager pillager = spawnPillager(context, false);

        if (!PacifiedPillagers.isTemptingItem(pillager, new ItemStack(Items.EMERALD))) {
            context.fail("an emerald should lure a pillager");
        }

        if (!PacifiedPillagers.isTemptingItem(pillager, new ItemStack(Items.EMERALD_BLOCK))) {
            context.fail("an emerald block should lure a pillager");
        }

        if (!PacifiedPillagers.isTemptingItem(pillager, ominousBanner(context))) {
            context.fail("an ominous banner should lure a pillager");
        }

        ItemStack stackOfBanners = ominousBanner(context);
        stackOfBanners.setCount(5);

        if (!PacifiedPillagers.isTemptingItem(pillager, stackOfBanners)) {
            context.fail("a stack of ominous banners should lure a pillager");
        }

        if (PacifiedPillagers.isTemptingItem(pillager, new ItemStack(Items.BANNER.white()))) {
            context.fail("a plain white banner should not lure a pillager");
        }

        if (PacifiedPillagers.isTemptingItem(pillager, new ItemStack(Items.DIAMOND))) {
            context.fail("a diamond should not lure a pillager");
        }

        context.succeed();
    }

    @GameTest
    public void pillagerCanBeLuredOnlyWhenPacifiedAndTheLureSettingIsOn(GameTestHelper context) {
        Pillager unarmed = spawnPillager(context, false);
        Pillager armed = spawnPillager(context, true);
        PillagerTweaksConfig config = PillagerTweaksConfig.CONFIG.instance();
        boolean previousPacified = config.enablePacifiedPillagers;
        boolean previousLure = config.enablePillagerTemptation;

        try {
            config.enablePacifiedPillagers = true;
            config.enablePillagerTemptation = true;

            if (!PacifiedPillagers.canBeTempted(unarmed)) {
                context.fail("an unarmed pillager should be lured when both settings are on");
            }

            if (PacifiedPillagers.canBeTempted(armed)) {
                context.fail("an armed pillager should not be lured");
            }

            config.enablePillagerTemptation = false;

            if (PacifiedPillagers.canBeTempted(unarmed)) {
                context.fail("an unarmed pillager should not be lured when the lure setting is off");
            }

            config.enablePillagerTemptation = true;
            config.enablePacifiedPillagers = false;

            if (PacifiedPillagers.canBeTempted(unarmed)) {
                context.fail("an unarmed pillager should not be lured when Pacified pillagers is off");
            }
        } finally {
            config.enablePacifiedPillagers = previousPacified;
            config.enablePillagerTemptation = previousLure;
        }

        context.succeed();
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void pacifiedPillagerFollowsPlayerWhoHoldsAnEmerald(GameTestHelper context) {
        buildFloor(context);

        Pillager pillager = spawnLureOnlyPillager(context, false);
        Player player = spawnPlayerHolding(context, new ItemStack(Items.EMERALD));
        double startDistance = pillager.distanceTo(player);

        checkAfterWait(context, true, () -> {
            double distance = pillager.distanceTo(player);

            if (distance > startDistance - 3.0) {
                context.fail("the pillager should walk toward the player, but the distance went from " + startDistance + " to " + distance);
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void pacifiedPillagerFollowsPlayerWhoHoldsAnOminousBanner(GameTestHelper context) {
        buildFloor(context);

        Pillager pillager = spawnLureOnlyPillager(context, false);
        Player player = spawnPlayerHolding(context, ominousBanner(context));
        double startDistance = pillager.distanceTo(player);

        checkAfterWait(context, true, () -> {
            double distance = pillager.distanceTo(player);

            if (distance > startDistance - 3.0) {
                context.fail("the pillager should walk toward the player, but the distance went from " + startDistance + " to " + distance);
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void pacifiedPillagerIgnoresPlayerWhoHoldsAnotherItem(GameTestHelper context) {
        buildFloor(context);

        Pillager pillager = spawnLureOnlyPillager(context, false);
        spawnPlayerHolding(context, new ItemStack(Items.DIAMOND));
        Vec3 start = pillager.position();

        checkAfterWait(context, true, () -> {
            if (pillager.position().distanceTo(start) > 0.5) {
                context.fail("the pillager should not follow a player who holds a diamond");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void armedPillagerIgnoresPlayerWhoHoldsAnEmerald(GameTestHelper context) {
        buildFloor(context);

        Pillager pillager = spawnLureOnlyPillager(context, true);
        spawnPlayerHolding(context, new ItemStack(Items.EMERALD));
        Vec3 start = pillager.position();

        checkAfterWait(context, true, () -> {
            if (pillager.position().distanceTo(start) > 0.5) {
                context.fail("an armed pillager should not follow a player who holds an emerald");
            }

            context.succeed();
        });
    }
}
