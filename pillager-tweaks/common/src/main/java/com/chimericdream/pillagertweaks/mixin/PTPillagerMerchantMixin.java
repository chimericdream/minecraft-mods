package com.chimericdream.pillagertweaks.mixin;

import com.chimericdream.pillagertweaks.merchant.PillagerMerchantAccess;
import com.chimericdream.pillagertweaks.merchant.PillagerMerchants;
import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import com.chimericdream.pillagertweaks.merchant.PillagerTradeGoal;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.monster.illager.Pillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Makes a pillager able to be a merchant.
 *
 * <p>The pillager gets a profession (synced to the client for the skin and saved), a list of offers, and the vanilla
 * {@link Merchant} interface. With {@code Merchant}, the vanilla trade screen works as it is. The merchant methods are
 * a small copy of what {@code AbstractVillager} does, without the villager parts (xp levels, a progress bar, and
 * restock at a workstation).
 *
 * <p>The profession is an empty string for a plain pillager, so the entity data of other pillagers does not change.
 */
@Mixin(Pillager.class)
public abstract class PTPillagerMerchantMixin extends AbstractIllager implements Merchant, PillagerMerchantAccess {
    @Unique
    private static final EntityDataAccessor<String> PILLAGERTWEAKS$PROFESSION = SynchedEntityData.defineId(Pillager.class, EntityDataSerializers.STRING);

    @Unique
    private @Nullable Player pillagertweaks$tradingPlayer;
    @Unique
    private @Nullable MerchantOffers pillagertweaks$offers;
    @Unique
    private long pillagertweaks$lastRestockDay = Long.MIN_VALUE;

    protected PTPillagerMerchantMixin(EntityType<? extends AbstractIllager> type, Level level) {
        super(type, level);
    }

    @Inject(method = "defineSynchedData", at = @At("TAIL"))
    private void pillagertweaks$defineProfession(SynchedEntityData.Builder entityData, CallbackInfo ci) {
        entityData.define(PILLAGERTWEAKS$PROFESSION, "");
    }

    /**
     * The goal is always added. It does nothing until a player trades with the pillager.
     */
    @Inject(method = "registerGoals", at = @At("TAIL"))
    private void pillagertweaks$addTradeGoal(CallbackInfo ci) {
        this.goalSelector.addGoal(1, new PillagerTradeGoal(this));
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void pillagertweaks$saveMerchant(ValueOutput output, CallbackInfo ci) {
        PillagerProfession profession = this.pillagertweaks$getProfession();
        if (profession == null) {
            return;
        }

        output.putString("pillagertweaks_profession", profession.id());
        output.putLong("pillagertweaks_last_restock_day", this.pillagertweaks$lastRestockDay);
        if (this.pillagertweaks$offers != null) {
            output.store("pillagertweaks_offers", MerchantOffers.CODEC, this.pillagertweaks$offers);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void pillagertweaks$loadMerchant(ValueInput input, CallbackInfo ci) {
        this.pillagertweaks$setProfession(PillagerProfession.byId(input.getStringOr("pillagertweaks_profession", "")));
        this.pillagertweaks$lastRestockDay = input.getLongOr("pillagertweaks_last_restock_day", Long.MIN_VALUE);
        this.pillagertweaks$offers = input.read("pillagertweaks_offers", MerchantOffers.CODEC).orElse(null);
    }

    // PillagerMerchantAccess

    @Override
    public @Nullable PillagerProfession pillagertweaks$getProfession() {
        return PillagerProfession.byId(this.entityData.get(PILLAGERTWEAKS$PROFESSION));
    }

    @Override
    public void pillagertweaks$setProfession(@Nullable PillagerProfession profession) {
        this.entityData.set(PILLAGERTWEAKS$PROFESSION, profession == null ? "" : profession.id());
    }

    @Override
    public long pillagertweaks$getLastRestockDay() {
        return this.pillagertweaks$lastRestockDay;
    }

    @Override
    public void pillagertweaks$setLastRestockDay(long day) {
        this.pillagertweaks$lastRestockDay = day;
    }

    // Merchant

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        this.pillagertweaks$tradingPlayer = player;
    }

    @Override
    public @Nullable Player getTradingPlayer() {
        return this.pillagertweaks$tradingPlayer;
    }

    /**
     * The offers are built when the pillager converts, or the first time that they are needed (for example after a
     * data pack reload added a trade set). The client never asks for them: the trade screen on the client gets its
     * offers in a packet.
     */
    @Override
    public MerchantOffers getOffers() {
        if (this.pillagertweaks$offers == null) {
            this.pillagertweaks$offers = new MerchantOffers();

            PillagerProfession profession = this.pillagertweaks$getProfession();
            if (profession != null && this.level() instanceof ServerLevel serverLevel) {
                this.pillagertweaks$offers = PillagerMerchants.buildOffers(serverLevel, (Pillager) (Object) this, profession);
            }
        }

        return this.pillagertweaks$offers;
    }

    @Override
    public void overrideOffers(@Nullable MerchantOffers offers) {
        this.pillagertweaks$offers = offers;
    }

    @Override
    public void notifyTrade(MerchantOffer offer) {
        offer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();

        if (offer.shouldRewardExp() && this.level() instanceof ServerLevel serverLevel) {
            int xp = 3 + this.random.nextInt(4);
            serverLevel.addFreshEntity(new ExperienceOrb(serverLevel, this.getX(), this.getY() + 0.5, this.getZ(), xp));
        }
    }

    @Override
    public void notifyTradeUpdated(ItemStack stack) {
        if (!this.level().isClientSide() && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundTime = -this.getAmbientSoundInterval();
            this.makeSound(stack.isEmpty() ? SoundEvents.PILLAGER_HURT : SoundEvents.PILLAGER_CELEBRATE);
        }
    }

    @Override
    public int getVillagerXp() {
        return 0;
    }

    @Override
    public void overrideXp(int xp) {
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.PILLAGER_CELEBRATE;
    }

    @Override
    public boolean isClientSide() {
        return this.level().isClientSide();
    }

    @Override
    public boolean stillValid(Player player) {
        return this.pillagertweaks$tradingPlayer == player && this.isAlive() && player.isWithinEntityInteractionRange(this, 4.0);
    }
}
