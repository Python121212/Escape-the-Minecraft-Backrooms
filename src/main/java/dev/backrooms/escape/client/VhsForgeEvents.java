package dev.backrooms.escape.client;

import dev.backrooms.escape.EscapeTheMinecraftBackrooms;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EscapeTheMinecraftBackrooms.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class VhsForgeEvents {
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

        // A single-pixel dark line every four GUI pixels gives an unmistakable
        // analog scanline texture without allocating or uploading a noise texture.
        for (int y = 0; y < height; y += 4) {
            graphics.fill(0, y, width, y + 1, 0x26050A10);
        }

        // A faint moving tracking band makes the effect read as VHS rather than
        // a static CRT filter. It only adds two simple GUI quads per frame.
        int bandY = (int) ((VhsClient.ticks * 3L) % Math.max(1, height - 4));
        graphics.fill(0, bandY, width, bandY + 2, 0x24DCE8F2);
        if (VhsClient.ticks % 97L < 2L) {
            graphics.fill(0, Math.max(0, bandY - 3), width, Math.max(1, bandY - 1), 0x300A1018);
        }
    }
}
