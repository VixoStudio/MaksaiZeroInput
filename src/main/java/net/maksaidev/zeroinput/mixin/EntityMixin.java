package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.entity.Entity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Entity.class})
public abstract class EntityMixin {
    @Inject(method={"changeLookDirection(DD)V"}, at={@At(value="TAIL")})
    private void maksazeroinput$lockLocalPlayerRotationLerp(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
        Entity class_12972;
        if (ZeroInputConfig.enabled && ZeroInputConfig.instantCameraAndFov && (class_12972 = (Entity)(Object) this) instanceof ClientPlayerEntity) {
            ClientPlayerEntity player = (ClientPlayerEntity)class_12972;
            ZeroLatencyManager.syncPlayerPrevRotation(player);
        }
    }
}

