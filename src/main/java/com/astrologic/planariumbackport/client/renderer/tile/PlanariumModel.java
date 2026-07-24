package com.astrologic.planariumbackport.client.renderer.tile;

import com.astrologic.planariumbackport.PlanariumBackport;
import com.hollingsworth.arsnouveau.client.renderer.tile.GenericModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.core.animatable.GeoAnimatable;

public class PlanariumModel extends GenericModel {
    public PlanariumModel(boolean dimModel) {
        super(dimModel ? "planarium_dimension" : "planarium");
        this.textLoc = PlanariumBackport.id("textures/" + textPathRoot + "/planarium.png");
    }


    @Override
    public @Nullable RenderType getRenderType(GeoAnimatable animatable, ResourceLocation texture) {
        return RenderType.entityCutout(texture);
    }
}
