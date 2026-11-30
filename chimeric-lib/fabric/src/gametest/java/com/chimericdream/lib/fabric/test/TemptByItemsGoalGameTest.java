package com.chimericdream.lib.fabric.test;

import com.chimericdream.lib.ai.TemptByItemsGoal;
import com.chimericdream.lib.ai.TemptHelper;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

/**
 * Coverage for {@link TemptByItemsGoal} and {@link TemptHelper}.
 *
 * <p>The tests use a cow, because a cow is a plain goal-based mob. The cow loses all of its own goals first, so it
 * moves only when the goal under test moves it. Emeralds do not tempt cows in vanilla, so the test item is not an item
 * that vanilla goals react to.
 */
@SuppressWarnings("unused")
public class TemptByItemsGoalGameTest {
    private static final BlockPos COW_POS = new BlockPos(1, 2, 1);
    private static final BlockPos PLAYER_POS = new BlockPos(6, 2, 6);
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

    private static Cow spawnCow(GameTestHelper context, BooleanSupplier active) {
        Cow cow = context.spawn(EntityTypes.COW, COW_POS);
        cow.getGoalSelector().removeAllGoals(goal -> true);
        cow.getGoalSelector().addGoal(0, new TemptByItemsGoal(cow, 1.0, 16.0, 2.0, active, stack -> stack.is(Items.EMERALD)));

        return cow;
    }

    private static ServerPlayer spawnPlayer(GameTestHelper context, ItemStack held) {
        ServerPlayer player = context.makeMockServerPlayerInLevel();
        Vec3 pos = Vec3.atBottomCenterOf(context.absolutePos(PLAYER_POS));
        player.setPos(pos.x, pos.y, pos.z);
        player.setItemInHand(InteractionHand.MAIN_HAND, held);

        return player;
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void mobWalksTowardPlayerWhoHoldsTheItem(GameTestHelper context) {
        buildFloor(context);

        Cow cow = spawnCow(context, () -> true);
        Player player = spawnPlayer(context, new ItemStack(Items.EMERALD));
        double startDistance = cow.distanceTo(player);

        context.runAfterDelay(WAIT_TICKS, () -> {
            double distance = cow.distanceTo(player);

            if (distance > startDistance - 3.0) {
                context.fail("the cow should walk toward the player, but the distance went from " + startDistance + " to " + distance);
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void mobIgnoresPlayerWhoHoldsAnotherItem(GameTestHelper context) {
        buildFloor(context);

        Cow cow = spawnCow(context, () -> true);
        Player player = spawnPlayer(context, new ItemStack(Items.DIAMOND));
        Vec3 start = cow.position();

        context.runAfterDelay(WAIT_TICKS, () -> {
            if (cow.position().distanceTo(start) > 0.5) {
                context.fail("the cow should not move when the player holds another item");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void mobIgnoresPlayerWhileTheSwitchIsOff(GameTestHelper context) {
        buildFloor(context);

        Cow cow = spawnCow(context, () -> false);
        Player player = spawnPlayer(context, new ItemStack(Items.EMERALD));
        Vec3 start = cow.position();

        context.runAfterDelay(WAIT_TICKS, () -> {
            if (cow.position().distanceTo(start) > 0.5) {
                context.fail("the cow should not move while the switch is off");
            }

            context.succeed();
        });
    }

    @GameTest(maxTicks = 300, padding = LURE_TEST_PADDING)
    public void mobIgnoresPlayerOutsideTheRange(GameTestHelper context) {
        buildFloor(context);

        Cow cow = context.spawn(EntityTypes.COW, COW_POS);
        cow.getGoalSelector().removeAllGoals(goal -> true);
        cow.getGoalSelector().addGoal(0, new TemptByItemsGoal(cow, 1.0, 3.0, 2.0, () -> true, stack -> stack.is(Items.EMERALD)));
        Player player = spawnPlayer(context, new ItemStack(Items.EMERALD));
        Vec3 start = cow.position();

        context.runAfterDelay(WAIT_TICKS, () -> {
            if (cow.position().distanceTo(start) > 0.5) {
                context.fail("the cow should not move when the player is outside the range");
            }

            context.succeed();
        });
    }

    @GameTest
    public void isHoldingChecksBothHands(GameTestHelper context) {
        Player player = spawnPlayer(context, ItemStack.EMPTY);

        if (TemptHelper.isHolding(player, stack -> stack.is(Items.EMERALD))) {
            context.fail("an empty-handed player should not count as holding the item");
        }

        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.EMERALD));

        if (!TemptHelper.isHolding(player, stack -> stack.is(Items.EMERALD))) {
            context.fail("an item in the off hand should count as held");
        }

        context.succeed();
    }
}
