package io.github.rektroth.whiteout.mixin.mc17876;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Living entity modifications for MC-17876 patch.
 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Final
    @Mutable
    @Shadow
    private static EntityDataAccessor<Float> DATA_HEALTH_ID;

    /**
     * Sets the entity's health without a clamp at its maximum health.
     * @param instance The living entity.
     * @param health   The living entity's health.
     * @implNote The client still doesn't expect the extra health to be present and so doesn't display it,
     * but the health is there.
     */
    @Redirect(
        at = @At(target = "Lnet/minecraft/world/entity/LivingEntity;setHealth(F)V", value = "INVOKE"),
        method = "readAdditionalSaveData")
    private void setNotClampedHealth(LivingEntity instance, float health) {
        instance.getEntityData().set(DATA_HEALTH_ID, Math.max(health, 0.0F));
    }
}
