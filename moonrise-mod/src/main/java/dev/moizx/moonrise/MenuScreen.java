package dev.moizx.moonrise;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Text.literal("MoonRise"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 80;
        int y = height / 2 - 40;
        option(x, y, () -> "FPS: " + onOff(Config.fps), () -> Config.fps = !Config.fps);
        option(x, y + 24, () -> "Keystrokes: " + onOff(Config.keys), () -> Config.keys = !Config.keys);
        option(x, y + 48, () -> "Cape: " + Config.CAPES[Config.cape],
                () -> Config.cape = (Config.cape + 1) % Config.CAPES.length);
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), button -> close())
                .dimensions(x, y + 80, 160, 20).build());
    }

    private void option(int x, int y, java.util.function.Supplier<String> label, Runnable change) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), button -> {
            change.run();
            Config.save();
            button.setMessage(Text.literal(label.get()));
        }).dimensions(x, y, 160, 20).build());
    }

    private static String onOff(boolean value) {
        return value ? "On" : "Off";
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, "MOONRISE", width / 2, height / 2 - 62, 0xFFB9C8FF);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
