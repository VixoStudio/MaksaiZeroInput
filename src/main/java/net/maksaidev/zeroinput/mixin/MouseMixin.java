package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.client.util.Window;
import net.minecraft.client.input.MouseInput;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.util.math.Smoother;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Mouse.class})
public abstract class MouseMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    @Final
    private Smoother cursorXSmoother;
    @Shadow
    @Final
    private Smoother cursorYSmoother;
    @Shadow
    private double cursorDeltaX;
    @Shadow
    private double cursorDeltaY;

    @Shadow
    protected abstract void onCursorPos(long var1, double var3, double var5);

    @Shadow
    protected abstract void onMouseButton(long var1, MouseInput var3, int var4);

    @Shadow
    protected abstract void onMouseScroll(long var1, double var3, double var5);

    @Inject(method={"setup"}, at={@At(value="TAIL")})
    private void maksazeroinput$onSetup(Window window, CallbackInfo ci) {
        ZeroLatencyManager.enableRawMouseMotion(window.getHandle());
    }

    @Inject(method={"lockCursor"}, at={@At(value="TAIL")})
    private void maksazeroinput$onLockCursor(CallbackInfo ci) {
        if (this.client != null && this.client.getWindow() != null) {
            ZeroLatencyManager.enableRawMouseMotion(this.client.getWindow().getHandle());
        }
    }

    @Inject(method={"method_22688(JDD)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void maksazeroinput$directCursorPos(long window, double x, double y, CallbackInfo ci) {
        if (ZeroInputConfig.enabled && this.client != null && this.client.isOnThread()) {
            this.onCursorPos(window, x, y);
            ci.cancel();
        }
    }

    @Inject(method={"method_22685(JDD)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void maksazeroinput$directMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (ZeroInputConfig.enabled && this.client != null && this.client.isOnThread()) {
            this.onMouseScroll(window, horizontal, vertical);
            ci.cancel();
        }
    }

    @Inject(method={"method_22684(JIII)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void maksazeroinput$directMouseButton(long window, int button, int action, int modifiers, CallbackInfo ci) {
        if (ZeroInputConfig.enabled && this.client != null && this.client.isOnThread()) {
            this.onMouseButton(window, new MouseInput(button, modifiers), action);
            ci.cancel();
        }
    }

    @Inject(method={"updateMouse(D)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void maksazeroinput$onUpdateMouse(double timeDelta, CallbackInfo ci) {
        if (this.cursorDeltaX != 0.0 || this.cursorDeltaY != 0.0) {
            ZeroLatencyManager.mouseMovedSinceRaycast = true;
        } else if (ZeroInputConfig.enabled && (this.client == null || this.client.options == null || !this.client.options.smoothCameraEnabled)) {
            this.cursorXSmoother.clear();
            this.cursorYSmoother.clear();
            ci.cancel();
        }
    }
}

