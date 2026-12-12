package io.github.mortuusars.envelope.client.model;

import io.github.mortuusars.envelope.world.entity.CourierBat;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.NotNull;

public class CourierBatModel extends HierarchicalModel<CourierBat> {
    private final ModelPart root;
    private final ModelPart head;

    public CourierBatModel(ModelPart root) {
        super(RenderType::entityCutout);
        this.root = root;
        this.head = root.getChild("head");
    }

    public static LayerDefinition createLayerDefinition() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // bat.bbmodel uses (0, 7, 0) as the shared pivot for the head and torso.
        PartPose neck = PartPose.offset(0, 17, 0);
        root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(0, 7).addBox(-2, -3, -1, 4, 3, 2)
                .texOffs(8, 15).addBox(1, -6, 0, 3, 5, 0)
                .texOffs(1, 15).addBox(-4, -6, 0, 3, 5, 0), neck);

        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, 0, -1, 3, 5, 2), neck);
        body.addOrReplaceChild("feet", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-1.5F, 0, 0, 3, 2, 0), PartPose.offset(0, 5, 0));

        // Parent the outer wings to their respective shoulders for Envelope's flight keyframes.
        PartDefinition rightWing = body.addOrReplaceChild("right_wing", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-2, -2, 0, 2, 7, 0), PartPose.offset(-1.5F, 0, 0));
        rightWing.addOrReplaceChild("right_wing_tip", CubeListBuilder.create()
                .texOffs(16, 0).addBox(-6, -2, 0, 6, 8, 0), PartPose.offset(-2, 0, 0));
        PartDefinition leftWing = body.addOrReplaceChild("left_wing", CubeListBuilder.create()
                .texOffs(12, 7).addBox(0, -2, 0, 2, 7, 0), PartPose.offset(1.5F, 0, 0));
        leftWing.addOrReplaceChild("left_wing_tip", CubeListBuilder.create()
                .texOffs(16, 8).addBox(0, -2, 0, 6, 8, 0), PartPose.offset(2, 0, 0));

        return LayerDefinition.create(mesh, 32, 32);
    }

    private static final AnimationDefinition FLIGHT = AnimationDefinition.Builder.withLength(0.5F)
              .looping()
              .addAnimation(
                    "head",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.125F, KeyframeAnimations.degreeVec(20.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "head",
                    new AnimationChannel(
                          AnimationChannel.Targets.POSITION,
                          new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "body",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.25F, KeyframeAnimations.degreeVec(52.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(40.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "body",
                    new AnimationChannel(
                          AnimationChannel.Targets.POSITION,
                          new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.125F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.25F, KeyframeAnimations.posVec(0.0F, 1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.375F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.4583F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "right_wing",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, -55.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, 35.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 45.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 25.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "right_wing_tip",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 50.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, 65.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, -135.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 50.5F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "left_wing",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -25.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.125F, KeyframeAnimations.degreeVec(0.0F, 55.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.25F, KeyframeAnimations.degreeVec(0.0F, -35.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, -45.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -25.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .addAnimation(
                    "left_wing_tip",
                    new AnimationChannel(
                          AnimationChannel.Targets.ROTATION,
                          new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -50.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.0417F, KeyframeAnimations.degreeVec(0.0F, -65.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.2083F, KeyframeAnimations.degreeVec(0.0F, 135.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
                          new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, -50.5F, 0.0F), AnimationChannel.Interpolations.LINEAR)
                    )
              )
              .build();

    @Override
    public @NotNull ModelPart root() {
        return this.root;
    }

    @Override
    public void setupAnim(CourierBat entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root().getAllParts().forEach(ModelPart::resetPose);
        boolean carryingMail = entity.hasMail();
        if (entity.flyAnimationState.isStarted()) {
            animate(entity.flyAnimationState, FLIGHT, ageInTicks, carryingMail ? 1.0F : 1.5F);
        } else {
            // A newly spawned courier can render before its first client tick.
            applyStatic(FLIGHT);
        }
        if (!carryingMail) {
            head.xRot += Mth.clamp(headPitch, -35, 25) * Mth.DEG_TO_RAD;
            head.yRot = Mth.clamp(netHeadYaw, -60, 60) * Mth.DEG_TO_RAD;
        }
    }
}
