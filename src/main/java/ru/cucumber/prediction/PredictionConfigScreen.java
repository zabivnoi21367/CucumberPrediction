package ru.cucumber.prediction;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class PredictionConfigScreen extends Screen {
    protected PredictionConfigScreen() { super(Component.literal("Cucumber Prediction")); }

    @Override
    protected void init() {
        int x = this.width / 2 - 125;
        int y = Math.max(48, this.height / 2 - 105);
        int w = 250;

        addRenderableWidget(toggle("Эндер-перлы", () -> PredictionSettings.enderPearls,
                v -> PredictionSettings.enderPearls = v, x, y, w)); y += 25;
        addRenderableWidget(toggle("Снежки", () -> PredictionSettings.snowballs,
                v -> PredictionSettings.snowballs = v, x, y, w)); y += 25;
        addRenderableWidget(toggle("Зелья", () -> PredictionSettings.potions,
                v -> PredictionSettings.potions = v, x, y, w)); y += 25;
        addRenderableWidget(toggle("Стрелы", () -> PredictionSettings.arrows,
                v -> PredictionSettings.arrows = v, x, y, w)); y += 25;
        addRenderableWidget(Button.builder(Component.literal("Дальность: " + PredictionSettings.range + " блоков"), b -> {
            PredictionSettings.range += 8;
            if (PredictionSettings.range > 64) PredictionSettings.range = 8;
            b.setMessage(Component.literal("Дальность: " + PredictionSettings.range + " блоков"));
        }).bounds(x, y, w, 20).build()); y += 25;
        addRenderableWidget(Button.builder(Component.literal("Цвет: " + PredictionSettings.COLOR_NAMES[PredictionSettings.colorIndex]), b -> {
            PredictionSettings.colorIndex = (PredictionSettings.colorIndex + 1) % PredictionSettings.COLOR_NAMES.length;
            b.setMessage(Component.literal("Цвет: " + PredictionSettings.COLOR_NAMES[PredictionSettings.colorIndex]));
        }).bounds(x, y, w, 20).build()); y += 25;
        addRenderableWidget(toggle("Показывать у других игроков", () -> PredictionSettings.otherPlayers,
                v -> PredictionSettings.otherPlayers = v, x, y, w)); y += 29;
        addRenderableWidget(Button.builder(Component.literal("Закрыть"), b -> onClose())
                .bounds(x + 75, y, 100, 20).build());
    }

    private Button toggle(String label, java.util.function.BooleanSupplier getter,
                          java.util.function.Consumer<Boolean> setter, int x, int y, int w) {
        return Button.builder(Component.literal(label + ": " + (getter.getAsBoolean() ? "ВКЛ" : "ВЫКЛ")), b -> {
            boolean value = !getter.getAsBoolean();
            setter.accept(value);
            b.setMessage(Component.literal(label + ": " + (value ? "ВКЛ" : "ВЫКЛ")));
        }).bounds(x, y, w, 20).build();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        renderBackground(graphics, mouseX, mouseY, delta);
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, "CUCUMBER PREDICTION", width / 2, 24, 0x55FF88);
        graphics.drawCenteredString(font, "Настройки траектории снарядов", width / 2, 37, 0xFFFFFF);
    }

    @Override public boolean isPauseScreen() { return false; }
}
