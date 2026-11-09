package marchack.rottenplayer.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.BrewingStandScreenHandler;
import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;

//@Debug(export = true)
//@Mixin(BrewingStandBlockEntity.class)
//public class BrewingStandScreenHandlerMixin {
//    @ModifyExpressionValue(
//            method = "isValid",
//            at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z")
//    )
//    private boolean isValid(boolean original) {
//
//    }
//}
