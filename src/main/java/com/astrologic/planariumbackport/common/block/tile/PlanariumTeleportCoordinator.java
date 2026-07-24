package com.astrologic.planariumbackport.common.block.tile;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.astrologic.planariumbackport.common.network.Networking;
import com.astrologic.planariumbackport.common.network.PacketPreparePlanariumTeleport;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.level.LevelEvent;
import qouteall.q_misc_util.dimension.DimensionIdManagement;
import qouteall.q_misc_util.dimension.DimensionIdRecord;
import qouteall.q_misc_util.forge.networking.Dim_Sync;
import qouteall.q_misc_util.forge.networking.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public final class PlanariumTeleportCoordinator {
    private static final Logger LOGGER = LoggerFactory.getLogger(PlanariumTeleportCoordinator.class);
    private static final long TIMEOUT_NANOS = TimeUnit.SECONDS.toNanos(5);
    private static final AtomicLong NEXT_ID = new AtomicLong();
    private static final Map<UUID, PendingTeleport> PENDING = new ConcurrentHashMap<>();

    private PlanariumTeleportCoordinator() {
    }

    public static void synchronizeLoadedDimensions() {
        DimensionIdManagement.updateAndSaveServerDimIdRecord();
    }

    public static void clear(UUID playerId) {
        PENDING.remove(playerId);
    }

    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level
                && PlanariumBackport.MOD_ID.equals(level.dimension().location().getNamespace())) {
            DimensionIdRecord record = DimensionIdRecord.serverRecord;
            if (record != null && !record.getDimIdSet().contains(level.dimension())) {
                DimensionIdManagement.updateAndSaveServerDimIdRecord();
            }
        }
    }

    public static boolean begin(ServerPlayer player, ServerLevel target, BlockPos spawnPos, float yaw, float pitch) {
        try {
            if (DimensionIdRecord.serverRecord == null
                    || !DimensionIdRecord.serverRecord.getDimIdSet().contains(target.dimension())) {
                DimensionIdManagement.updateAndSaveServerDimIdRecord();
            }
            Message.sendToPlayer(new Dim_Sync(), player);
        } catch (RuntimeException exception) {
            LOGGER.error("Could not synchronize Planarium dimension {}", target.dimension().location(), exception);
            return true;
        }

        long requestId = NEXT_ID.incrementAndGet();
        PENDING.put(player.getUUID(), new PendingTeleport(
                requestId,
                player.level().dimension().location(),
                target.dimension().location(),
                spawnPos,
                yaw,
                pitch,
                System.nanoTime()
        ));
        Networking.sendToPlayerClient(new PacketPreparePlanariumTeleport(target.dimension().location(), requestId), player);
        return true;
    }

    public static void complete(ServerPlayer player, ResourceLocation targetDimension, long requestId) {
        PendingTeleport pending = PENDING.get(player.getUUID());
        if (pending == null || pending.requestId != requestId || !pending.targetDimension.equals(targetDimension)) {
            return;
        }
        if (System.nanoTime() - pending.createdAt > TIMEOUT_NANOS
                || !player.level().dimension().location().equals(pending.sourceDimension)) {
            PENDING.remove(player.getUUID(), pending);
            return;
        }

        ServerLevel target = player.server.getLevel(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.DIMENSION,
                pending.targetDimension
        ));
        if (target == null || !PENDING.remove(player.getUUID(), pending)) {
            return;
        }
        player.teleportTo(
                target,
                pending.spawnPos.getX() + 0.5,
                pending.spawnPos.getY() + 1,
                pending.spawnPos.getZ() + 0.5,
                pending.yaw,
                pending.pitch
        );
    }

    private record PendingTeleport(
            long requestId,
            ResourceLocation sourceDimension,
            ResourceLocation targetDimension,
            BlockPos spawnPos,
            float yaw,
            float pitch,
            long createdAt
    ) {
    }
}
