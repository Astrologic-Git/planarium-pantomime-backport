package com.astrologic.planariumbackport.common.network;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.hollingsworth.arsnouveau.common.network.AbstractPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;

public final class Networking {
    private static final String VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            PlanariumBackport.id("network"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int id;

    private Networking() {
    }

    public static void registerMessages() {
        register(PacketClientRequestDim.class, PacketClientRequestDim::new, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        register(PacketUpdateDimTile.class, PacketUpdateDimTile::new, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        register(PacketPreparePlanariumTeleport.class, PacketPreparePlanariumTeleport::new, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        register(PacketPlanariumTeleportReady.class, PacketPlanariumTeleportReady::new, Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private static <T extends AbstractPacket> void register(
            Class<T> type,
            java.util.function.Function<net.minecraft.network.FriendlyByteBuf, T> decoder,
            Optional<NetworkDirection> direction) {
        INSTANCE.registerMessage(id++, type, AbstractPacket::toBytes, decoder, AbstractPacket::handle, direction);
    }

    public static void sendToServer(AbstractPacket packet) {
        INSTANCE.sendToServer(packet);
    }

    public static void sendToPlayerClient(AbstractPacket packet, ServerPlayer player) {
        INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToNearbyClient(ServerLevel level, BlockPos pos, AbstractPacket packet) {
        INSTANCE.send(PacketDistributor.TRACKING_CHUNK.with(() -> level.getChunkAt(pos)), packet);
    }
}
