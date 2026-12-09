package io.github.rektroth.whiteout.mixin.mc302446;

import com.google.common.math.IntMath;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.PlayerSpawnFinder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Player spawn finder modifications for MC-302446 patch.
 */
@Mixin(PlayerSpawnFinder.class)
public abstract class PlayerSpawnFinderMixin {
    @Final
    @Mutable
    @Shadow
    private static int ABSOLUTE_MAX_ATTEMPTS;

    @Final
    @Shadow
    private int coprime;

    @Final
    @Shadow
    private int offset;

    @Unique
    private int candidateArea;

    /**
     * Sets the candidate area.
     * @param level           boilerplate
     * @param spawnSuggestion boilerplate
     * @param radius          boilerplate
     * @param ci              boilerplate
     * @param squareSide      The square side.
     */
    @Inject(at = @At(target = "Ljava/lang/Math;min(JJ)J", value = "INVOKE"), method = "<init>")
    private void setCandidateArea(
        ServerLevel level,
        BlockPos spawnSuggestion,
        int radius,
        CallbackInfo ci,
        @Local(name = "squareSide") long squareSide
    ) {
        this.candidateArea = (int)Math.min(Integer.MAX_VALUE, squareSide * squareSide);
    }

    /**
     * Sets the candidate count using the absolute maximum attempts and candidate area
     * instead of 1024 and the square side.
     * @param a boilerplate
     * @param b boilerplate
     * @return A candidate count based on the candidate area.
     */
    @Redirect(at = @At(target = "Ljava/lang/Math;min(JJ)J", value = "INVOKE"), method = "<init>")
    private long setCandidateCount(long a, long b) {
        return Math.min(ABSOLUTE_MAX_ATTEMPTS, this.candidateArea);
    }

    /**
     * Sets the coprime using the candidate area instead of the candidate count.
     * @param possibleOrigins boilerplate
     * @return A coprime based on the candidate area.
     */
    @Redirect(
        at = @At(target = "Lnet/minecraft/server/level/PlayerSpawnFinder;getCoprime(I)I", value = "INVOKE"),
        method = "<init>")
    private int setCoprime(int possibleOrigins) {
        return getCoprime(this.candidateArea);
    }

    /**
     * Sets the offset using the candidate area instead of the candidate count.
     * @param instance The random source.
     * @param i        boilerplate
     * @return         An offset based on the candidate area.
     */
    @Redirect(at = @At(target = "Lnet/minecraft/util/RandomSource;nextInt(I)I", value = "INVOKE"), method = "<init>")
    private int setOffset(RandomSource instance, int i) {
        return instance.nextInt(this.candidateArea);
    }

    /**
     * Samples respawn candidates from the entire square.
     * @param value          boilerplate
     * @param candidateIndex The candidate index.
     * @return Respawn candidates from the entire square.
     */
    @ModifyVariable(at = @At("STORE"), method = "scheduleNext", name = "value")
    private int setValue(int value, @Local(name = "candidateIndex") int candidateIndex) {
        return (int)((this.offset + (long)this.coprime * candidateIndex) % this.candidateArea);
    }

    /**
     * @author Rektroth
     * @reason Paper's solution of sampling candidates from the entire square completely overwrites the entire method.
     */
    @Overwrite
    private static int getCoprime(final int possibleOrigins) {
        if (possibleOrigins <= 16) {
            return possibleOrigins - 1;
        }

        int coprime = 17;
        while (IntMath.gcd(coprime, possibleOrigins) != 1) {
            coprime++;
        }

        return coprime;
    }
}
