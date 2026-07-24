package com.astrologic.planariumbackport.common.mixin;

import com.astrologic.planariumbackport.setup.registry.BlockRegistry;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ServerGamePacketListenerImpl.class)
public class PlanariumInteractionMixin {
    @Shadow
    public ServerPlayer player;

    @ModifyConstant(method = "handleUseItemOn", constant = @Constant(doubleValue = 1.0000001D))
    private double allowTallPlanariumInteraction(double original, ServerboundUseItemOnPacket packet) {
        var pos = packet.getHitResult().getBlockPos();
        if (player.level().getBlockState(pos).is(BlockRegistry.PLANARIUM.get())) {
            return 1.82D;
        }
        return original;
    }
}
