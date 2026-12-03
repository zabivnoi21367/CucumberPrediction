package ru.cucumber.prediction;

public final class PredictionSettings {
    private PredictionSettings() {}

    // Типы снарядов
    public static boolean enderPearls = true;
    public static boolean snowballs = true;
    public static boolean potions = true;
    public static boolean arrows = true;
    public static boolean otherPlayers = true;

    // Дальность
    public static int range = 32;

    // Цвет
    public static int colorIndex = 0;

    // Толщина следа
    public static float lineWidth = 2.0f;

    // Маркер приземления
    public static boolean landingMarker = true;
    public static float markerSize = 0.18f;

    public static final String[] COLOR_NAMES = {
            "Красный", "Оранжевый", "Жёлтый", "Зелёный",
            "Синий", "Фиолетовый", "Розовый", "Белый",
            "Мятный", "Голубой", "Сиреневый", "Радужный",
            "Изумрудный", "Ледяной", "Закат"
    };

    public static int colorAt(float progress) {
        int[][] colors = {
                {255, 65, 65},
                {255, 145, 35},
                {255, 230, 55},
                {65, 220, 90},
                {65, 125, 255},
                {160, 75, 235},
                {255, 105, 190},
                {255, 255, 255},
                {105, 240, 195},
                {85, 205, 255},
                {190, 155, 255},
                {65, 255, 160},
                {80, 230, 255},
                {255, 125, 75}
        };

        if (colorIndex == 11) {
            float hue = (progress * 0.85f) % 1.0f;
            return java.awt.Color.HSBtoRGB(hue, 0.9f, 1.0f);
        }

        if (colorIndex == 12) return 0xFF32D583;
        if (colorIndex == 13) return 0xFF65DFFF;
        if (colorIndex == 14) return 0xFFFF8A65;

        int[] c = colors[Math.max(0,
                Math.min(colorIndex, 10))];

        return 0xFF000000
                | (c[0] << 16)
                | (c[1] << 8)
                | c[2];
    }
}
