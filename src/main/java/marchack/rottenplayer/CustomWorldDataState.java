package marchack.rottenplayer;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.PersistentState;

@Deprecated
public abstract class CustomWorldDataState extends PersistentState {

    int minimumRottingValue = 2;


    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putFloat("minimumRottingValue",this.minimumRottingValue);
        return nbt;
    }
}
