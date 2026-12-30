package no.schemplace.mixin;

import net.minecraft.client.Minecraft;
import no.schemplace.Placer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class MinecraftMixin {
    @Shadow private int rightClickDelay;

    @Inject(method = "startUseItem", at = @At("HEAD"), cancellable = true)
    private void schemplace$use(CallbackInfo ci) {
        if (Placer.handleUse((Minecraft) (Object) this)) {
            rightClickDelay = 4;
            ci.cancel();
        }
    }
}
