package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayerEntity.class})
public abstract class ClientPlayerEntityMixin {
    @Shadow
    @Final
    protected MinecraftClient client;

    @Inject(method={"tickMovement"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreTickMovement(CallbackInfo ci) {
        ZeroLatencyManager.flushMouseDeltas(this.client);
    }

    @Inject(method={"sendMovementPackets"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreSendMovementPackets(CallbackInfo ci) {
        ZeroLatencyManager.flushMouseDeltas(this.client);
    }
}

