package marchack.rottenplayer.components;

import net.minecraft.registry.RegistryWrapper;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

public class PlayerDataComponent implements AutoSyncedComponent, ServerTickingComponent, ClientTickingComponent {
    private final PlayerEntity player;
    private int rotpoints;
    private float rotlevel;
    private boolean reboundActive;

    public float getRotlevel() {
        return this.rotlevel;
    }

    public int getRotpoints() {
        return this.rotpoints;
    }

    public void setRotlevel(float rotlevel) {
        this.rotlevel = rotlevel;
        RegisteredComponents.MORIS.sync(this.player);
    }

    public void setRotpoints(int rotpoints) {
        this.rotpoints = rotpoints;
        RegisteredComponents.MORIS.sync(this.player);
    }

    public PlayerDataComponent(PlayerEntity player) {
        this.player = player;
        this.rotlevel = 0.4F;
        this.rotpoints = 0;
        this.reboundActive = false;
    }

    @Override
    public void readFromNbt(NbtCompound nbtCompound, RegistryWrapper.WrapperLookup registryLookup) {
        this.rotlevel = nbtCompound.getFloat("rotlevel");
        this.rotpoints = nbtCompound.getInt("rotpoints");
        this.reboundActive = nbtCompound.getBoolean("reboundActive");
    }

    @Override
    public void writeToNbt(NbtCompound nbtCompound, RegistryWrapper.WrapperLookup registryLookup) {
        nbtCompound.putFloat("rotlevel",this.rotlevel);
        nbtCompound.putInt("rotpoints",this.rotpoints);
        if (!this.player.getWorld().isClient()) {
            nbtCompound.putBoolean("reboundActive", this.reboundActive);
        }
    }

    public boolean isReboundActive() {
        return this.reboundActive;
    }

    public void setReboundActive(boolean reboundActive) {
        this.reboundActive = reboundActive;
        RegisteredComponents.MORIS.sync(this.player);
    }

    @Override
    public void serverTick() {
        if (this.reboundActive) {
//            this.player.sendMessage(Text.of(String.valueOf(this.rotlevel)));
            float lerpSpeed = 0.05F;
            this.rotlevel += (0.4F - this.rotlevel) * lerpSpeed;
            if (this.rotlevel <= 0.405F) {
                this.rotlevel = 0.4F;
                this.rotpoints = 0;
                this.reboundActive = false;
                RegisteredComponents.MORIS.sync(this.player); // Sync always on server. Never client (cuz else It won't work)
            }
        }
    }

    @Override
    public void clientTick() {
        if (this.reboundActive) {
//            this.player.sendMessage(Text.of(String.valueOf(this.rotlevel)));
            float lerpSpeed = 0.05F;
            this.rotlevel += (0.4F - this.rotlevel) * lerpSpeed;
            if (this.rotlevel <= 0.405F) {
                this.rotlevel = 0.4F;
                this.rotpoints = 0;
                this.reboundActive = false;
            }
        }
    }
}