package io.github.rektroth.whiteout.mixin.breakingpermablocks;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.rektroth.whiteout.accessors.CaptureTreeGenerationAccessor;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.GrowPlantDispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Plant growing dispenser behavior modifications to prevent breaking permanent blocks.
 */
@Mixin(GrowPlantDispenseBehavior.class)
public class GrowPlantDispenseBehaviorMixin {
	/**
	 * Captures tree generation on use of bone meal by a dispenser.
	 * @param source    boilerplate
	 * @param dispensed boilerplate
	 * @param cir       boilerplate
	 * @param level     The world the dispenser is in.
	 */
	@Inject(
		at = @At(
			target = "Lnet/minecraft/world/item/BoneMealItem;growCrop(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Z",
			value = "INVOKE"
		),
		method = "execute"
	)
	private static void captureTreeGeneration(
		BlockSource source,
		ItemStack dispensed,
		CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir,
		@Local(name = "level") ServerLevel level
	) {
		((CaptureTreeGenerationAccessor)level).whiteout$setCaptureTreeGeneration(true);
	}

	/**
	 * Un-captures tree generation on use of bone meal by a dispenser.
	 * @param source    boilerplate
	 * @param dispensed boilerplate
	 * @param cir       boilerplate
	 * @param level     The world the dispenser is in.
	 */
	@Inject(at = @At("RETURN"), method = "execute")
	private static void uncaptureTreeGeneration(
		BlockSource source,
		ItemStack dispensed,
		CallbackInfoReturnable<DispenseBehavior.DispenseResult> cir,
		@Local(name = "level") ServerLevel level
	) {
		((CaptureTreeGenerationAccessor)level).whiteout$setCaptureTreeGeneration(false);
	}
}
