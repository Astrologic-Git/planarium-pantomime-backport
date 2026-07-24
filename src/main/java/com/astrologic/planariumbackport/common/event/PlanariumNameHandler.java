package com.astrologic.planariumbackport.common.event;

import com.astrologic.planariumbackport.common.block.tile.PlanariumTile;
import com.hollingsworth.arsnouveau.api.event.EffectResolveEvent;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectName;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.BlockHitResult;

public final class PlanariumNameHandler {
    private PlanariumNameHandler() {
    }

    public static void onEffectResolved(EffectResolveEvent.Post event) {
        if (event.world.isClientSide
                || event.resolveEffect != EffectName.INSTANCE
                || !(event.rayTraceResult instanceof BlockHitResult hitResult)) {
            return;
        }

        PlanariumTile planarium = findPlanarium(event, hitResult.getBlockPos());
        if (planarium == null) {
            return;
        }

        Component name = EffectName.INSTANCE.getName(
                event.world,
                event.shooter,
                event.spellStats,
                event.context,
                event.resolver
        );
        if (name != null && !name.getString().isBlank()) {
            planarium.setName(name);
        }
    }

    private static PlanariumTile findPlanarium(EffectResolveEvent.Post event, BlockPos hitPos) {
        if (event.world.getBlockEntity(hitPos) instanceof PlanariumTile planarium) {
            return planarium;
        }
        if (event.world.getBlockEntity(hitPos.below()) instanceof PlanariumTile planarium) {
            return planarium;
        }
        return null;
    }
}
