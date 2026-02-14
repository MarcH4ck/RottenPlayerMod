package marchack.rottenplayer.client;

import marchack.rottenplayer.CustomPlayerFeature;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;

public class RottenplayerClient implements ClientModInitializer {

    private static final Identifier NOISE_TEXTURE = new Identifier("rottenplayer","textures/noisesample.png");
    public static final Identifier SHADER_ID = new Identifier("rottenplayer", "decay");
    public static ShaderProgram decayShaderProgram;

    @Override
    public void onInitializeClient() {

        // Feature Renderer for Skeleton Model
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof PlayerEntityRenderer) {
                registrationHelper.register(new CustomPlayerFeature((FeatureRendererContext<PlayerEntity, PlayerEntityModel<PlayerEntity>>) entityRenderer, context.getModelLoader()));
            }
        });

        // Registering custom core shader for the decay effect
        CoreShaderRegistrationCallback.EVENT.register(context -> {
            context.register(SHADER_ID, VertexFormats.POSITION_COLOR_TEXTURE_LIGHT_NORMAL, shaderProgram -> {
                decayShaderProgram = shaderProgram;
                decayShaderProgram.addSampler("NoiseSampler", MinecraftClient.getInstance().getTextureManager().getTexture(NOISE_TEXTURE).getGlId());
            });
        });
    }
}
