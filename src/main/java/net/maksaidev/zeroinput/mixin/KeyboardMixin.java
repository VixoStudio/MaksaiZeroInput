package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.maksaidev.zeroinput.ZeroLatencyManager;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.Keyboard;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Keyboard.class})
public abstract class KeyboardMixin {
    @Shadow
    @Final
    private MinecraftClient client;

    @Shadow
    protected abstract void onKey(long var1, int var3, KeyInput var4);

    @Inject(method={"method_22676(JIIII)V"}, at={@At(value="HEAD")}, cancellable=true)
    private void maksazeroinput$directKeyCallback(long window, int key, int scancode, int action, int modifiers, CallbackInfo ci) {
        if (ZeroInputConfig.enabled && this.client != null && this.client.isOnThread()) {
            this.onKey(window, action, new KeyInput(key, scancode, modifiers));
            ci.cancel();
        }
    }

    @Inject(method={"onKey"}, at={@At(value="HEAD")})
    private void maksazeroinput$onKey(long window, int action, KeyInput input, CallbackInfo ci) {
        if (this.client != null && this.client.getWindow() != null && window == this.client.getWindow().getHandle()) {
            ZeroLatencyManager.onKeyEvent(this.client, input, action);
        }
    }
}

