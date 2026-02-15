package marchack.rottenplayer.mixin;

import com.mojang.authlib.GameProfile;
import marchack.rottenplayer.ModItems;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.HungerManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {


    @Shadow public abstract HungerManager getHungerManager();

    @Inject(method = "eatFood", at = @At("TAIL"))
    private void rottenplayer$onEatFood(World world, ItemStack stack, FoodComponent foodComponent, CallbackInfoReturnable<ItemStack> cir) {
//        this.getHungerManager().eat(foodComponent);
        if (!world.isClient()) {
            PlayerEntity player = (PlayerEntity) (Object) this;
            int i = RegisteredComponents.MORIS.get(player).getRotpoints();
            float j = RegisteredComponents.MORIS.get(player).getRotlevel();
            int z = RegisteredComponents.WORLD.get(world).getMinimumRotPointsValue();

            if (stack.isOf(Items.ROTTEN_FLESH)) {
                RegisteredComponents.MORIS.get(player).setReboundActive(false);
                RegisteredComponents.MORIS.get(player).setRotpoints(i + 1);
                if (j <= 1.0F && RegisteredComponents.MORIS.get(player).getRotpoints()%z == 0) {
                    world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SKELETON_CONVERTED_TO_STRAY, SoundCategory.PLAYERS, 0.5F, world.random.nextFloat() * 0.1F + 0.2F);
                    RegisteredComponents.MORIS.get(player).setRotlevel(j+0.05F);
                }
            }

            if (stack.isOf(ModItems.REBOUND_STEW)) {
                RegisteredComponents.MORIS.get(player).setReboundActive(true);
            }
        }
    }
}
