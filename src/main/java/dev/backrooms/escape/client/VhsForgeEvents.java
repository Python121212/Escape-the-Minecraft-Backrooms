package dev.backrooms.escape.client;

import dev.backrooms.escape.EscapeTheMinecraftBackrooms;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EscapeTheMinecraftBackrooms.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class VhsForgeEvents {
    private static final ResourceLocation VHS_OVERLAY = new ResourceLocation(
            EscapeTheMinecraftBackrooms.MOD_ID, "textures/misc/vhs_overlay.png");

    private VhsForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            VhsClient.tick(Minecraft.getInstance());
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        if (!VhsClient.enabled) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        var graphics = event.getGuiGraphics();

        // One small static texture replaces hundreds of per-frame fill calls.
        // Its scanlines and vignette are stretched to the GUI in a single draw.
        graphics.blit(VHS_OVERLAY, 0, 0, 0.0F, 0.0F, width, height, 256, 256);

        // Keep the moving tape-tracking cue to one additional lightweight quad.
        int bandY = (int) ((VhsClient.ticks * 2L) % Math.max(1, height - 3));
        graphics.fill(0, bandY, width, bandY + 2, 0x24DCE8F2);
    }
}
