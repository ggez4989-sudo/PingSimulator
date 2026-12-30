package pl.pingsimulator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import net.minecraft.network.ClientConnection;
import net.minecraft.client.util.InputUtil;
import io.netty.channel.Channel;
import org.lwjgl.glfw.GLFW;

public class PingSimulatorClient implements ClientModInitializer {
    private static KeyBinding toggleKey;
    private static KeyBinding menuKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pingsimulator.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.pingsimulator"
        ));

        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pingsimulator.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_O,
                "category.pingsimulator"
        ));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            var channel = ((ClientConnectionAccessor) (Object) handler.getConnection()).pingsimulator$getChannel();
            channel.eventLoop().execute(() -> {
                if (channel.pipeline().get("pingsimulator_latency") == null
                        && channel.pipeline().get("encoder") != null) {
                    channel.pipeline().addBefore(
                            "encoder",
                            "pingsimulator_latency",
                            new LatencyHandler()
                    );
                }
            });
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            var channel = ((ClientConnectionAccessor) (Object) handler.getConnection()).pingsimulator$getChannel();
            channel.eventLoop().execute(() -> {
                if (channel.pipeline().get("pingsimulator_latency") != null) {
                    channel.pipeline().remove("pingsimulator_latency");
                }
            });
            LatencyHandler.setEnabled(false);
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                boolean enabled = !LatencyHandler.isEnabled();
                LatencyHandler.setEnabled(enabled);
                if (client.player != null) {
                    client.player.sendMessage(Text.literal(
                            enabled
                                    ? "§a[PingSimulator] Włączony: " + LatencyHandler.getTargetPing() + " ms"
                                    : "§c[PingSimulator] Wyłączony"
                    ), true);
                }
            }

            while (menuKey.wasPressed()) {
                client.setScreen(new PingSimulatorScreen());
            }
        });
    }
}
