package com.astrologic.planariumbackport.client.renderer;

import com.astrologic.planariumbackport.common.spell.MethodPantomime;
import com.hollingsworth.arsnouveau.api.item.ICasterTool;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PantomimeRenderer {
    private PantomimeRenderer() {
    }

    public static void renderOutline(PoseStack poseStack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }

        ItemStack heldItem = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!(heldItem.getItem() instanceof ICasterTool casterTool)) {
            return;
        }

        Spell spell = casterTool.getSpellCaster(heldItem).getSpell();
        if (!(spell.getCastMethod() instanceof MethodPantomime pantomime)) {
            return;
        }

        SpellStats stats = new SpellStats.Builder()
                .setAugments(spell.getAugments(0, player))
                .addItemsFromEntity(player)
                .build(
                        MethodPantomime.INSTANCE,
                        null,
                        player.level(),
                        player,
                        SpellContext.fromEntity(spell, player, heldItem)
                );
        if (!stats.isSensitive()) {
            return;
        }

        BlockPos target = pantomime.findPosition(player, stats).getBlockPos();
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        poseStack.pushPose();
        poseStack.translate(target.getX() - camera.x, target.getY() - camera.y, target.getZ() - camera.z);

        OutlineBufferSource buffer = Minecraft.getInstance().renderBuffers().outlineBufferSource();
        VertexConsumer lines = buffer.getBuffer(RenderType.lines());
        int color = spell.color.getColor();
        LevelRenderer.renderLineBox(
                poseStack,
                lines,
                0, 0, 0,
                1, 1, 1,
                FastColor.ARGB32.red(color) / 255.0F,
                FastColor.ARGB32.green(color) / 255.0F,
                FastColor.ARGB32.blue(color) / 255.0F,
                1.0F
        );
        poseStack.popPose();
    }
}
