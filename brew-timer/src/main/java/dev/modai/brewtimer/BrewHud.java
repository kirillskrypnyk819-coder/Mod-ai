package dev.modai.brewtimer;

import dev.modai.brewtimer.logic.BrewSession;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Текстовая панель в углу экрана: рецепт, шаги с отметками и оставшееся время. */
public class BrewHud implements HudElement {

    private static final int X = 4;
    private static final int Y = 4;
    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;
    private static final int BACKGROUND = 0x99000000;
    private static final int COLOR_DONE = 0xFF808080;
    private static final int COLOR_CURRENT = 0xFFFFFF55;
    private static final int COLOR_PENDING = 0xFFFFFFFF;
    private static final int COLOR_TITLE = 0xFF55FFFF;

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        BrewSession session = BrewTimerClient.session();
        if (session == null || session.isDone()) {
            return;
        }
        var font = Minecraft.getInstance().font;

        String[] lines = new String[session.steps().size() + 1];
        int[] colors = new int[lines.length];
        lines[0] = "Варка: " + session.recipeName();
        colors[0] = COLOR_TITLE;
        for (int i = 0; i < session.steps().size(); i++) {
            BrewSession.Step step = session.steps().get(i);
            String mark = i < session.index() ? "[x] " : (i == session.index() ? "[>] " : "[ ] ");
            String tail = (i == session.index() && step.seconds() > 0)
                    ? " — " + session.secondsLeft() + " с" : "";
            lines[i + 1] = mark + step.title() + tail;
            colors[i + 1] = i < session.index() ? COLOR_DONE
                    : (i == session.index() ? COLOR_CURRENT : COLOR_PENDING);
        }

        int width = 0;
        for (String line : lines) {
            width = Math.max(width, font.width(line));
        }
        int height = lines.length * LINE_HEIGHT;
        graphics.fill(X - PADDING, Y - PADDING, X + width + PADDING, Y + height + PADDING, BACKGROUND);
        for (int i = 0; i < lines.length; i++) {
            graphics.text(font, lines[i], X, Y + i * LINE_HEIGHT, colors[i], false);
        }
    }
}
