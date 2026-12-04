package ru.cucumber.prediction;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class PredictionConfigScreen extends Screen {

    private static final int BG = 0xF20B1018;
    private static final int PANEL = 0xFF111A24;
    private static final int CARD = 0xFF192431;
    private static final int CARD_HOVER = 0xFF202F3D;
    private static final int GREEN = 0xFF55E6A5;
    private static final int GREEN_DARK = 0xFF247A5A;
    private static final int WHITE = 0xFFF0F5F8;
    private static final int MUTED = 0xFF91A3B2;

    private final String[] categories = {
            "Главная", "Бой", "Визуалы",
            "Интерфейс", "Утилиты", "Настройки"
    };

    private int selectedCategory = 2;
    private int scrollOffset = 0;

    public PredictionConfigScreen() {
        super(Component.literal("Cucumber Client"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, BG);

        int left = Math.max(12, width / 2 - 330);
        int top = Math.max(12, height / 2 - 205);
        int right = Math.min(width - 12, left + 660);
        int bottom = Math.min(height - 12, top + 410);

        g.fill(left, top, right, bottom, PANEL);
        g.fill(left, top, right, top + 3, GREEN);
        g.fill(left, top + 3, left + 1, bottom, 0xFF263746);

        int sideW = Math.min(155, (right - left) / 3);
        g.fill(left, top + 3, left + sideW, bottom, 0xFF0E151E);

        drawCucumberLogo(g, left + 17, top + 19);
        g.drawString(font, "CUCUMBER", left + 48, top + 19, WHITE);
        g.drawString(font, "CLIENT", left + 48, top + 31, GREEN);
        g.fill(left + 12, top + 53, left + sideW - 12, top + 54, 0xFF293846);

        int navY = top + 68;

        for (int i = 0; i < categories.length; i++) {
            int y = navY + i * 31;
            boolean active = i == selectedCategory;
            boolean hover = inside(mouseX, mouseY,
                    left + 8, y - 5, sideW - 16, 25);

            if (active) {
                g.fill(left + 8, y - 5, left + sideW - 8,
                        y + 20, 0xFF1D3A32);
                g.fill(left + 8, y - 5, left + 11,
                        y + 20, GREEN);
            } else if (hover) {
                g.fill(left + 8, y - 5, left + sideW - 8,
                        y + 20, 0xFF18232E);
            }

            g.drawString(font, categories[i], left + 20, y + 3,
                    active ? GREEN : MUTED);
        }

        g.drawString(font, "v1.0  -  Fabric 1.21.11",
                left + 13, bottom - 22, 0xFF607383);

        int contentX = left + sideW + 20;
        int contentRight = right - 18;

        g.drawString(font, categories[selectedCategory],
                contentX, top + 19, WHITE);
        g.drawString(font, "Настрой свой Cucumber Client",
                contentX, top + 34, MUTED);
        g.fill(contentX, top + 52, contentRight,
                top + 53, 0xFF293846);

        if (selectedCategory == 2 || selectedCategory == 0) {
            renderVisuals(g, mouseX, mouseY,
                    contentX, top + 65, contentRight);
        } else if (selectedCategory == 5) {
            drawCard(g, contentX, top + 68,
                    contentRight - contentX, 66,
                    "Управление меню",
                    "Right Shift - открыть или закрыть");

            drawCard(g, contentX, top + 144,
                    contentRight - contentX, 66,
                    "Тема интерфейса",
                    "Изумрудная - Тёмная");
        } else {
            g.drawString(font, "Раздел пока пуст",
                    contentX + 4, top + 85, WHITE);
            g.drawString(font,
                    "Скоро здесь появятся новые функции",
                    contentX + 4, top + 101, MUTED);
        }
super.render(g, mouseX, mouseY, delta);
    }

    private void renderVisuals(
            GuiGraphics g, int mx, int my,
            int x, int y, int right
    ) {
        int w = right - x;
        int h = 43;
        int gap = 7;
        int yy = y - scrollOffset;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Предикт эндер-перлов",
                "Траектория летящей перки",
                PredictionSettings.enderPearls);
        yy += gap;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Предикт снежков",
                "Показывать траекторию снежков",
                PredictionSettings.snowballs);
        yy += gap;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Предикт зелий",
                "Траектория бросаемых зелий",
                PredictionSettings.potions);
        yy += gap;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Предикт стрел и трезубцев",
                "Лук, арбалет и трезубец",
                PredictionSettings.arrows);
        yy += gap;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Предикт других игроков",
                "Показывать полёт чужих снарядов",
                PredictionSettings.otherPlayers);
        yy += gap;

        yy = valueCard(g, mx, my, x, yy, w, h,
                "Дальность",
                String.valueOf(PredictionSettings.range));
        yy += gap;

        yy = valueCard(g, mx, my, x, yy, w, h,
                "Цвет траектории",
                PredictionSettings.COLOR_NAMES[
                        Math.max(0, Math.min(
                                PredictionSettings.colorIndex,
                                PredictionSettings.COLOR_NAMES.length - 1
                        ))
                ]);
        yy += gap;

        yy = valueCard(g, mx, my, x, yy, w, h,
                "Толщина линии",
                String.format("%.1f", PredictionSettings.lineWidth));
        yy += gap;

        yy = toggleCard(g, mx, my, x, yy, w, h,
                "Маркер приземления",
                "Сфера в точке падения",
                PredictionSettings.landingMarker);
        yy += gap;

        valueCard(g, mx, my, x, yy, w, h,
                "Размер маркера",
                String.format("%.2f", PredictionSettings.markerSize));
    }

    private int toggleCard(
            GuiGraphics g, int mx, int my,
            int x, int y, int w, int h,
            String title, String desc, boolean enabled
    ) {
        boolean hover = inside(mx, my, x, y, w, h);

        g.fill(x, y, x + w, y + h,
                hover ? CARD_HOVER : CARD);
        g.drawString(font, title, x + 11, y + 8, WHITE);
        g.drawString(font, desc, x + 11, y + 23, MUTED);

        int sx = x + w - 48;
        int sy = y + 12;

        g.fill(sx, sy, sx + 36, sy + 18,
                enabled ? GREEN_DARK : 0xFF354451);

        int knobX = enabled ? sx + 20 : sx + 2;

        g.fill(knobX, sy + 2, knobX + 14, sy + 16,
                enabled ? GREEN : 0xFF9AAAB5);

        return y + h;
    }

    private int valueCard(
            GuiGraphics g, int mx, int my,
            int x, int y, int w, int h,
            String title, String value
    ) {
        boolean hover = inside(mx, my, x, y, w, h);

        g.fill(x, y, x + w, y + h,
                hover ? CARD_HOVER : CARD);
        g.drawString(font, title, x + 11, y + 14, WHITE);

        int bx = x + w - 104;

        g.fill(bx, y + 8, bx + 94, y + h - 8,
                0xFF263746);

        g.drawCenteredString(font, "< " + value + " >",
                bx + 47, y + 14, GREEN);

        return y + h;
    }

    private void drawCard(
            GuiGraphics g, int x, int y,
            int w, int h, String title, String desc
    ) {
        g.fill(x, y, x + w, y + h, CARD);
        g.drawString(font, title, x + 11, y + 10, WHITE);
        g.drawString(font, desc, x + 11, y + 27, MUTED);
    }
private void drawCucumberLogo(GuiGraphics g, int x, int y) {
        g.fill(x + 5, y + 1, x + 17, y + 29, GREEN_DARK);
        g.fill(x + 3, y + 5, x + 19, y + 25, GREEN);
        g.fill(x + 7, y + 3, x + 10, y + 7, 0xFFB5F5C8);
        g.fill(x + 7, y + 12, x + 9, y + 14, 0xFF1B654A);
        g.fill(x + 14, y + 19, x + 16, y + 21, 0xFF1B654A);
    }

    private boolean inside(
            double mx, double my,
            int x, int y, int w, int h
    ) {
        return mx >= x && mx <= x + w
                && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(
            MouseButtonEvent event, boolean doubleClick
    ) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }

        int left = Math.max(12, width / 2 - 330);
        int top = Math.max(12, height / 2 - 205);
        int right = Math.min(width - 12, left + 660);
        int sideW = Math.min(155, (right - left) / 3);

        int navY = top + 68;

        for (int i = 0; i < categories.length; i++) {
            int y = navY + i * 31;

            if (inside(mouseX, mouseY,
                    left + 8, y - 5, sideW - 16, 25)) {
                selectedCategory = i;
                scrollOffset = 0;
                return true;
            }
        }

        if (selectedCategory == 2 || selectedCategory == 0) {
            int x = left + sideW + 20;
            int w = right - 18 - x;
            int y = top + 65 - scrollOffset;
            int h = 43;
            int gap = 7;

            if (hit(mouseX, mouseY, x, y, w, h)) {
                PredictionSettings.enderPearls =
                        !PredictionSettings.enderPearls;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.snowballs =
                        !PredictionSettings.snowballs;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.potions =
                        !PredictionSettings.potions;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.arrows =
                        !PredictionSettings.arrows;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.otherPlayers =
                        !PredictionSettings.otherPlayers;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.range += 8;
                if (PredictionSettings.range > 64) {
                    PredictionSettings.range = 8;
                }
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.colorIndex =
                        (PredictionSettings.colorIndex + 1)
                                % PredictionSettings.COLOR_NAMES.length;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.lineWidth += 0.5f;
                if (PredictionSettings.lineWidth > 5.0f) {
                    PredictionSettings.lineWidth = 1.0f;
                }
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.landingMarker =
                        !PredictionSettings.landingMarker;
            } else if (hit(mouseX, mouseY, x, y += h + gap, w, h)) {
                PredictionSettings.markerSize += 0.05f;
                if (PredictionSettings.markerSize > 0.5f) {
                    PredictionSettings.markerSize = 0.1f;
                }
            } else {
                return super.mouseClicked(event, doubleClick);
            }

            return true;
        }

        return super.mouseClicked(event, doubleClick);
    }

    private boolean hit(
            double mx, double my,
            int x, int y, int w, int h
    ) {
        return inside(mx, my, x, y, w, h);
    }
@Override
    public boolean mouseScrolled(
            double mouseX, double mouseY,
            double horizontalAmount, double verticalAmount
    ) {
        if (selectedCategory == 2 || selectedCategory == 0) {
            scrollOffset = Math.max(
                    0,
                    Math.min(120,
                            scrollOffset + (verticalAmount < 0 ? 28 : -28))
            );
            return true;
        }

        return super.mouseScrolled(
                mouseX, mouseY, horizontalAmount, verticalAmount
        );
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
