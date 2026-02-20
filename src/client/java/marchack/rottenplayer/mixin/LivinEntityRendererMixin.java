package marchack.rottenplayer.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.client.RottenplayerClient;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.Function;

import static net.minecraft.client.render.entity.LivingEntityRenderer.getOverlay;
import static net.minecraft.client.render.entity.LivingEntityRenderer.shouldFlipUpsideDown;

@Mixin(LivingEntityRenderer.class)
public abstract class LivinEntityRendererMixin<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> {

    @Shadow
    protected M model;
    @Final
    @Shadow
    protected List<FeatureRenderer<T, M>> features;
    @Shadow
    protected abstract float getHandSwingProgress(T entity, float tickDelta);
    @Shadow
    protected abstract float getAnimationProgress(T entity, float tickDelta);
    @Shadow
    protected abstract float getAnimationCounter(T entity, float tickDelta);
    @Shadow
    protected abstract void setupTransforms(T entity, MatrixStack matrices, float animationProgress, float bodyYaw, float tickDelta, float scale);
    @Shadow
    protected abstract void scale(T entity, MatrixStack matrices, float amount);
    @Shadow
    protected abstract boolean isVisible(T entity);
    @Shadow
    protected abstract RenderLayer getRenderLayer(T entity, boolean showBody, boolean translucent, boolean showOutline);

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
                    .texture(RenderPhase.NO_TEXTURE)
                    .build(true)
    );

    protected LivinEntityRendererMixin(EntityRendererFactory.Context ctx) {
        super(ctx);
    }

    @Inject(method = "render(Lnet/minecraft/entity/LivingEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), cancellable = true)
    private void rottenplayer$OnRender(T livingEntity, float f, float g, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int i, CallbackInfo ci) {
        ci.cancel();
        matrixStack.push();
        this.model.handSwingProgress = this.getHandSwingProgress(livingEntity, g);
        this.model.riding = livingEntity.hasVehicle();
        this.model.child = livingEntity.isBaby();
        float h = MathHelper.lerpAngleDegrees(g, livingEntity.prevBodyYaw, livingEntity.bodyYaw);
        float j = MathHelper.lerpAngleDegrees(g, livingEntity.prevHeadYaw, livingEntity.headYaw);
        float k = j - h;
        if (livingEntity.hasVehicle() && livingEntity.getVehicle() instanceof LivingEntity livingEntity2) {
            h = MathHelper.lerpAngleDegrees(g, livingEntity2.prevBodyYaw, livingEntity2.bodyYaw);
            k = j - h;
            float l = MathHelper.wrapDegrees(k);
            if (l < -85.0F) {
                l = -85.0F;
            }

            if (l >= 85.0F) {
                l = 85.0F;
            }

            h = j - l;
            if (l * l > 2500.0F) {
                h += l * 0.2F;
            }

            k = j - h;
        }

        float m = MathHelper.lerp(g, livingEntity.prevPitch, livingEntity.getPitch());
        if (shouldFlipUpsideDown(livingEntity)) {
            m *= -1.0F;
            k *= -1.0F;
        }

        k = MathHelper.wrapDegrees(k);
        if (livingEntity.isInPose(EntityPose.SLEEPING)) {
            Direction direction = livingEntity.getSleepingDirection();
            if (direction != null) {
                float n = livingEntity.getEyeHeight(EntityPose.STANDING) - 0.1F;
                matrixStack.translate((float)(-direction.getOffsetX()) * n, 0.0F, (float)(-direction.getOffsetZ()) * n);
            }
        }

        float lx = livingEntity.getScale();
        matrixStack.scale(lx, lx, lx);
        float n = this.getAnimationProgress(livingEntity, g);
        this.setupTransforms(livingEntity, matrixStack, n, h, g, lx);
        matrixStack.scale(-1.0F, -1.0F, 1.0F);
        this.scale(livingEntity, matrixStack, g);
        matrixStack.translate(0.0F, -1.501F, 0.0F);
        float o = 0.0F;
        float p = 0.0F;
        if (!livingEntity.hasVehicle() && livingEntity.isAlive()) {
            o = livingEntity.limbAnimator.getSpeed(g);
            p = livingEntity.limbAnimator.getPos(g);
            if (livingEntity.isBaby()) {
                p *= 3.0F;
            }

            if (o > 1.0F) {
                o = 1.0F;
            }
        }

        this.model.animateModel(livingEntity, p, o, g);
        this.model.setAngles(livingEntity, p, o, n, k, m);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl = this.isVisible(livingEntity);
        boolean bl2 = !bl && !livingEntity.isInvisibleTo(minecraftClient.player);
        boolean bl3 = minecraftClient.hasOutline(livingEntity);
        RenderLayer renderLayer = this.getRenderLayer(livingEntity, bl, bl2, bl3);
        if (renderLayer != null) {
            VertexConsumer vertexConsumer = vertexConsumerProvider.getBuffer(renderLayer);
            int q = getOverlay(livingEntity, this.getAnimationCounter(livingEntity, g));
            if (livingEntity instanceof PlayerEntity) {
                if (RegisteredComponents.MORIS.get(livingEntity).getRotpoints() > 0) {
                    Identifier identifier = getTexture(livingEntity);
                    RenderSystem.setShaderTexture(0, identifier); // Setting Sample0 to Player skin texture removes the block atlas from the player skin.
                    VertexConsumer vertexConsumer2 = vertexConsumerProvider.getBuffer(MODIFIED_ALPHA);
                    int l = ColorHelper.Argb.withAlpha(MathHelper.floor(RegisteredComponents.MORIS.get(livingEntity).getRotlevel() * 255.0F), -1);
                    Rottenplayer.LOGGER.info(String.valueOf(l));
                    this.model.render(matrixStack, vertexConsumer2, i, q, l);
                    VertexConsumer vertexConsumer3 = vertexConsumerProvider.getBuffer(RenderLayer.getEntityDecal(identifier));
                    this.model.render(matrixStack, vertexConsumer3, i, q, -1);
                } else {
                    this.model.render(matrixStack, vertexConsumer, i, q, bl2 ? 654311423 : -1);
                }
            } else {
                this.model.render(matrixStack, vertexConsumer, i, q, bl2 ? 654311423 : -1);
            }
        }

        if (!livingEntity.isSpectator()) {
            for (FeatureRenderer<T, M> featureRenderer : this.features) {
                featureRenderer.render(matrixStack, vertexConsumerProvider, i, livingEntity, p, o, g, n, k, m);
            }
        }

        matrixStack.pop();
        super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
    }
}
