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
    private static final int SCANLINE_COUNT = 8;
    private static final int UPDATE_INTERVAL_TICKS = 4;
    private static final ResourceLocation[] NOISE_FRAMES = {
            new ResourceLocation(EscapeTheMinecraftBackrooms.MOD_ID, "textures/misc/vhs_noise_0.png"),
            new ResourceLocation(EscapeTheMinecraftBackrooms.MOD_ID, "textures/misc/vhs_noise_1.png")
    };

    private static int cachedWidth = -1;
    private static int cachedHeight = -1;
    private static int[] scanlineY = new int[SCANLINE_COUNT];
    private static int trackingX;
    private static int trackingY;
    private static int trackingWidth;
    private static int noiseFrame;
    private static long lastVisualUpdate = Long.MIN_VALUE;

    private VhsForgeEvents() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        VhsClient.tick(minecraft);
        long tick = VhsClient.ticks;
        if (VhsClient.enabled && tick % UPDATE_INTERVAL_TICKS == 0 && lastVisualUpdate != tick) {
            updateVisualState(minecraft, tick);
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
        if (width != cachedWidth || height != cachedHeight) {
            cacheScanlines(width, height);
        }

        var graphics = event.getGuiGraphics();

        // Eight cached scanline positions: no random work or per-pixel shader.
        for (int y : scanlineY) {
            graphics.fill(0, y, width, y + 1, 0x32101820);
        }

        // Reuse one of two tiny noise-strip textures, changing frames only at 5 Hz.
        int stripHeight = Math.min(10, height);
        graphics.blit(NOISE_FRAMES[noiseFrame], 0, height - stripHeight,
                0.0F, 0.0F, width, stripHeight, 256, 8);

        int bandHeight = Math.min(2, height);
        graphics.fill(trackingX, trackingY, Math.min(width, trackingX + trackingWidth),
                Math.min(height, trackingY + bandHeight), 0x40DCE8F2);

        // A rare two-line chroma tear (about once every six seconds).
        long tick = VhsClient.ticks;
        if (tick % 120L < 4L) {
            int tearY = Math.min(height - 1, trackingY + 3);
            graphics.fill(trackingX, tearY, width, tearY + 1, 0x60D64C58);
            graphics.fill(0, Math.max(0, tearY - 2), Math.max(1, width - trackingX), tearY,
                    0x6038DCE8);
        }
    }

    private static void cacheScanlines(int width, int height) {
        cachedWidth = width;
        cachedHeight = height;
        trackingWidth = Math.max(1, width * 3 / 4);
        trackingX = 0;
        trackingY = Math.max(0, height / 3);

        for (int i = 0; i < SCANLINE_COUNT; i++) {
            scanlineY[i] = Math.min(height - 1, (i + 1) * height / (SCANLINE_COUNT + 1));
        }
    }

    private static void updateVisualState(Minecraft minecraft, long tick) {
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        if (width != cachedWidth || height != cachedHeight) {
            cacheScanlines(width, height);
        }

        trackingY = (trackingY + Math.max(1, height / 180)) % Math.max(1, height - 2);
        int maxX = Math.max(1, width - trackingWidth);
        trackingX = (trackingX + Math.max(1, width / 97)) % maxX;
        noiseFrame = (int) ((tick / UPDATE_INTERVAL_TICKS) & 1L);
        lastVisualUpdate = tick;
    }
}
