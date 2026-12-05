package dev.backrooms.escape.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.backrooms.escape.EscapeTheMinecraftBackrooms;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = EscapeTheMinecraftBackrooms.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VhsClient {
    static final ResourceLocation VHS_EFFECT = new ResourceLocation(
            EscapeTheMinecraftBackrooms.MOD_ID, "shaders/post/vhs.json");
    private static KeyMapping toggleKey;
    static boolean enabled;
    static boolean wasInWorld;
    static long ticks;

    private VhsClient() {
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        toggleKey = new KeyMapping(
                "key.escapetheminecraftbackrooms.toggle_vhs",
                KeyConflictContext.IN_GAME,
                KeyModifier.NONE,
                InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "key.categories.escapetheminecraftbackrooms");
        event.register(toggleKey);
    }

    static void tick(Minecraft minecraft) {
        boolean inWorld = minecraft.level != null;
        if (inWorld && !wasInWorld) {
            setEnabled(minecraft, true);
        } else if (!inWorld && wasInWorld) {
            setEnabled(minecraft, false);
        }
        wasInWorld = inWorld;
        ticks++;

        if (inWorld && toggleKey != null) {
            while (toggleKey.consumeClick()) {
                setEnabled(minecraft, !enabled);
            }
        }
    }

    private static void setEnabled(Minecraft minecraft, boolean shouldEnable) {
        if (enabled == shouldEnable) {
            return;
        }

        GameRenderer renderer = minecraft.gameRenderer;
        if (shouldEnable) {
            renderer.loadEffect(VHS_EFFECT);
        } else {
            renderer.shutdownEffect();
        }
        enabled = shouldEnable;
    }
}
