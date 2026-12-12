package org.sosly.arcaneadditions.mixin;

import com.mna.effects.EffectInit;
import com.mna.network.messages.to_server.PossessionInputMessage;
import com.mna.tools.PossessionHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.sosly.arcaneadditions.entities.sorcery.AstralProjectionEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PossessionHelper.class, remap = false)
public abstract class PossessionHelperMixin {
    // Exit is not a possession attack and should not consume or inherit its cooldown.
    @Inject(method = "handleRemoteInput", at = @At("HEAD"), cancellable = true)
    private static void arcaneadditions$exitProjection(PossessionInputMessage input, Player player, Mob mob, CallbackInfo ci) {
        if (input.getType() != PossessionInputMessage.MessageType.CLICK || !(player instanceof ServerPlayer controller)
                || !(mob instanceof AstralProjectionEntity projection)) {
            return;
        }

        ci.cancel();
        if (AstralProjectionEntity.getActive(controller).orElse(null) == projection
                && controller.removeEffect(EffectInit.POSSESSION.get())) {
            projection.discard();
        }
    }
}
