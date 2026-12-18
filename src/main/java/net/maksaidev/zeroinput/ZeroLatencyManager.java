package net.maksaidev.zeroinput;

import com.mojang.blaze3d.systems.RenderSystem;
import net.maksaidev.zeroinput.MaksaiZeroInputMod;
import net.maksaidev.zeroinput.ZeroInputConfig;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.network.ClientPlayerEntity;
import org.lwjgl.glfw.GLFW;

public final class ZeroLatencyManager {
    private static boolean pollingGuard = false;
    private static boolean sodiumTuned = false;
    public static boolean mouseMovedSinceRaycast = false;
    private static long forwardPressTime = 0L;
    private static long backPressTime = 0L;
    private static long leftPressTime = 0L;
    private static long rightPressTime = 0L;
    private static int sprintGraceTicks = 0;
    private static float lastSprintFovTarget = 1.0f;
    private static boolean wasReloadOverlayActive = false;

    private ZeroLatencyManager() {
    }

    public static void pollAndFlushMouse(MinecraftClient client) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.subFramePolling && !pollingGuard && client != null && client.player != null && client.currentScreen == null && client.getOverlay() == null && client.mouse != null && client.mouse.isCursorLocked() && RenderSystem.isOnRenderThread()) {
            pollingGuard = true;
            try {
                GLFW.glfwPollEvents();
                if (client.player != null && client.currentScreen == null && client.mouse.isCursorLocked()) {
                    client.mouse.tick();
                    ZeroLatencyManager.syncPlayerPrevRotation(client.player);
                }
            }
            finally {
                pollingGuard = false;
            }
        }
    }

    public static void flushMouseDeltas(MinecraftClient client) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.subFramePolling && client != null && client.player != null && client.currentScreen == null && client.getOverlay() == null && client.mouse != null && client.mouse.isCursorLocked()) {
            client.mouse.tick();
            ZeroLatencyManager.syncPlayerPrevRotation(client.player);
        }
    }

    public static void refreshRaycastForAction(MinecraftClient client) {
        if (ZeroInputConfig.enabled && client != null) {
            ZeroLatencyManager.pollAndFlushMouse(client);
            if (ZeroInputConfig.preAttackRaycast && mouseMovedSinceRaycast && client.gameRenderer != null && client.player != null && client.world != null) {
                mouseMovedSinceRaycast = false;
                client.gameRenderer.updateCrosshairTarget(1.0f);
            }
        }
    }

    public static void syncPlayerPrevRotation(ClientPlayerEntity player) {
        if (player != null && ZeroInputConfig.enabled && ZeroInputConfig.instantCameraAndFov) {
            float yaw = player.getYaw();
            float pitch = player.getPitch();
            player.lastYaw = yaw;
            player.lastPitch = pitch;
            player.renderYaw = yaw;
            player.lastRenderYaw = yaw;
            player.renderPitch = pitch;
            player.lastRenderPitch = pitch;
        }
    }

    public static void onPreFrameRender(MinecraftClient client) {
        if (!sodiumTuned && MaksaiZeroInputMod.sodiumLoaded) {
            sodiumTuned = true;
            MaksaiZeroInputMod.tuneSodiumRenderAheadLimit();
        }
        if (client != null) {
            boolean overlayActive;
            boolean bl = overlayActive = client.getOverlay() != null;
            if (wasReloadOverlayActive && !overlayActive) {
                wasReloadOverlayActive = false;
                if (MaksaiZeroInputMod.sodiumLoaded) {
                    MaksaiZeroInputMod.tuneSodiumRenderAheadLimit();
                }
                if (client.getWindow() != null) {
                    ZeroLatencyManager.enableRawMouseMotion(client.getWindow().getHandle());
                }
            } else if (overlayActive) {
                wasReloadOverlayActive = true;
            }
        }
    }

    public static void enableRawMouseMotion(long handle) {
        if (handle != 0L && ZeroInputConfig.enabled && ZeroInputConfig.rawMouseInput && GLFW.glfwRawMouseMotionSupported()) {
            GLFW.glfwSetInputMode((long)handle, (int)208901, (int)1);
        }
    }

    public static void onKeyEvent(MinecraftClient client, KeyInput input, int action) {
        if (client != null) {
            if (action == 1 && input.key() == 297 && client.currentScreen == null) {
                ZeroInputConfig.enabled = !ZeroInputConfig.enabled;
                MaksaiZeroInputMod.tuneSodiumRenderAheadLimit();
                ZeroInputConfig.save();
                if (client.player != null) {
                    String msg = ZeroInputConfig.enabled ? "\u00a7a\u00a7l[MaksaiZeroInput] \u00a7f\u0420\u0435\u0436\u0438\u043c \u00a7a0 \u0417\u0410\u0414\u0415\u0420\u0416\u041a\u0418 \u0412\u041a\u041b\u042e\u0427\u0415\u041d \u00a77(Late-Latch Mouse + Max FPS + SnapTap)" : "\u00a7c\u00a7l[MaksaiZeroInput] \u00a7f\u0420\u0435\u0436\u0438\u043c 0 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0438 \u00a7c\u0412\u042b\u041a\u041b\u042e\u0427\u0415\u041d \u00a77(\u0412\u0430\u043d\u0438\u043b\u044c\u043d\u044b\u0439 \u0432\u0432\u043e\u0434)";
                    client.player.sendMessage((Text)Text.literal((String)msg), true);
                }
            } else if (action == 1 && client.options != null) {
                GameOptions options = client.options;
                long now = System.nanoTime();
                if (ZeroLatencyManager.matchesKey(options.forwardKey, input)) {
                    forwardPressTime = now;
                } else if (ZeroLatencyManager.matchesKey(options.backKey, input)) {
                    backPressTime = now;
                } else if (ZeroLatencyManager.matchesKey(options.leftKey, input)) {
                    leftPressTime = now;
                } else if (ZeroLatencyManager.matchesKey(options.rightKey, input)) {
                    rightPressTime = now;
                }
            }
        }
    }

    private static boolean matchesKey(KeyBinding binding, KeyInput input) {
        return binding != null && binding.matchesKey(input);
    }

    public static boolean isForwardPreferredOverBack() {
        return forwardPressTime >= backPressTime;
    }

    public static boolean isLeftPreferredOverRight() {
        return leftPressTime >= rightPressTime;
    }

    public static float stabilizeFov(MinecraftClient client, float target) {
        if (ZeroInputConfig.enabled && ZeroInputConfig.instantCameraAndFov && client != null && client.player != null) {
            boolean sprintOrForwardKey;
            ClientPlayerEntity player = client.player;
            boolean forwardMovement = player.input != null && player.input.hasForwardMovement();
            boolean bl = sprintOrForwardKey = client.options != null && (client.options.sprintKey.isPressed() || client.options.forwardKey.isPressed());
            if (player.isSprinting() && target > 1.001f) {
                lastSprintFovTarget = target;
                sprintGraceTicks = 5;
                return target;
            }
            if (sprintGraceTicks > 0 && (forwardMovement || sprintOrForwardKey) && !player.isUsingItem()) {
                --sprintGraceTicks;
                return lastSprintFovTarget;
            }
            sprintGraceTicks = 0;
            return target;
        }
        return target;
    }
}

