package com.chimericdream.pillagertweaks.mixin.client;

import com.chimericdream.pillagertweaks.merchant.PillagerProfession;
import com.chimericdream.pillagertweaks.merchant.PillagerRenderStateAccess;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(IllagerRenderState.class)
public abstract class PTIllagerRenderStateMixin implements PillagerRenderStateAccess {
    @Unique
    private @Nullable PillagerProfession pillagertweaks$profession;

    @Override
    public @Nullable PillagerProfession pillagertweaks$getProfession() {
        return this.pillagertweaks$profession;
    }

    @Override
    public void pillagertweaks$setProfession(@Nullable PillagerProfession profession) {
        this.pillagertweaks$profession = profession;
    }
}
