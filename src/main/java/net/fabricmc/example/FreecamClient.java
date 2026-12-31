package net.fabricmc.example;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class FreecamClient implements ClientModInitializer {
    public static boolean enabled = false;
    public static double x, y, z;

    private static final double SPEED = 0.6;
    private static KeyBinding toggleKey;

    @Override
    public void onInitialize() {
        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("meumod", "freecam"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.meumod.freecam", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_V, category));

        ClientTickEvents.START_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                toggle(client);
            }
            if (enabled) {
                moveCamera(client);
            }
        });
    }

    private static void toggle(MinecraftClient client) {
        if (client.player == null) return;
        enabled = !enabled;
        if (enabled) {
            Vec3d eye = client.player.getEyePos();
            x = eye.x;
            y = eye.y;
            z = eye.z;
        }
    }

    private static void moveCamera(MinecraftClient client) {
        if (client.player == null) return;

        // Lê as teclas de movimento e depois as zera, para o corpo do jogador não andar
        boolean forward = client.options.forwardKey.isPressed();
        boolean back = client.options.backKey.isPressed();
        boolean left = client.options.leftKey.isPressed();
        boolean right = client.options.rightKey.isPressed();
        boolean up = client.options.jumpKey.isPressed();
        boolean down = client.options.sneakKey.isPressed();
        client.options.forwardKey.setPressed(false);
        client.options.backKey.setPressed(false);
        client.options.leftKey.setPressed(false);
        client.options.rightKey.setPressed(false);
        client.options.jumpKey.setPressed(false);
        client.options.sneakKey.setPressed(false);

        double yawRad = Math.toRadians(client.player.getYaw());
        double pitchRad = Math.toRadians(client.player.getPitch());

        // Direção para onde a câmera olha (inclui altura) e direção lateral (horizontal)
        double fx = -Math.sin(yawRad) * Math.cos(pitchRad);
        double fy = -Math.sin(pitchRad);
        double fz = Math.cos(yawRad) * Math.cos(pitchRad);
        double rx = -Math.cos(yawRad);
        double rz = -Math.sin(yawRad);

        double dx = 0, dy = 0, dz = 0;
        if (forward) { dx += fx; dy += fy; dz += fz; }
        if (back)    { dx -= fx; dy -= fy; dz -= fz; }
        if (right)   { dx += rx; dz += rz; }
        if (left)    { dx -= rx; dz -= rz; }
        if (up)      { dy += 1; }
        if (down)    { dy -= 1; }

        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len > 0) {
            x += dx / len * SPEED;
            y += dy / len * SPEED;
            z += dz / len * SPEED;
        }
    }
}
