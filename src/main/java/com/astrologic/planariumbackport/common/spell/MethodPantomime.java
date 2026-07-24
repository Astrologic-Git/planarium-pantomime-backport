package com.astrologic.planariumbackport.common.spell;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractCastMethod;
import com.hollingsworth.arsnouveau.api.spell.CastResolveType;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.SpellResolver;
import com.hollingsworth.arsnouveau.api.spell.SpellStats;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentAmplify;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentDampen;
import com.hollingsworth.arsnouveau.common.spell.augment.AugmentSensitive;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public final class MethodPantomime extends AbstractCastMethod {
    public static final MethodPantomime INSTANCE = new MethodPantomime();

    private MethodPantomime() {
        super(PlanariumBackport.id("glyph_pantomime"), "Pantomime");
    }

    public BlockHitResult findPosition(LivingEntity caster, SpellStats stats) {
        int offset = stats.getBuffCount(AugmentDampen.INSTANCE) > 0
                ? -1
                : stats.getBuffCount(AugmentAmplify.INSTANCE);
        Vec3 eyes = caster.getEyePosition(1.0F);
        double distance = caster.getViewXRot(1.0F) < 45.0F ? 2.0 + offset : 3.0 + offset;
        Vec3 target = eyes.add(caster.getViewVector(1.0F).scale(distance));
        Vec3 normal = caster.getViewVector(1.0F).scale(-1.0D);
        return new BlockHitResult(
                target,
                Direction.getNearest(normal.x, normal.y, normal.z),
                BlockPos.containing(target),
                true
        );
    }

    private CastResolveType resolve(Level level, LivingEntity caster, SpellStats stats, SpellResolver resolver) {
        resolver.onResolveEffect(level, findPosition(caster, stats));
        return CastResolveType.SUCCESS;
    }

    @Override
    public CastResolveType onCast(
            @Nullable ItemStack stack,
            LivingEntity caster,
            Level level,
            SpellStats stats,
            SpellContext context,
            SpellResolver resolver
    ) {
        return resolve(level, caster, stats, resolver);
    }

    @Override
    public CastResolveType onCastOnBlock(
            UseOnContext context,
            SpellStats stats,
            SpellContext spellContext,
            SpellResolver resolver
    ) {
        return resolve(context.getLevel(), context.getPlayer(), stats, resolver);
    }

    @Override
    public CastResolveType onCastOnBlock(
            BlockHitResult hit,
            LivingEntity caster,
            SpellStats stats,
            SpellContext spellContext,
            SpellResolver resolver
    ) {
        return resolve(caster.getCommandSenderWorld(), caster, stats, resolver);
    }

    @Override
    public CastResolveType onCastOnEntity(
            @Nullable ItemStack stack,
            LivingEntity caster,
            Entity target,
            InteractionHand hand,
            SpellStats stats,
            SpellContext spellContext,
            SpellResolver resolver
    ) {
        return resolve(caster.level(), caster, stats, resolver);
    }

    @Override
    protected int getDefaultManaCost() {
        return 5;
    }

    @Override
    protected @NotNull Set<AbstractAugment> getCompatibleAugments() {
        return Set.of(AugmentAmplify.INSTANCE, AugmentDampen.INSTANCE, AugmentSensitive.INSTANCE);
    }

    @Override
    protected void addDefaultAugmentLimits(Map<ResourceLocation, Integer> defaults) {
        super.addDefaultAugmentLimits(defaults);
        defaults.put(AugmentDampen.INSTANCE.getRegistryName(), 1);
    }

    @Override
    public String getBookDescription() {
        return "Applies spells to a nearby block in your line of sight. Dampen reduces the distance, Amplify increases it, and Sensitive highlights the selected block.";
    }
}
