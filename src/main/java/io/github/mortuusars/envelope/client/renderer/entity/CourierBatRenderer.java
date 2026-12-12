package io.github.mortuusars.envelope.client.renderer.entity;

import io.github.mortuusars.envelope.Envelope;
import io.github.mortuusars.envelope.client.model.CourierBatModel;
import io.github.mortuusars.envelope.client.renderer.entity.layer.BatBackpackLayer;
import io.github.mortuusars.envelope.world.entity.CourierBat;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class CourierBatRenderer extends MobRenderer<CourierBat, CourierBatModel> {
    public static final ModelLayerLocation MODEL_LAYER = new ModelLayerLocation(Envelope.resource("courier_bat"), "main");
    private static final ResourceLocation BAT_LOCATION = Envelope.resource("textures/entity/bat/courier_bat.png");

    public CourierBatRenderer(EntityRendererProvider.Context context) {
        super(context, new CourierBatModel(context.bakeLayer(MODEL_LAYER)), 0.25F);
        addLayer(new BatBackpackLayer(this, context.bakeLayer(BatBackpackLayer.MODEL_LAYER)));
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(CourierBat entity) {
        return BAT_LOCATION;
    }
}
