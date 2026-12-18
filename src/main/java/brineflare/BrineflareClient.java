package brineflare;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.network.PacketByteBuf;
import org.lwjgl.glfw.GLFW;

public final class BrineflareClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.brineflare";

    @Override
    public void onInitializeClient() {
        KeyBinding primary = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.brineflare.primary", GLFW.GLFW_KEY_Z, CATEGORY));
        KeyBinding alternate = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.brineflare.alternate", GLFW.GLFW_KEY_X, CATEGORY));

        KeyBinding special = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.brineflare.special", GLFW.GLFW_KEY_C, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean primaryPressed = drainPresses(primary);
            boolean alternatePressed = drainPresses(alternate);
            boolean specialPressed = drainPresses(special);
            if (client.player == null || client.currentScreen != null || !ClientPlayNetworking.canSend(AbilityControls.CAST)) {
                return;
            }
            if (primaryPressed || alternatePressed || specialPressed) {
                PacketByteBuf packet = PacketByteBufs.create();
                packet.writeByte(primaryPressed ? 0 : alternatePressed ? 1 : 2);
                ClientPlayNetworking.send(AbilityControls.CAST, packet);
            }
        });
    }

    private static boolean drainPresses(KeyBinding binding) {
        boolean pressed = binding.wasPressed();
        while (binding.wasPressed()) {
            // Collapse multiple presses in one tick into one attempt.
        }
        return pressed;
    }
}
