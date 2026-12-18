package net.maksaidev.zeroinput.mixin;

import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelOption;
import net.maksaidev.zeroinput.ZeroInputConfig;
import net.minecraft.network.ClientConnection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientConnection.class})
public abstract class ClientConnectionMixin {
    @Shadow
    private Channel channel;

    @Inject(method={"channelActive(Lio/netty/channel/ChannelHandlerContext;)V"}, at={@At(value="TAIL")})
    private void maksazeroinput$enforceTcpNoDelay(ChannelHandlerContext ctx, CallbackInfo ci) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.tcpNoDelay && this.channel != null) {
            try {
                this.channel.config().setOption(ChannelOption.TCP_NODELAY, Boolean.TRUE);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }
}

