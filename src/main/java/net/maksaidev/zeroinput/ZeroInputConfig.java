package net.maksaidev.zeroinput;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.maksaidev.zeroinput.MaksaiZeroInputMod;

public final class ZeroInputConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("maksazeroinput.json");
    public static boolean enabled = true;
    public static boolean rawMouseInput = true;
    public static boolean subFramePolling = true;
    public static boolean preAttackRaycast = true;
    public static boolean snapTapSocd = true;
    public static boolean zeroJumpDelay = true;
    public static boolean zeroAttackPenalty = true;
    public static boolean instantCameraAndFov = true;
    public static boolean instantFov = false;
    public static boolean gpuLowLatencySync = false;
    public static boolean tcpNoDelay = true;

    private ZeroInputConfig() {
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH, new LinkOption[0])) {
            ZeroInputConfig.save();
        } else {
            try (BufferedReader reader = Files.newBufferedReader(CONFIG_PATH);){
                ConfigData data = (ConfigData)GSON.fromJson((Reader)reader, ConfigData.class);
                if (data != null) {
                    enabled = data.enabled;
                    rawMouseInput = data.rawMouseInput;
                    subFramePolling = data.subFramePolling;
                    preAttackRaycast = data.preAttackRaycast;
                    snapTapSocd = data.snapTapSocd;
                    zeroJumpDelay = data.zeroJumpDelay;
                    zeroAttackPenalty = data.zeroAttackPenalty;
                    instantCameraAndFov = data.instantCameraAndFov;
                    instantFov = data.instantFov;
                    gpuLowLatencySync = false;
                    tcpNoDelay = data.tcpNoDelay;
                }
            }
            catch (Exception e) {
                MaksaiZeroInputMod.LOGGER.warn("[MaksaiZeroInput] Failed to load config, using defaults", (Throwable)e);
            }
        }
    }

    public static void save() {
        try {
            ConfigData data = new ConfigData();
            data.enabled = enabled;
            data.rawMouseInput = rawMouseInput;
            data.subFramePolling = subFramePolling;
            data.preAttackRaycast = preAttackRaycast;
            data.snapTapSocd = snapTapSocd;
            data.zeroJumpDelay = zeroJumpDelay;
            data.zeroAttackPenalty = zeroAttackPenalty;
            data.instantCameraAndFov = instantCameraAndFov;
            data.instantFov = instantFov;
            data.gpuLowLatencySync = gpuLowLatencySync;
            data.tcpNoDelay = tcpNoDelay;
            try (BufferedWriter writer = Files.newBufferedWriter(CONFIG_PATH, new OpenOption[0]);){
                GSON.toJson((Object)data, (Appendable)writer);
            }
        }
        catch (IOException e) {
            MaksaiZeroInputMod.LOGGER.warn("[MaksaiZeroInput] Failed to save config", (Throwable)e);
        }
    }

    private static class ConfigData {
        boolean enabled = true;
        boolean rawMouseInput = true;
        boolean subFramePolling = true;
        boolean preAttackRaycast = true;
        boolean snapTapSocd = true;
        boolean zeroJumpDelay = true;
        boolean zeroAttackPenalty = true;
        boolean instantCameraAndFov = true;
        boolean instantFov = false;
        boolean gpuLowLatencySync = false;
        boolean tcpNoDelay = true;

        private ConfigData() {
        }
    }
}

