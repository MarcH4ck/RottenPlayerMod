package marchack.rottenplayer.mixin;

import marchack.rottenplayer.ModItems;
import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public abstract class PlayerEntityMixin {


    @Inject(method = "eatFood", at = @At("TAIL"))
    private void rottenplayer$onEatFood(World world, ItemStack stack, FoodComponent foodComponent, CallbackInfoReturnable<ItemStack> cir) {
//        Rottenplayer.LOGGER.info("Eated Food !!!!! FFFFFFFFFFFFFFFFFF");
        if (!world.isClient()) {
//            Rottenplayer.LOGGER.info("Eated BOOO !!!!! BBBBBBBBBBBBBBBBBBB");
            PlayerEntity player = (PlayerEntity) (Object) this;
            int i = RegisteredComponents.MORIS.get(player).getRotpoints();
            float j = RegisteredComponents.MORIS.get(player).getRotlevel();
            int z = RegisteredComponents.WORLD.get(world).getMinimumRotPointsValue();

            if (stack.isOf(ModItems.ROTTEN_STEW)) {
                if (i == 0) { RegisteredComponents.MORIS.get(player).setRotpoints(6); }
                if (j < 1F && i%z == 0) {
                    world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SKELETON_CONVERTED_TO_STRAY, SoundCategory.PLAYERS, 0.5F, world.random.nextFloat() * 0.1F + 0.2F);
                    if (j < 0.75F && j != 1F) {
                        RegisteredComponents.MORIS.get(player).setRotlevel(0.75F); // For the half dead look
                    } else {
                        RegisteredComponents.MORIS.get(player).setRotlevel(1F); // For the skeleton look
                    }
                }
            }

            if (stack.isOf(Items.ROTTEN_FLESH)) {
                RegisteredComponents.MORIS.get(player).setReboundActive(false);
                RegisteredComponents.MORIS.get(player).setRotpoints(i + 1);
                if (j <= 1.0F && RegisteredComponents.MORIS.get(player).getRotpoints()%z == 0) {
//                    Rottenplayer.LOGGER.info("Change VAlue");
                    world.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENTITY_SKELETON_CONVERTED_TO_STRAY, SoundCategory.PLAYERS, 0.5F, world.random.nextFloat() * 0.1F + 0.2F);
                    RegisteredComponents.MORIS.get(player).setRotlevel(j+0.05F);
                }
            }

            if (stack.isOf(ModItems.REBOUND_STEW)) {
//                Rottenplayer.LOGGER.info("REEEEEEEEEEEEREEEEEEEEEEEEEEE");
                RegisteredComponents.MORIS.get(player).setReboundActive(true);
            }
        }
    }
}
