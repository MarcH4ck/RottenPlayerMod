package marchack.rottenplayer;

import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.joml.Vector3f;

public class CustomPlayerFeature extends FeatureRenderer<PlayerEntity, PlayerEntityModel<PlayerEntity>> {

    private final BipedEntityModel<PlayerEntity> skeletonModel;
    private final VillagerResemblingModel<PlayerEntity> villagerModel;

    private static final Identifier FARMER_HAT = new Identifier("minecraft","textures/entity/villager/profession/farmer.png");  // Hats just for the looks :>
    private static final Identifier FISHERMAN_HAT = new Identifier("minecraft","textures/entity/villager/profession/fisherman.png");

    private static final Identifier SKELETON_TEXTURE = new Identifier("minecraft", "textures/entity/skeleton/skeleton.png");

    public CustomPlayerFeature(FeatureRendererContext<PlayerEntity, PlayerEntityModel<PlayerEntity>> context, EntityModelLoader loader) {
        super(context);
        this.skeletonModel = new BipedEntityModel<>(loader.getModelPart(EntityModelLayers.SKELETON));
        this.villagerModel = new VillagerResemblingModel<>(loader.getModelPart(EntityModelLayers.VILLAGER));
    }


    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, PlayerEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {

        if (RegisteredComponents.MORIS.get(entity).getRotlevel()>0.4F) {
            matrices.push();
            VertexConsumer consumer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(SKELETON_TEXTURE));

            skeletonModel.rightArm.copyTransform(getContextModel().rightArm);
            skeletonModel.rightArm.yScale = getContextModel().rightArm.yScale - .01f;
            skeletonModel.rightArm.xScale = getContextModel().rightArm.xScale - .01f;
            skeletonModel.rightArm.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

            skeletonModel.leftArm.copyTransform(getContextModel().leftArm);
            skeletonModel.leftArm.yScale = getContextModel().leftArm.yScale - .01f;
            skeletonModel.leftArm.xScale = getContextModel().leftArm.xScale - .01f;
            skeletonModel.leftArm.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

            skeletonModel.leftLeg.copyTransform(getContextModel().leftLeg);
            skeletonModel.leftLeg.yScale = getContextModel().leftLeg.yScale - .01f;
            skeletonModel.leftLeg.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

            skeletonModel.rightLeg.copyTransform(getContextModel().rightLeg);
            skeletonModel.rightLeg.yScale = getContextModel().rightLeg.yScale - .01f;
            skeletonModel.rightLeg.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

//        skeletonModel.head.scale(new Vector3f(0.9f,0.9f,0.9f));  ///   BIG HEAD
            skeletonModel.head.copyTransform(getContextModel().head);
            skeletonModel.head.scale(new Vector3f(-.1f, -.1f, -.1f));
            skeletonModel.head.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

            ///  Weird Ribcage Player bug that looks cool
//        getContextModel().body.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);
//        getContextModel().body = skeletonModel.body;

            skeletonModel.body.copyTransform(getContextModel().body);
            skeletonModel.body.scale(new Vector3f(-.1f, -.1f, -.1f));
            skeletonModel.body.render(matrices, consumer, light, OverlayTexture.DEFAULT_UV);

            matrices.pop();
        }
        /// If you would like the villager hat on you, decomment this section.
//        matrices.push();
//
//        VertexConsumer consumer1 = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(FARMER_HAT));
//        villagerModel.hat.copyTransform(getContextModel().head);
//        villagerModel.hat.render(matrices, consumer1, light, OverlayTexture.DEFAULT_UV);
//
//        matrices.pop();
    }
}
