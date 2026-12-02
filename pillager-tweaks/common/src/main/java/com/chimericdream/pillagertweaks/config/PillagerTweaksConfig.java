package com.chimericdream.pillagertweaks.config;

import com.chimericdream.lib.config.YaclConfig;
import com.chimericdream.pillagertweaks.ModInfo;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;

/**
 * The mod config. Each feature has its own on/off switch.
 *
 * <p>To add a feature:
 * <ol>
 *   <li>Add a {@code @SerialEntry public boolean enableX = Defaults.ENABLE_X;} field.</li>
 *   <li>Add the default to {@link Defaults}.</li>
 *   <li>Add a tick box {@code Option} to a category in the screen below.</li>
 *   <li>Add the {@code text.config.option.enableX} and {@code .desc} keys to {@code en_us.json}.</li>
 *   <li>Check the field at the start of the feature code, so that the feature does nothing when it is off.</li>
 *   <li>Add a row to the settings table in the guide book.</li>
 * </ol>
 * See {@code VillagerTweaksConfig} for a full example.
 */
public class PillagerTweaksConfig {
    @SerialEntry
    public boolean enablePacifiedPillagers = Defaults.ENABLE_PACIFIED_PILLAGERS;
    @SerialEntry
    public boolean enablePillagerTemptation = Defaults.ENABLE_PILLAGER_TEMPTATION;
    @SerialEntry
    public boolean enablePillagerMerchants = Defaults.ENABLE_PILLAGER_MERCHANTS;

    public static final YaclConfig<PillagerTweaksConfig> CONFIG = YaclConfig.builder(PillagerTweaksConfig.class, ModInfo.MOD_ID)
        .screen((defaults, config, builder) -> builder
            .title(Component.translatable("text.config.title"))
            .category(ConfigCategory.createBuilder()
                .name(Component.translatable("text.config.section.pillagers"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enablePacifiedPillagers"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enablePacifiedPillagers.desc")))
                    .binding(Defaults.ENABLE_PACIFIED_PILLAGERS, () -> config.enablePacifiedPillagers, newVal -> config.enablePacifiedPillagers = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enablePillagerTemptation"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enablePillagerTemptation.desc")))
                    .binding(Defaults.ENABLE_PILLAGER_TEMPTATION, () -> config.enablePillagerTemptation, newVal -> config.enablePillagerTemptation = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .option(Option.<Boolean>createBuilder()
                    .name(Component.translatable("text.config.option.enablePillagerMerchants"))
                    .description(OptionDescription.of(Component.translatable("text.config.option.enablePillagerMerchants.desc")))
                    .binding(Defaults.ENABLE_PILLAGER_MERCHANTS, () -> config.enablePillagerMerchants, newVal -> config.enablePillagerMerchants = newVal)
                    .controller(TickBoxControllerBuilder::create)
                    .build())
                .build())
        )
        .build();

    public static class Defaults {
        public static final boolean ENABLE_PACIFIED_PILLAGERS = false;
        public static final boolean ENABLE_PILLAGER_TEMPTATION = false;
        public static final boolean ENABLE_PILLAGER_MERCHANTS = false;
    }
}
