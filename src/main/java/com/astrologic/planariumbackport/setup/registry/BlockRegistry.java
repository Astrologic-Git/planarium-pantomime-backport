package com.astrologic.planariumbackport.setup.registry;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.astrologic.planariumbackport.common.block.DimBoundary;
import com.astrologic.planariumbackport.common.block.Planarium;
import com.astrologic.planariumbackport.common.block.PlanariumProjector;
import com.astrologic.planariumbackport.common.block.tile.PlanariumProjectorTile;
import com.astrologic.planariumbackport.common.block.tile.PlanariumTile;
import com.hollingsworth.arsnouveau.common.util.RegistryWrapper;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class BlockRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, PlanariumBackport.MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PlanariumBackport.MOD_ID);
    public static final DeferredRegister<BlockEntityType<?>> TILES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PlanariumBackport.MOD_ID);

    private static final RegistryObject<DimBoundary> DIM_BOUNDARY_OBJECT = BLOCKS.register("dim_boundary", DimBoundary::new);
    private static final RegistryObject<Planarium> PLANARIUM_OBJECT = BLOCKS.register("planarium", Planarium::new);
    private static final RegistryObject<PlanariumProjector> PLANARIUM_PROJECTOR_OBJECT = BLOCKS.register("planarium_projector", PlanariumProjector::new);

    public static final RegistryWrapper<DimBoundary> DIM_BOUNDARY = new RegistryWrapper<>(DIM_BOUNDARY_OBJECT);
    public static final RegistryWrapper<Planarium> PLANARIUM = new RegistryWrapper<>(PLANARIUM_OBJECT);
    public static final RegistryWrapper<PlanariumProjector> PLANARIUM_PROJECTOR = new RegistryWrapper<>(PLANARIUM_PROJECTOR_OBJECT);

    public static final RegistryObject<BlockEntityType<PlanariumTile>> PLANARIUM_TILE =
            TILES.register("planarium", () -> BlockEntityType.Builder.of(PlanariumTile::new, PLANARIUM_OBJECT.get()).build(null));
    public static final RegistryObject<BlockEntityType<PlanariumProjectorTile>> PLANARIUM_PROJECTOR_TILE =
            TILES.register("planarium_projector", () -> BlockEntityType.Builder.of(PlanariumProjectorTile::new, PLANARIUM_PROJECTOR_OBJECT.get()).build(null));

    private static final RegistryObject<Item> PLANARIUM_ITEM =
            ITEMS.register("planarium", () -> new BlockItem(PLANARIUM_OBJECT.get(), new Item.Properties()));

    private BlockRegistry() {
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TILES.register(bus);
    }
}
