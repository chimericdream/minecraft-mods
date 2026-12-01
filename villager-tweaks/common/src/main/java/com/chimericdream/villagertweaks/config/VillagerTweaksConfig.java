package com.chimericdream.villagertweaks.config;

import com.chimericdream.lib.config.YaclConfig;
import com.chimericdream.villagertweaks.ModInfo;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.IntegerFieldControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;

public class VillagerTweaksConfig {
    @SerialEntry
    public boolean enableMaxTradeOverride = Defaults.ENABLE_MAX_TRADE_OVERRIDE;
    @SerialEntry
    public int maxTradesOverrideAmount = Defaults.MAX_TRADES_OVERRIDE_AMOUNT;
    @SerialEntry
    public boolean enableWanderingTraderMaxTradeOverride = Defaults.ENABLE_WANDERING_TRADER_MAX_TRADE_OVERRIDE;
    @SerialEntry
    public int wanderingTraderMaxTradesOverrideAmount = Defaults.WANDERING_TRADER_MAX_TRADES_OVERRIDE_AMOUNT;
    @SerialEntry
    public boolean enableDemandBonus = Defaults.ENABLE_DEMAND_BONUS;
    @SerialEntry
    public boolean enableGlobalReputation = Defaults.ENABLE_GLOBAL_REPUTATION;
    @SerialEntry
    public boolean enableBadReputation = Defaults.ENABLE_BAD_REPUTATION;
    @SerialEntry
    public boolean enableMaxDiscountCap = Defaults.ENABLE_MAX_DISCOUNT_CAP;
    @SerialEntry
    public int maxDiscountPercent = Defaults.MAX_DISCOUNT_PERCENT;
    @SerialEntry
    public boolean enableTradePreview = Defaults.ENABLE_TRADE_PREVIEW;

    @SerialEntry
    public boolean enableConversionTimeOverride = Defaults.ENABLE_CONVERSION_TIME_OVERRIDE;
    @SerialEntry
    public int conversionTime = Defaults.CONVERSION_TIME;
    @SerialEntry
    public boolean forceVillagerConversion = Defaults.FORCE_VILLAGER_CONVERSION;
    @SerialEntry
    public boolean displayConversionTime = Defaults.DISPLAY_CONVERSION_TIME;

    @SerialEntry
    public boolean enableGrowUpTimeOverride = Defaults.ENABLE_GROW_UP_TIME_OVERRIDE;
    @SerialEntry
    public int growUpTime = Defaults.GROW_UP_TIME;
    @SerialEntry
    public boolean displayGrowUpTime = Defaults.DISPLAY_GROW_UP_TIME;

    @SerialEntry
    public boolean enableEmeraldTemptation = Defaults.ENABLE_EMERALD_TEMPTATION;
    @SerialEntry
    public boolean enableNitwitLeashing = Defaults.ENABLE_NITWIT_LEASHING;
    @SerialEntry
    public int baggedTooltipMaxTrades = Defaults.BAGGED_TOOLTIP_MAX_TRADES;

    public static final YaclConfig<VillagerTweaksConfig> CONFIG = YaclConfig.builder(VillagerTweaksConfig.class, ModInfo.MOD_ID)
        .screen((defaults, config, builder) -> builder
            .title(Component.translatable("text.config.title"))
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("text.config.section.trading"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableMaxTradeOverride"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableMaxTradeOverride.desc")))
                    .binding(Defaults.ENABLE_MAX_TRADE_OVERRIDE, () -> config.enableMaxTradeOverride, newVal -> config.enableMaxTradeOverride = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.maxTradesOverrideAmount"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.maxTradesOverrideAmount.desc")))
                    .binding(Defaults.MAX_TRADES_OVERRIDE_AMOUNT, () -> config.maxTradesOverrideAmount, newVal -> config.maxTradesOverrideAmount = newVal)
                    .controller(IntegerFieldControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableWanderingTraderMaxTradeOverride"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableWanderingTraderMaxTradeOverride.desc")))
                    .binding(Defaults.ENABLE_WANDERING_TRADER_MAX_TRADE_OVERRIDE, () -> config.enableWanderingTraderMaxTradeOverride, newVal -> config.enableWanderingTraderMaxTradeOverride = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.wanderingTraderMaxTradesOverrideAmount"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.wanderingTraderMaxTradesOverrideAmount.desc")))
                    .binding(Defaults.WANDERING_TRADER_MAX_TRADES_OVERRIDE_AMOUNT, () -> config.wanderingTraderMaxTradesOverrideAmount, newVal -> config.wanderingTraderMaxTradesOverrideAmount = newVal)
                    .controller(IntegerFieldControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableDemandBonus"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableDemandBonus.desc")))
                    .binding(Defaults.ENABLE_DEMAND_BONUS, () -> config.enableDemandBonus, newVal -> config.enableDemandBonus = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableGlobalReputation"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableGlobalReputation.desc")))
                    .binding(Defaults.ENABLE_GLOBAL_REPUTATION, () -> config.enableGlobalReputation, newVal -> config.enableGlobalReputation = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableBadReputation"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableBadReputation.desc")))
                    .binding(Defaults.ENABLE_BAD_REPUTATION, () -> config.enableBadReputation, newVal -> config.enableBadReputation = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableMaxDiscountCap"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableMaxDiscountCap.desc")))
                    .binding(Defaults.ENABLE_MAX_DISCOUNT_CAP, () -> config.enableMaxDiscountCap, newVal -> config.enableMaxDiscountCap = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.maxDiscountPercent"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.maxDiscountPercent.desc")))
                    .binding(Defaults.MAX_DISCOUNT_PERCENT, () -> config.maxDiscountPercent, newVal -> config.maxDiscountPercent = newVal)
                    .controller(IntegerFieldControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableTradePreview"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableTradePreview.desc")))
                    .binding(Defaults.ENABLE_TRADE_PREVIEW, () -> config.enableTradePreview, newVal -> config.enableTradePreview = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .build())
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("text.config.section.conversion"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.forceVillagerConversion"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.forceVillagerConversion.desc")))
                    .binding(Defaults.FORCE_VILLAGER_CONVERSION, () -> config.forceVillagerConversion, newVal -> config.forceVillagerConversion = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableConversionTimeOverride"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableConversionTimeOverride.desc")))
                    .binding(Defaults.ENABLE_CONVERSION_TIME_OVERRIDE, () -> config.enableConversionTimeOverride, newVal -> config.enableConversionTimeOverride = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.conversionTime"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.conversionTime.desc")))
                    .binding(Defaults.CONVERSION_TIME, () -> config.conversionTime, newVal -> config.conversionTime = newVal)
                    .controller(IntegerFieldControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.displayConversionTime"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.displayConversionTime.desc")))
                    .binding(Defaults.DISPLAY_CONVERSION_TIME, () -> config.displayConversionTime, newVal -> config.displayConversionTime = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .build())
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("text.config.section.growth"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableGrowUpTimeOverride"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableGrowUpTimeOverride.desc")))
                    .binding(Defaults.ENABLE_GROW_UP_TIME_OVERRIDE, () -> config.enableGrowUpTimeOverride, newVal -> config.enableGrowUpTimeOverride = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.growUpTime"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.growUpTime.desc")))
                    .binding(Defaults.GROW_UP_TIME, () -> config.growUpTime, newVal -> config.growUpTime = newVal)
                    .controller(IntegerFieldControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.displayGrowUpTime"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.displayGrowUpTime.desc")))
                    .binding(Defaults.DISPLAY_GROW_UP_TIME, () -> config.displayGrowUpTime, newVal -> config.displayGrowUpTime = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .build())
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("text.config.section.misc"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableEmeraldTemptation"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableEmeraldTemptation.desc")))
                    .binding(Defaults.ENABLE_EMERALD_TEMPTATION, () -> config.enableEmeraldTemptation, newVal -> config.enableEmeraldTemptation = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enableNitwitLeashing"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enableNitwitLeashing.desc")))
                    .binding(Defaults.ENABLE_NITWIT_LEASHING, () -> config.enableNitwitLeashing, newVal -> config.enableNitwitLeashing = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Integer>createBuilder()
                    .name(Component.translatable("text.config.option.baggedTooltipMaxTrades"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.baggedTooltipMaxTrades.desc")))
                    .binding(Defaults.BAGGED_TOOLTIP_MAX_TRADES, () -> config.baggedTooltipMaxTrades, newVal -> config.baggedTooltipMaxTrades = newVal)
                    .controller(opt -> IntegerSliderControllerBuilder.create(opt).range(0, 20).step(1))
                    .build())
                .build())
        )
        .build();

    public static class Defaults {
        public static boolean ENABLE_MAX_TRADE_OVERRIDE = false;
        public static int MAX_TRADES_OVERRIDE_AMOUNT = -1;
        public static boolean ENABLE_WANDERING_TRADER_MAX_TRADE_OVERRIDE = false;
        public static int WANDERING_TRADER_MAX_TRADES_OVERRIDE_AMOUNT = -1;
        public static boolean ENABLE_DEMAND_BONUS = true;
        public static boolean ENABLE_GLOBAL_REPUTATION = false;
        public static boolean ENABLE_BAD_REPUTATION = true;
        public static boolean ENABLE_MAX_DISCOUNT_CAP = false;
        public static int MAX_DISCOUNT_PERCENT = 99;
        public static boolean ENABLE_TRADE_PREVIEW = true;

        public static boolean FORCE_VILLAGER_CONVERSION = false;
        public static boolean ENABLE_CONVERSION_TIME_OVERRIDE = false;
        public static int CONVERSION_TIME = 3600;
        public static boolean DISPLAY_CONVERSION_TIME = false;

        public static boolean ENABLE_GROW_UP_TIME_OVERRIDE = false;
        public static int GROW_UP_TIME = 24000;
        public static boolean DISPLAY_GROW_UP_TIME = false;

        public static boolean ENABLE_EMERALD_TEMPTATION = false;

        public static boolean ENABLE_NITWIT_LEASHING = false;

        public static int BAGGED_TOOLTIP_MAX_TRADES = 5;
    }
}
