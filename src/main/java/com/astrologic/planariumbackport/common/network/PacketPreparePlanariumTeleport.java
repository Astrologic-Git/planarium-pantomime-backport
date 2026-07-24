package com.astrologic.planariumbackport.common.network;

import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.ModList;

import java.util.function.Supplier;

public class PacketPreparePlanariumTeleport extends AbstractPacket {
    private final ResourceLocation dimension;
    private final long requestId;

    public PacketPreparePlanariumTeleport(ResourceLocation dimension, long requestId) {
        this.dimension = dimension;
        this.requestId = requestId;
    }

    public PacketPreparePlanariumTeleport(FriendlyByteBuf buffer) {
        this(buffer.readResourceLocation(), buffer.readLong());
    }

    @Override
    public void toBytes(FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(dimension);
        buffer.writeLong(requestId);
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ResourceKey<Level> key = ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, dimension);
            if (ModList.get().isLoaded("immersive_portals") && isDimensionSynchronized(key)) {
                Networking.sendToServer(new PacketPlanariumTeleportReady(dimension, requestId));
            }
        });
        context.setPacketHandled(true);
    }

    private static boolean isDimensionSynchronized(ResourceKey<Level> key) {
        try {
            Class<?> recordClass = Class.forName("qouteall.q_misc_util.dimension.DimensionIdRecord");
            Object record = recordClass.getField("clientRecord").get(null);
            if (record == null) {
                return false;
            }
            Object dimensions = recordClass.getMethod("getDimIdSet").invoke(record);
            return dimensions instanceof java.util.Set<?> set && set.contains(key);
        } catch (ReflectiveOperationException exception) {
            return false;
        }
    }
}
