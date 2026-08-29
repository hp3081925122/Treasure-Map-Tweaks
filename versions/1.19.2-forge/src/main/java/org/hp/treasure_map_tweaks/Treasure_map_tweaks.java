package org.hp.treasure_map_tweaks;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(Treasure_map_tweaks.MODID)
public final class Treasure_map_tweaks {
    public static final String MODID = "treasure_map_tweaks";

    public Treasure_map_tweaks() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
}
