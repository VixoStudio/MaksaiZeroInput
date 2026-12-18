package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Camera.class})
public abstract class CameraMixin {
    @Shadow
    private Entity focusedEntity;
    @Shadow
    private float cameraY;
    @Shadow
    private float lastCameraY;

    @Inject(method={"update"}, at={@At(value="HEAD")})
    private void maksazeroinput$lateLatchCameraUpdate(World area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickProgress, CallbackInfo ci) {
        ZeroLatencyManager.pollAndFlushMouse(MinecraftClient.getInstance());
    }

    @Inject(method={"updateEyeHeight"}, at={@At(value="TAIL")})
    private void maksazeroinput$crispSneakEyeHeight(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.instantCameraAndFov && this.focusedEntity != null) {
            float eyeHeight;
            this.cameraY = eyeHeight = this.focusedEntity.getStandingEyeHeight();
            this.lastCameraY = eyeHeight;
        }
    }
}

