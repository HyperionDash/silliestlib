package net.hyper.silliestlib.mixin.tickDelay;

import net.hyper.silliestlib.utils.delay.ClientTickDelayScheduler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "setLevel", at = @At("TAIL"))
    public void silliestLib$joinWorld(ClientLevel level, CallbackInfo ci) {
        ClientTickDelayScheduler.run = true;
    }
}
