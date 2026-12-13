package net.penumbra.api;

import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PenumbraApi implements ModInitializer {

    public static final String MOD_ID = "penumbra-api";
    public static final Logger LOGGER = LogManager.getLogger();

    // todo: move to config
    public static final boolean ENABLE_STRUCTURE_MUSIC_FADING = true;

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Penumbra API initialized!");
    }
}