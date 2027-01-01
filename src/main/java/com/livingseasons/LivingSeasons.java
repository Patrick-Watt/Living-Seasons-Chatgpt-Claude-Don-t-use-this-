package com.livingseasons;

import com.livingseasons.season.SeasonCommands;
import com.livingseasons.season.SeasonRuntime;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LivingSeasons implements ModInitializer {
    public static final String MOD_ID = "livingseasons";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        SeasonCommands.register();
        ServerLifecycleEvents.SERVER_STARTED.register(SeasonRuntime::start);
        ServerTickEvents.END_SERVER_TICK.register(SeasonRuntime::tick);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> SeasonRuntime.stop());
        LOGGER.info("Living Seasons initialized: season clock, world persistence, and commands registered.");
    }
}
