package marchack.rottenplayer.mixin;

import marchack.rottenplayer.Rottenplayer;
import marchack.rottenplayer.components.initializers.RegisteredComponents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {

    @Inject(method = "tick", at = @At("TAIL"))
    private void rottenplayer$tick(CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

        if (RegisteredComponents.WORLD.get(player.getWorld()).isBurnInDaylight()) {
            float j = RegisteredComponents.MORIS.get(player).getRotlevel();
            if (player.isAlive() && isAffectedByDaylight(player) && j>0.71F) {
                ItemStack stack = player.getEquippedStack(EquipmentSlot.HEAD);
                if (stack.isEmpty()) {
                    player.setOnFireFor(8);
                }
            }
        }

        if (RegisteredComponents.WORLD.get(player.getWorld()).isWaterBreathing()) {
            float j = RegisteredComponents.MORIS.get(player).getRotlevel();
            if (player.isSubmergedInWater() && j>0.71F) {
                player.setAir(player.getMaxAir());
            }
        }
    }

    @Inject(method = "onDeath", at = @At("TAIL"))
    private void rottenplayer$onDeath(DamageSource damageSource, CallbackInfo ci) {
        ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;
        if (!player.getWorld().isClient()) {
            int i = RegisteredComponents.MORIS.get(player).getRotpoints();
            float j = RegisteredComponents.MORIS.get(player).getRotlevel();

            if (j <= 1.0F) {
                RegisteredComponents.MORIS.get(player).setRotlevel(j + 0.05F);
            }
        }
    }

    @Unique
    protected boolean isAffectedByDaylight(ServerPlayerEntity player) {
        if (player.getWorld().isDay() && !player.getWorld().isClient) {
            float f = player.getBrightnessAtEyes();
            BlockPos blockPos = BlockPos.ofFloored(player.getX(), player.getEyeY(), player.getZ());
            boolean bl = player.isWet() || player.inPowderSnow || player.wasInPowderSnow;
            if (f > 0.5F && player.getWorld().random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F && !bl && player.getWorld().isSkyVisible(blockPos)) {
                return true;
            }
        }

        return false;
    }
}
