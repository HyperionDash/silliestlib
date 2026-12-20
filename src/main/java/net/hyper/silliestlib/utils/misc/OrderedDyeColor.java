package net.hyper.silliestlib.utils.misc;

import net.minecraft.world.item.DyeColor;

public enum OrderedDyeColor {
    WHITE(1, DyeColor.WHITE),
    LIGHT_GRAY(2, DyeColor.LIGHT_GRAY),
    GRAY(3, DyeColor.GRAY),
    BLACK(4, DyeColor.BLACK),
    BROWN(5, DyeColor.BROWN),
    RED(6, DyeColor.RED),
    ORANGE(7, DyeColor.ORANGE),
    YELLOW(8, DyeColor.YELLOW),
    LIME(9, DyeColor.LIME),
    GREEN(10, DyeColor.GREEN),
    CYAN(11, DyeColor.CYAN),
    LIGHT_BLUE(12, DyeColor.LIGHT_BLUE),
    BLUE(13, DyeColor.BLUE),
    PURPLE(14, DyeColor.PURPLE),
    MAGENTA(15, DyeColor.MAGENTA),
    PINK(16, DyeColor.PINK);

    private final int id;
    private final DyeColor dyeColor;
    OrderedDyeColor(int id, DyeColor dyeColor) {
        this.id = id;
        this.dyeColor = dyeColor;
    }

    public int getId() {
        return this.id;
    }
    public DyeColor getDyeColor() {
        return this.dyeColor;
    }

    public static DyeColor toDyeColor(OrderedDyeColor orderedDyeColor) {
        return orderedDyeColor.getDyeColor();
    }
    public static DyeColor toDyeColor(int id) {
        for (OrderedDyeColor dyeColor : OrderedDyeColor.values()) {
            if (id == dyeColor.getId()) return dyeColor.getDyeColor();
        }
        return DyeColor.WHITE;
    }
}
