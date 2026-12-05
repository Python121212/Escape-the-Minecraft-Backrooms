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

        long tick = VhsClient.ticks;

        // Sparse scanlines hint at tape playback without a full-screen texture
        // or post-processing pass. Only 20 one-pixel rows are drawn per frame.
        for (int i = 1; i <= 20; i++) {
            int y = i * height / 21;
            graphics.fill(0, y, width, y + 1, 0x25101820);
        }

        // A partial-width rolling tracking streak keeps the VHS motion visible.
        int bandHeight = 2;
        int bandY = (int) ((tick * 2L) % Math.max(1, height - bandHeight));
        int bandWidth = Math.max(1, width * 3 / 4);
        int bandX = (int) ((tick * 7L) % Math.max(1, width - bandWidth));
        graphics.fill(bandX, bandY, bandX + bandWidth, bandY + bandHeight, 0x40DCE8F2);

        // Brief color-fringed tape tears, plus a few short dropout fragments.
        if (tick % 100L < 4L) {
            int tearY = Math.min(height - 1, bandY + 3);
            int tearX = (int) ((tick * 29L) % Math.max(1, width / 2));
            graphics.fill(tearX, tearY, width, tearY + 1, 0x50D64C58);
            graphics.fill(0, Math.max(0, tearY - 2), Math.max(1, width - tearX), Math.max(1, tearY - 1), 0x5038DCE8);
        }

        for (int i = 0; i < 4; i++) {
            int seed = (int) (tick * 31L + i * 97L);
            int x = Math.floorMod(seed * 17, width);
            int y = Math.max(0, height - 18 + Math.floorMod(seed * 7, 18));
            int fragmentWidth = Math.max(1, Math.min(width - x, 4 + Math.floorMod(seed, Math.max(1, width / 6))));
            graphics.fill(x, y, x + fragmentWidth, y + 1, (i % 2 == 0) ? 0x6030D9E5 : 0x60E14B54);
        }
    }
}
