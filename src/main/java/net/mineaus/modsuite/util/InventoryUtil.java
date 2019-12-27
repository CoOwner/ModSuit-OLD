package net.mineaus.modsuite.util;

public class InventoryUtil {
    public static int getSafestInventorySize(final int initialSize) {
        return (initialSize + 8) / 9 * 9;
    }
}
