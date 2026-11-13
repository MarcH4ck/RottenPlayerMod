package marchack.rottenplayer.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import marchack.rottenplayer.CustomPlayerFeature;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.client.RottenplayerClient;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.model.SkeletonEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import static net.minecraft.client.util.DefaultSkinHelper.getTexture;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {

    @Unique
    private static final RenderLayer MODIFIED_ALPHA =RenderLayer.of(
            "modified_alpha",
            VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL,
            VertexFormat.DrawMode.QUADS,
            256,
            false,
            true,
            RenderLayer.MultiPhaseParameters.builder()
                    .program(new RenderPhase.ShaderProgram(() -> RottenplayerClient.decayShaderProgram))
                    .lightmap(RenderPhase.ENABLE_LIGHTMAP)
                    .cull(RenderPhase.DISABLE_CULLING)
                    .build(true)
    );

    @WrapOperation(method = "renderArm",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/ModelPart;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;II)V"))
    private void rottenplayer$OnRenderArm(ModelPart instance, MatrixStack matrices, VertexConsumer vertices, int light, int overlay, Operation<Void> original,
                                          MatrixStack matrices_, VertexConsumerProvider vertexConsumers, int light_, AbstractClientPlayerEntity player, ModelPart arm, ModelPart sleeve)
    {
        if (RegisteredComponents.MORIS.get(player).getRotpoints() > 0) {
            Identifier identifier = player.getSkinTextures().texture();
//            VertexConsumer vertexConsumer4 = vertexConsumers.getBuffer(RenderLayer.getEndGateway()); /// Funny endgatewat hand texture
            RenderSystem.setShaderTexture(0, identifier); // Setting Sample0 to Player skin texture removes the block atlas from the player skin.
            VertexConsumer vertexConsumer2 = vertexConsumers.getBuffer(MODIFIED_ALPHA);
            int l = ColorHelper.Argb.withAlpha(MathHelper.floor(RegisteredComponents.MORIS.get(player).getRotlevel() * 255.0F), -1);
            if (instance == arm) {
                instance.render(matrices, vertexConsumer2, light, overlay, l);
            }
            if (instance == sleeve) {
                instance.render(matrices, vertexConsumer2, light, overlay, l);
            }
            VertexConsumer vertexConsumer3 = vertexConsumers.getBuffer(RenderLayer.getEntityDecal(identifier));
            if (instance == arm) {
                instance.render(matrices, vertexConsumer3, light, overlay, -1);
            }
            if (instance == sleeve) {
                instance.render(matrices, vertexConsumer3, light, overlay, -1);
            }

            matrices.push();
            boolean isRight = player.getMainArm() == Arm.RIGHT;
            ModelData modelData = new ModelData();
            ModelPartData modelPartData = modelData.getRoot();
            modelPartData.addChild(
                    "bone",
                    ModelPartBuilder.create().uv(40, 16).mirrored(!isRight).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 12.0F, 2.0F),
                    ModelTransform.NONE
            );
            ModelPart bone = TexturedModelData.of(modelData,64,32).createModel();
            bone.copyTransform(arm);

            VertexConsumer vertexConsumerBone = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CustomPlayerFeature.SKELETON_TEXTURE));
            bone.render(matrices, vertexConsumerBone, light, overlay);
            matrices.pop();

        } else {
            original.call(instance, matrices, vertices, light, overlay);
        }
    }
}
