package dev.moizx.moonrise;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class MoonRise implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.moonrise.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT,
                KeyBinding.Category.create(Identifier.of("moonrise", "main"))));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new MenuScreen());
            }
        });
        HudElementRegistry.addLast(Identifier.of("moonrise", "hud"), (context, tickCounter) -> drawHud(context));
    }

    private static void drawHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        if (Config.fps) {
            context.drawTextWithShadow(client.textRenderer, client.getCurrentFps() + " FPS", 6, 6, 0xFFB9C8FF);
        }
        if (Config.keys) {
            GameOptions o = client.options;
            key(context, client, "W", o.forwardKey, 28, 20, 20);
            key(context, client, "A", o.leftKey, 6, 42, 20);
            key(context, client, "S", o.backKey, 28, 42, 20);
            key(context, client, "D", o.rightKey, 50, 42, 20);
            key(context, client, "LMB", o.attackKey, 6, 64, 31);
            key(context, client, "RMB", o.useKey, 39, 64, 31);
        }
    }

    private static void key(DrawContext context, MinecraftClient client, String label, KeyBinding key,
            int x, int y, int width) {
        boolean down = key.isPressed();
        context.fill(x, y, x + width, y + 20, down ? 0xCCB9C8FF : 0x900B1020);
        context.drawCenteredTextWithShadow(client.textRenderer, label, x + width / 2, y + 6,
                down ? 0xFF0B1020 : 0xFFFFFFFF);
    }
}
