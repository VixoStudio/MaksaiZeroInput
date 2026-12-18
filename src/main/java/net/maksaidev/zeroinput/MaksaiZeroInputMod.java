package net.maksaidev.zeroinput;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.maksaidev.zeroinput.ZeroInputConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MaksaiZeroInputMod
implements ClientModInitializer {
    public static final String MOD_ID = "maksazeroinput";
    public static final Logger LOGGER = LoggerFactory.getLogger((String)"MaksaiZeroInput");
    public static boolean sodiumLoaded = false;

    public void onInitializeClient() {
        ZeroInputConfig.load();
        sodiumLoaded = FabricLoader.getInstance().isModLoaded("sodium");
        if (sodiumLoaded) {
            MaksaiZeroInputMod.tuneSodiumRenderAheadLimit();
        }
        LOGGER.info("[MaksaiZeroInput 1.21.11] Activated! RawInput={}, SubFrameFlush={}, PreAttackRaycast={}, SnapTapSOCD={}, ZeroJumpDelay={}", new Object[]{ZeroInputConfig.rawMouseInput, ZeroInputConfig.subFramePolling, ZeroInputConfig.preAttackRaycast, ZeroInputConfig.snapTapSocd, ZeroInputConfig.zeroJumpDelay});
    }

    public static void tuneSodiumRenderAheadLimit() {
        if (sodiumLoaded) {
            try {
                Field cpuRenderAheadLimit;
                int current;
                Field advanced;
                Object adv;
                Class<?> sodiumMod = Class.forName("net.caffeinemc.mods.sodium.client.SodiumClientMod");
                Method options = sodiumMod.getDeclaredMethod("options", new Class[0]);
                Object opts = options.invoke(null, new Object[0]);
                if (opts != null && (adv = (advanced = opts.getClass().getField("advanced")).get(opts)) != null && ((current = (cpuRenderAheadLimit = adv.getClass().getField("cpuRenderAheadLimit")).getInt(adv)) == 0 || current > 2)) {
                    cpuRenderAheadLimit.setInt(adv, 1);
                    LOGGER.info("[MaksaiZeroInput] Set Sodium cpuRenderAheadLimit -> 1 (Full FPS + Low Latency)");
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }
}

