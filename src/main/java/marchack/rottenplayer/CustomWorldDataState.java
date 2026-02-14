package marchack.rottenplayer;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

public class CustomWorldDataState extends PersistentState {

    int minimumRottingValue = 2;

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putFloat("minimumRottingValue",this.minimumRottingValue);
        return nbt;
    }
}
