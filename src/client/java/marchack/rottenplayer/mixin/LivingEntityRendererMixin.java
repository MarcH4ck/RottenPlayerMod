package marchack.rottenplayer.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import marchack.rottenplayer.client.RottenplayerClient;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import static net.minecraft.client.render.entity.LivingEntityRenderer.getOverlay;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> {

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

    @Shadow
    protected M model;

    @Shadow protected abstract float getAnimationCounter(T entity, float tickDelta);

    @Shadow protected abstract boolean isVisible(T entity);

    @Shadow protected abstract @Nullable RenderLayer getRenderLayer(T entity, boolean showBody, boolean translucent, boolean showOutline);

    protected LivingEntityRendererMixin(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @WrapOperation(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
    at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/entity/model/EntityModel;render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumer;IIFFFF)V"))
    private void rottenplayer$onRender(EntityModel instance, MatrixStack matrices, VertexConsumer vertices,
                                       int light, int overlay, float red, float green, float blue, float alpha, Operation<Void> original,
                                       T livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl = this.isVisible(livingEntity);
        boolean bl2 = !bl && !livingEntity.isInvisibleTo(minecraftClient.player);
        boolean bl3 = minecraftClient.hasOutline(livingEntity);
        RenderLayer renderLayer = this.getRenderLayer(livingEntity, bl, bl2, bl3);
        if (renderLayer != null) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
            int p = getOverlay(livingEntity, this.getAnimationCounter(livingEntity, g));
            if (livingEntity instanceof PlayerEntity) {
                if (RegisteredComponents.MORIS.get(livingEntity).getRotpoints() > 0) { ///  Where the problem starts
                    Identifier identifier = getTexture(livingEntity);
                    VertexConsumer vertexConsumer2 = vertexConsumerProvider.getBuffer(MODIFIED_ALPHA);
                    original.call(instance, matrixStack, vertexConsumer2, i, p, 1.0F, 1.0F, 1.0F, RegisteredComponents.MORIS.get(livingEntity).getRotlevel());
                    if (vertexConsumerProvider instanceof VertexConsumerProvider.Immediate immediate) { ///  For Immediately Fast
                        immediate.draw(MODIFIED_ALPHA);
                    }
                    VertexConsumer vertexConsumer3 = vertexConsumerProvider.getBuffer(RenderLayer.getEntityDecal(identifier));
                    original.call(instance, matrixStack, vertexConsumer3, i, p, 1.0F, 1.0F, 1.0F, 1.0F);
                } else {
                    original.call(instance, matrixStack, vertexConsumer, i, p, 1.0F, 1.0F, 1.0F, bl2 ? 0.15F : 1.0F);
                }
            } else {
                original.call(instance, matrixStack, vertexConsumer, i, p, 1.0F, 1.0F, 1.0F, bl2 ? 0.15F : 1.0F);
            }
        }
    }
}
