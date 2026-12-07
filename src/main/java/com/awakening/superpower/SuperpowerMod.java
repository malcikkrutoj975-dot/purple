package com.awakening.superpower;

import com.awakening.superpower.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SuperpowerMod implements ModInitializer {
    public static final String MOD_ID = "superpower";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        LOGGER.info("Superpower: Awakening initialized — artifacts are ready.");
    }
}
