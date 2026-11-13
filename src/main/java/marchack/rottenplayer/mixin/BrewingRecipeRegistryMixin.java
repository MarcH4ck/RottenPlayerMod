package marchack.rottenplayer.mixin;

import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.recipe.BrewingRecipeRegistry;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.List;

@Deprecated
@Mixin(BrewingRecipeRegistry.class)
public interface BrewingRecipeRegistryMixin {

//    @Accessor("")
//    List<BrewingRecipeRegistry.
//    @Invoker("registerItemRecipe")
//    static void rottenplayer$invokeRegisterPotionRecipe(Item input, Item ingredient, Item output){
//    }
}
