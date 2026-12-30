package pl.pingsimulator;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class PingSimulatorScreen extends Screen {
    public PingSimulatorScreen() {
        super(Text.literal("PingSimulator"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int top = this.height / 2 - 70;

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("300 ms"),
                button -> setPing(300)
        ).dimensions(centerX - 100, top, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("400 ms"),
                button -> setPing(400)
        ).dimensions(centerX - 100, top + 25, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("500 ms"),
                button -> setPing(500)
        ).dimensions(centerX - 100, top + 50, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal(LatencyHandler.isEnabled() ? "Wyłącz opóźnienie" : "Włącz opóźnienie"),
                button -> {
                    LatencyHandler.setEnabled(!LatencyHandler.isEnabled());
                    this.client.setScreen(new PingSimulatorScreen());
                }
        ).dimensions(centerX - 100, top + 80, 200, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Zamknij"),
                button -> this.close()
        ).dimensions(centerX - 100, top + 110, 200, 20).build());
    }

    private void setPing(int ping) {
        LatencyHandler.setTargetPing(ping);
        if (this.client != null && this.client.player != null) {
            this.client.player.sendMessage(Text.literal(
                    "§b[PingSimulator] Ustawiono " + ping + " ms (około " + (ping / 2) + " ms w jedną stronę)"
            ), true);
        }
        this.client.setScreen(new PingSimulatorScreen());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 100, 0xFFFFFF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Symulowany dodatkowy ping: " + LatencyHandler.getTargetPing() + " ms"),
                this.width / 2,
                this.height / 2 - 88,
                0x55FFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Opóźnienie w każdą stronę: " + (LatencyHandler.getTargetPing() / 2) + " ms"),
                this.width / 2,
                this.height / 2 + 55,
                0xAAAAAA
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Status: " + (LatencyHandler.isEnabled() ? "WŁĄCZONY" : "WYŁĄCZONY")),
                this.width / 2,
                this.height / 2 + 68,
                LatencyHandler.isEnabled() ? 0x55FF55 : 0xFF5555
        );
    }
}
