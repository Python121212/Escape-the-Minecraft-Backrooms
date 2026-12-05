package dev.backrooms.escape;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

@Mod(EscapeTheMinecraftBackrooms.MOD_ID)
public final class EscapeTheMinecraftBackrooms {
    public static final String MOD_ID = "escapetheminecraftbackrooms";
    private static final Logger LOGGER = LogUtils.getLogger();

    public EscapeTheMinecraftBackrooms() {
        LOGGER.info("Escape the Minecraft Backrooms loaded.");
    }
}
