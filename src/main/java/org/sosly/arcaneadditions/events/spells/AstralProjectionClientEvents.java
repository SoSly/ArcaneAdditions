package org.sosly.arcaneadditions.events.spells;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.sosly.arcaneadditions.ArcaneAdditions;
import org.sosly.arcaneadditions.effects.EffectRegistry;

@Mod.EventBusSubscriber(modid = ArcaneAdditions.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class AstralProjectionClientEvents {
    public static boolean isProjecting() {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.hasEffect(EffectRegistry.ASTRAL_PROJECTION.get());
    }

    @SubscribeEvent
    public static void onRenderHand(RenderHandEvent event) {
        if (isProjecting()) {
            event.setCanceled(true);
        }
    }
}
