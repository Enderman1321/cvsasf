package pl.visualsy;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pl.visualsy.gui.VisualsyScreen;

public class VisualsyClient implements ClientModInitializer {
    private static KeyBinding openMenu;
    private static KeyBinding toggleHud;

    @Override
    public void onInitializeClient() {
        Config.load();
        Modules.init();

        openMenu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualsy.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.visualsy"));
        toggleHud = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.visualsy.hud", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_H,
                "key.categories.visualsy"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Tracker.tick(client);
            while (toggleHud.wasPressed()) {
                Config.hudEnabled = !Config.hudEnabled;
                Config.save();
            }
            while (openMenu.wasPressed()) {
                if (client.currentScreen == null && client.player != null) {
                    client.setScreen(new VisualsyScreen());
                }
            }
        });

        HudRenderCallback.EVENT.register(HudRenderer::render);
    }
}
