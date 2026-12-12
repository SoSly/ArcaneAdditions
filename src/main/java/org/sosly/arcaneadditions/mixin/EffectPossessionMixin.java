package org.sosly.arcaneadditions.mixin;

import com.mna.effects.beneficial.EffectPossession;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.sosly.arcaneadditions.effects.EffectRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = EffectPossession.class, remap = false)
public abstract class EffectPossessionMixin {
    @Inject(method = "canEndEarly", at = @At("HEAD"), cancellable = true)
    private void arcaneadditions$keepProjectionOnDoubleTap(LivingEntity entity, MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Player && entity.hasEffect(EffectRegistry.ASTRAL_PROJECTION.get())) {
            cir.setReturnValue(false);
        }
    }
}
