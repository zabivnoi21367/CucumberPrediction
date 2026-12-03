package ru.cucumber.prediction;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PredictionConfigScreen extends Screen {

    protected PredictionConfigScreen() {
        super(Component.literal("Cucumber Prediction"));
    }

    @Override
    protected void init() {
        int w = 280;
        int x = width / 2 - w / 2;
        int y = Math.max(65, height / 2 - 125);

        addRenderableWidget(toggle("Эндер-перлы",
                () -> PredictionSettings.enderPearls,
                v -> PredictionSettings.enderPearls = v, x, y, w));
        y += 23;

        addRenderableWidget(toggle("Снежки",
                () -> PredictionSettings.snowballs,
                v -> PredictionSettings.snowballs = v, x, y, w));
        y += 23;

        addRenderableWidget(toggle("Зелья",
                () -> PredictionSettings.potions,
                v -> PredictionSettings.potions = v, x, y, w));
        y += 23;

        addRenderableWidget(toggle("Стрелы и арбалеты",
                () -> PredictionSettings.arrows,
                v -> PredictionSettings.arrows = v, x, y, w));
        y += 23;

        addRenderableWidget(toggle("Другие игроки",
                () -> PredictionSettings.otherPlayers,
                v -> PredictionSettings.otherPlayers = v, x, y, w));
        y += 27;

        addRenderableWidget(Button.builder(
                Component.literal("Дальность: " + PredictionSettings.range),
                b -> {
                    PredictionSettings.range += 8;
                    if (PredictionSettings.range > 64) PredictionSettings.range = 8;
                    b.setMessage(Component.literal("Дальность: " + PredictionSettings.range));
                }).bounds(x, y, w, 20).build());
        y += 23;

        addRenderableWidget(Button.builder(
                Component.literal("Цвет: " + PredictionSettings.COLOR_NAMES[PredictionSettings.colorIndex]),
                b -> {
                    PredictionSettings.colorIndex =
                            (PredictionSettings.colorIndex + 1)
                                    % PredictionSettings.COLOR_NAMES.length;
                    b.setMessage(Component.literal(
                            "Цвет: " + PredictionSettings.COLOR_NAMES[PredictionSettings.colorIndex]));
                }).bounds(x, y, w, 20).build());
        y += 23;

        addRenderableWidget(Button.builder(
                Component.literal("Толщина следа: " + PredictionSettings.lineWidth),
                b -> {
                    PredictionSettings.lineWidth += 0.5f;
                    if (PredictionSettings.lineWidth > 5.0f) {
                        PredictionSettings.lineWidth = 1.0f;
                    }
                    b.setMessage(Component.literal(
                            "Толщина следа: " + PredictionSettings.lineWidth));
                }).bounds(x, y, w, 20).build());
        y += 23;

        addRenderableWidget(toggle("Маркер приземления",
                () -> PredictionSettings.landingMarker,
                v -> PredictionSettings.landingMarker = v, x, y, w));
        y += 23;

        addRenderableWidget(Button.builder(
                Component.literal("Размер маркера: " + PredictionSettings.markerSize),
                b -> {
                    PredictionSettings.markerSize += 0.05f;
                    if (PredictionSettings.markerSize > 0.5f) {
                        PredictionSettings.markerSize = 0.10f;
                    }
                    b.setMessage(Component.literal(
                            "Размер маркера: " + PredictionSettings.markerSize));
                }).bounds(x, y, w, 20).build());
        y += 28;

        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(x + 85, y, 110, 20).build());
    }

    private Button toggle(
String label,
            java.util.function.BooleanSupplier getter,
            java.util.function.Consumer<Boolean> setter,
            int x, int y, int w
    ) {
        return Button.builder(
                Component.literal(label + ": " +
                        (getter.getAsBoolean() ? "ON" : "OFF")),
                b -> {
                    boolean value = !getter.getAsBoolean();
                    setter.accept(value);
                    b.setMessage(Component.literal(
                            label + ": " + (value ? "ON" : "OFF")));
                }
        ).bounds(x, y, w, 20).build();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX,
                       int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0xD910141B);

        int panelWidth = 320;
        int panelHeight = Math.min(height - 30, 430);
        int left = width / 2 - panelWidth / 2;
        int top = height / 2 - panelHeight / 2;

        graphics.fill(left, top, left + panelWidth,
                top + panelHeight, 0xFF171F29);

        graphics.fill(left, top, left + panelWidth,
                top + 3, 0xFF55E6A5);

        graphics.drawCenteredString(font,
                "CUCUMBER PREDICTION",
                width / 2, top + 14, 0xFF55E6A5);

        graphics.drawCenteredString(font,
                "TRAJECTORY CONTROL",
                width / 2, top + 29, 0xFF9AAFC0);

        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
