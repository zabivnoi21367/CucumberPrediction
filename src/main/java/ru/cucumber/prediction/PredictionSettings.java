package ru.cucumber.prediction;

public final class PredictionSettings {
    private PredictionSettings() {}

    public static boolean enderPearls = true;
    public static boolean snowballs = true;
    public static boolean potions = true;
    public static boolean arrows = true;
    public static boolean otherPlayers = true;
    public static int range = 32;
    public static int colorIndex = 0;

    public static final String[] COLOR_NAMES = {
            "Красный", "Оранжевый", "Жёлтый", "Зелёный", "Синий", "Фиолетовый",
            "Розовый", "Белый", "Мятный", "Голубой", "Сиреневый", "Радужный"
    };

    public static int colorAt(float progress) {
        int[][] colors = {
                {255, 65, 65}, {255, 145, 35}, {255, 230, 55}, {65, 220, 90},
                {65, 125, 255}, {160, 75, 235}, {255, 105, 190}, {255, 255, 255},
                {105, 240, 195}, {85, 205, 255}, {190, 155, 255}
        };
        if (colorIndex == 11) {
            float hue = (progress * 0.85f) % 1.0f;
            return java.awt.Color.HSBtoRGB(hue, 0.9f, 1.0f) | 0xFF000000;
        }
        int[] c = colors[Math.max(0, Math.min(colorIndex, colors.length - 1))];
        return 0xFF000000 | (c[0] << 16) | (c[1] << 8) | c[2];
    }
}
