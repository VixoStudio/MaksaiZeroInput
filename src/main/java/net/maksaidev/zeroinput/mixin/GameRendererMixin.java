package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GameRenderer.class})
public abstract class GameRendererMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    private float fovMultiplier;
    @Shadow
    private float lastFovMultiplier;

    @Inject(method={"updateCrosshairTarget"}, at={@At(value="HEAD")})
    private void maksazeroinput$onUpdateTargetedEntity(float tickProgress, CallbackInfo ci) {
        ZeroLatencyManager.mouseMovedSinceRaycast = false;
    }

    @Inject(method={"renderWorld"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreRenderWorld(RenderTickCounter tickCounter, CallbackInfo ci) {
        ZeroLatencyManager.flushMouseDeltas(this.client);
    }

    @Inject(method={"updateFovMultiplier"}, at={@At(value="TAIL")})
    private void maksazeroinput$stabilizeFovMultiplier(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.instantFov) {
            float stabilized;
            float clamped = MathHelper.clamp((float)(2.0f * this.fovMultiplier - this.lastFovMultiplier), (float)0.1f, (float)1.5f);
            this.fovMultiplier = stabilized = ZeroLatencyManager.stabilizeFov(this.client, clamped);
            this.lastFovMultiplier = stabilized;
        }
    }
}

