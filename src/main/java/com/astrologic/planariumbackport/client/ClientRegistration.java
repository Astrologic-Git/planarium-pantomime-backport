package com.astrologic.planariumbackport.client;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.astrologic.planariumbackport.client.renderer.tile.PlanariumProjectorRenderer;
import com.astrologic.planariumbackport.client.renderer.tile.PlanariumRenderer;
import com.astrologic.planariumbackport.common.world.dimension.JarDimensionEffects;
import com.astrologic.planariumbackport.setup.registry.BlockRegistry;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = PlanariumBackport.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientRegistration {
    private ClientRegistration() {
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockRegistry.PLANARIUM_TILE.get(), PlanariumRenderer::new);
        event.registerBlockEntityRenderer(BlockRegistry.PLANARIUM_PROJECTOR_TILE.get(), PlanariumProjectorRenderer::new);
    }

    @SubscribeEvent
    public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
        event.register(PlanariumBackport.id("jar"), new JarDimensionEffects());
    }
}
