package io.github.rektroth.whiteout.mixin.mc306582;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Server game packet listener implementation modifications for MC-306582 patch.
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerImplMixin {
    /**
     * Skips sending the build limit message when interacting with ghost blocks.
     * @param instance  boilerplate
     * @param isTooHigh boilerplate
     * @param limit     boilerplate
     */
    @Redirect(
        at = @At(
            ordinal = 5,
            target = "Lnet/minecraft/server/level/ServerPlayer;sendBuildLimitMessage(ZI)V",
            value = "INVOKE"),
        method = "handleUseItemOn")
    private void dontSendBuildLimitMessage(ServerPlayer instance, boolean isTooHigh, int limit) {
        // do nothing
    }
}
