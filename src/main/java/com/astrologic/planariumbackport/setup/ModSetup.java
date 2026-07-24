package com.astrologic.planariumbackport.setup;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.astrologic.planariumbackport.common.world.dimension.PlanariumChunkGenerator;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModSetup {
    private static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, PlanariumBackport.MOD_ID);
    public static final RegistryObject<Codec<PlanariumChunkGenerator>> VOID_CHUNK_GENERATOR_CODEC =
            CHUNK_GENERATORS.register("void_chunk_generator", PlanariumChunkGenerator::makeCodec);

    private ModSetup() {
    }

    public static void register(IEventBus bus) {
        CHUNK_GENERATORS.register(bus);
    }
}
