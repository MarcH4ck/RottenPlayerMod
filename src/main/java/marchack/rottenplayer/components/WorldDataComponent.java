package marchack.rottenplayer.components;

import net.minecraft.registry.RegistryWrapper;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ClientTickingComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class WorldDataComponent implements ServerTickingComponent, AutoSyncedComponent, ClientTickingComponent {
    private final World world;
    private int minimumRotPointsValue;
    private boolean burnInDaylight;
    private boolean waterBreathing;

    public WorldDataComponent(World world) {
        this.world = world;
        this.minimumRotPointsValue = 2;
        this.burnInDaylight = true;
        this.waterBreathing = true;
    }

    public int getMinimumRotPointsValue() {
        return minimumRotPointsValue;
    }

    public void setMinimumRotPointsValue(int minimumRotPointsValue) {
        this.minimumRotPointsValue = minimumRotPointsValue;
    }

    public boolean isBurnInDaylight() {
        return burnInDaylight;
    }

    public void setBurnInDaylight(boolean burnInDaylight) {
        this.burnInDaylight = burnInDaylight;
    }

    public boolean isWaterBreathing() {
        return waterBreathing;
    }

    public void setWaterBreathing(boolean waterBreathing) {
        this.waterBreathing = waterBreathing;
    }

    @Override
    public void serverTick() {}

    @Override
    public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.minimumRotPointsValue = tag.getInt("minimumRotPointsValue");
        this.burnInDaylight = tag.getBoolean("burnInDaylight");
        this.waterBreathing = tag.getBoolean("waterBreathing");
    }

    @Override
    public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("minimumRotPointsValue", this.minimumRotPointsValue);
        tag.putBoolean("burnInDaylight", this.burnInDaylight);
        tag.putBoolean("waterBreathing", this.waterBreathing);
    }

    @Override
    public void clientTick() {}
}
