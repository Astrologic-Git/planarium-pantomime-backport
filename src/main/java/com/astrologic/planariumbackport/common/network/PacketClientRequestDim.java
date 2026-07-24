package com.astrologic.planariumbackport.common.network;

import com.astrologic.planariumbackport.common.block.tile.PlanariumTile;
import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketClientRequestDim extends AbstractPacket {
    public BlockPos pos;

    public PacketClientRequestDim(BlockPos pos) {
        this.pos = pos;
    }

    public PacketClientRequestDim(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null && player.level().getBlockEntity(pos) instanceof PlanariumTile planariumTile && planariumTile.key != null) {
                StructureTemplate template = PlanariumTile.dimManager.getTemplate(planariumTile.key);
                if (template != null) {
                    Networking.sendToPlayerClient(new PacketUpdateDimTile(pos, template), player);
                }
            }
        });
        context.setPacketHandled(true);
    }
}
