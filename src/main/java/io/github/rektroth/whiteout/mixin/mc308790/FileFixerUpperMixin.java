package io.github.rektroth.whiteout.mixin.mc308790;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.filefix.FileFixerUpper;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.io.IOException;

/**
 * File fixer-upper modifications for MC-308790 patch.
 */
@Mixin(FileFixerUpper.class)
public abstract class FileFixerUpperMixin {
    /**
     * Logs the warning message for failure to delete with the corrected IO exception.
     * @param instance  The logger.
     * @param msg       The message.
     * @param movesFile The moves file.
     * @param e         boilerplate
     * @param e2        The corrected IO exception.
     */
    @Redirect(
        at = @At(
            target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V",
            value = "INVOKE:FIRST"),
        method = "swapInFixedWorld")
    private static void warnDeleteFailureWithCorrectedException(
        Logger instance,
        String msg,
        Object movesFile,
        Object e,
        @Local(name = "e2") IOException e2
    ) {
        instance.warn(msg, movesFile, e2);
    }

    /* *
     * Logs the warning message for failure to delete the outdated world with the corrected exception.
     * @param instance The logger.
     * @param msg      The message.
     * @param e        boilerplate
     * @param e2       The corrected exception.
     */
    /* Loom appears to be having trouble finding the method that needs redirected.
     * In the decompiled source, it appears as though it's referencing a nonexistent variable?
     * Normally this would cause a compile error, so I'd think this is a problem with Loom?
     * Idk. I'll check this later.
     *
    @Redirect(
        at = @At(
            ordinal = 2,
            target = "Lorg/slf4j/Logger;warn(Ljava/lang/String;Ljava/lang/Throwable;)V",
            value = "INVOKE"),
        method = "swapInFixedWorld")
    private static void warnDeleteOutdatedWorldFailureWithCorrectedException(
        Logger instance,
        String msg,
        Throwable e,
        @Local(name = "e2") Exception e2
    ) {
        instance.warn(msg, e2);
    }
     */
}
