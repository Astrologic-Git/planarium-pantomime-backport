package com.astrologic.planariumbackport;

import com.astrologic.planariumbackport.common.block.tile.PlanariumTile;
import com.astrologic.planariumbackport.common.event.PlanariumNameHandler;
import com.astrologic.planariumbackport.common.network.Networking;
import com.astrologic.planariumbackport.common.spell.MethodPantomime;
import com.astrologic.planariumbackport.setup.ModSetup;
import com.astrologic.planariumbackport.setup.config.ServerConfig;
import com.astrologic.planariumbackport.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.APIRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(PlanariumBackport.MOD_ID)
public final class PlanariumBackport {
    public static final String MOD_ID = "planarium_backport";
    public static final ResourceKey<Biome> BIOME_KEY =
            ResourceKey.create(Registries.BIOME, id("jar"));
    public static final ResourceKey<DimensionType> DIMENSION_TYPE_KEY =
            ResourceKey.create(Registries.DIMENSION_TYPE, id("jar"));

    public PlanariumBackport() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        BlockRegistry.register(modBus);
        ModSetup.register(modBus);
        APIRegistry.registerSpell(MethodPantomime.INSTANCE);
        Networking.registerMessages();
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, ServerConfig.SPEC);
        MinecraftForge.EVENT_BUS.addListener(PlanariumTile.DimManager::onBlockBroken);
        MinecraftForge.EVENT_BUS.addListener(PlanariumTile.DimManager::onBlockPlaced);
        MinecraftForge.EVENT_BUS.addListener(PlanariumNameHandler::onEffectResolved);
        ForgeChunkManager.setForcedChunkLoadingCallback(MOD_ID, (level, ticketHelper) -> {});
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
