package com.astrologic.planariumbackport.common.network;

import com.astrologic.planariumbackport.common.block.tile.PlanariumTile;
import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class PacketUpdateDimTile extends AbstractPacket {
    public BlockPos pos;
    public StructureTemplate structureTemplate;

    public PacketUpdateDimTile(BlockPos pos, StructureTemplate structureTemplate) {
        this.pos = pos;
        this.structureTemplate = structureTemplate;
    }

    public PacketUpdateDimTile(FriendlyByteBuf buf) {
        this.pos = buf.readBlockPos();
        this.structureTemplate = new StructureTemplate();
        CompoundTag tag = buf.readNbt();
        if (tag != null) {
            this.structureTemplate.load(BuiltInRegistries.BLOCK.asLookup(), tag);
        }
    }

    @Override
    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeNbt(structureTemplate.save(new CompoundTag()));
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ClientLevel world = Minecraft.getInstance().level;
            if (world != null && world.getBlockEntity(pos) instanceof PlanariumTile planariumTile) {
                planariumTile.setTemplateClientSide(structureTemplate);
            }
        });
        context.setPacketHandled(true);
    }
}
