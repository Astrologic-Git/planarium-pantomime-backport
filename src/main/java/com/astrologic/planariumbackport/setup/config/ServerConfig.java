package com.astrologic.planariumbackport.setup.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ServerConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue PLANARIUM_UPDATE_RATE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        PLANARIUM_UPDATE_RATE = builder
                .comment("Ticks between Planarium preview updates.")
                .defineInRange("planariumUpdateRate", 20, 1, 1200);
        SPEC = builder.build();
    }

    private ServerConfig() {
    }
}
