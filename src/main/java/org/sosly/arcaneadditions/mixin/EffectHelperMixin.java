package org.sosly.arcaneadditions.mixin;

import com.mna.effects.EffectHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.sosly.arcaneadditions.entities.sorcery.AstralProjectionEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EffectHelper.class, remap = false)
public abstract class EffectHelperMixin {
    @Inject(method = "removeDoubleTapEvents", at = @At("HEAD"))
    private static void arcaneadditions$toggleProjectionFlight(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer controller) {
            AstralProjectionEntity.getActive(controller).ifPresent(AstralProjectionEntity::toggleFlight);
        }
    }
}
