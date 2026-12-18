package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec2f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.input.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={KeyboardInput.class})
public abstract class KeyboardInputMixin
extends Input {
    @Inject(method={"tick"}, at={@At(value="HEAD")})
    private void maksazeroinput$onPreTick(CallbackInfo ci) {
        ZeroLatencyManager.flushMouseDeltas(MinecraftClient.getInstance());
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void maksazeroinput$onPostTick(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.snapTapSocd && this.playerInput != null) {
            boolean forward = this.playerInput.forward();
            boolean backward = this.playerInput.backward();
            boolean left = this.playerInput.left();
            boolean right = this.playerInput.right();
            boolean changed = false;
            if (forward && backward) {
                if (ZeroLatencyManager.isForwardPreferredOverBack()) {
                    backward = false;
                } else {
                    forward = false;
                }
                changed = true;
            }
            if (left && right) {
                if (ZeroLatencyManager.isLeftPreferredOverRight()) {
                    right = false;
                } else {
                    left = false;
                }
                changed = true;
            }
            if (changed) {
                this.playerInput = new PlayerInput(forward, backward, left, right, this.playerInput.jump(), this.playerInput.sneak(), this.playerInput.sprint());
                float f = KeyboardInputMixin.getMovementMultiplier(forward, backward);
                float g = KeyboardInputMixin.getMovementMultiplier(left, right);
                this.movementVector = new Vec2f(g, f).normalize();
            }
        }
    }

    private static float getMovementMultiplier(boolean positive, boolean negative) {
        if (positive == negative) {
            return 0.0f;
        }
        return positive ? 1.0f : -1.0f;
    }
}

