package org.sosly.arcaneadditions.mixin;

import com.mna.gui.HUDOverlayRenderer;
import org.sosly.arcaneadditions.events.spells.AstralProjectionClientEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = HUDOverlayRenderer.class, remap = false)
public abstract class PossessionHudMixin {
    @ModifyConstant(method = "onRenderGameOverlay", constant = @Constant(stringValue = "gui.mna.doublejumptoexitprompt"))
    private static String arcaneadditions$projectionExitPrompt(String originalKey) {
        if (AstralProjectionClientEvents.isProjecting()) {
            return "gui.arcaneadditions.astral_projection.exit";
        }

        return originalKey;
    }
}
