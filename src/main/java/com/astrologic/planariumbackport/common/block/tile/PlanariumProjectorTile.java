package com.astrologic.planariumbackport.common.block.tile;

import com.astrologic.planariumbackport.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.common.block.tile.ModdedTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class PlanariumProjectorTile extends ModdedTile {
    public PlanariumProjectorTile(BlockPos pos, BlockState state) {
        super(BlockRegistry.PLANARIUM_PROJECTOR_TILE.get(), pos, state);
    }

    @Override
    public @NotNull AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(64.0);
    }
}
