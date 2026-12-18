package net.maksaidev.zeroinput.mixin;

import net.maksaidev.zeroinput.ZeroInputConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LivingEntity.class})
public abstract class LivingEntityMixin {
    @Shadow
    private int jumpingCooldown;

    @Inject(method={"tickMovement"}, at={@At(value="HEAD")})
    private void maksazeroinput$removeJumpDelay(CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.zeroJumpDelay && ((Object) this) instanceof ClientPlayerEntity) {
            this.jumpingCooldown = 0;
        }
    }
}

