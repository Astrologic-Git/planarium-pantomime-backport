package com.astrologic.planariumbackport.common.network;

import com.astrologic.planariumbackport.common.block.tile.PlanariumTeleportCoordinator;
import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketPlanariumTeleportReady extends AbstractPacket {
    private final ResourceLocation dimension;
    private final long requestId;

    public PacketPlanariumTeleportReady(ResourceLocation dimension, long requestId) {
        this.dimension = dimension;
        this.requestId = requestId;
    }

    public PacketPlanariumTeleportReady(FriendlyByteBuf buffer) {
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
            if (context.getSender() != null) {
                PlanariumTeleportCoordinator.complete(context.getSender(), dimension, requestId);
            }
        });
        context.setPacketHandled(true);
    }
}
