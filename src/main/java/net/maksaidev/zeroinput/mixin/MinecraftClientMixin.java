package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MinecraftClient.class}, priority=1100)
public abstract class MinecraftClientMixin {
    @Shadow
    protected int attackCooldown;

    @Inject(method={"render(Z)V"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreRender(boolean tick, CallbackInfo ci) {
        ZeroLatencyManager.onPreFrameRender((MinecraftClient)(Object) this);
    }

    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreTick(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.zeroAttackPenalty) {
            this.attackCooldown = 0;
        }
        ZeroLatencyManager.pollAndFlushMouse((MinecraftClient)(Object) this);
    }

    @Inject(method={"handleInputEvents"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreHandleInputEvents(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.zeroAttackPenalty) {
            this.attackCooldown = 0;
        }
        ZeroLatencyManager.flushMouseDeltas((MinecraftClient)(Object) this);
    }

    @Inject(method={"doAttack"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreDoAttack(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.zeroAttackPenalty) {
            this.attackCooldown = 0;
        }
        ZeroLatencyManager.refreshRaycastForAction((MinecraftClient)(Object) this);
    }

    @Inject(method={"doAttack"}, at={@At(value="TAIL")})
    private void maksazeroinput$onPostDoAttack(CallbackInfoReturnable<Boolean> cir) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.zeroAttackPenalty) {
            this.attackCooldown = 0;
        }
    }

    @Inject(method={"doItemUse"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreDoItemUse(CallbackInfo ci) {
        ZeroLatencyManager.refreshRaycastForAction((MinecraftClient)(Object) this);
    }
}

