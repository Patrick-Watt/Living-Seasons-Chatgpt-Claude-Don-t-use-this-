package com.livingseasons;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LivingSeasons implements ModInitializer {
    public static final String MOD_ID = "livingseasons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Living Seasons is starting. Season simulation foundation loaded.");
    }
}
