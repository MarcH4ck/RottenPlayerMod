package marchack.rottenplayer.components.initializers;

import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import dev.onyxstudios.cca.api.v3.world.WorldComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.world.WorldComponentInitializer;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.components.PlayerDataComponent;
import marchack.rottenplayer.components.WorldDataComponent;
import net.minecraft.util.Identifier;

public class RegisteredComponents implements EntityComponentInitializer, WorldComponentInitializer {

    public static final ComponentKey<PlayerDataComponent> MORIS = ComponentRegistry.getOrCreate(
            Identifier.of(Rottenplayer.MOD_ID,"moris"), PlayerDataComponent.class);

    public static final ComponentKey<WorldDataComponent> WORLD = ComponentRegistry.getOrCreate(
            Identifier.of(Rottenplayer.MOD_ID, "world"), WorldDataComponent.class);


    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.registerForPlayers(MORIS, PlayerDataComponent::new, RespawnCopyStrategy.ALWAYS_COPY);
    }

    @Override
    public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
        registry.register(WORLD, WorldDataComponent::new);
    }
}
