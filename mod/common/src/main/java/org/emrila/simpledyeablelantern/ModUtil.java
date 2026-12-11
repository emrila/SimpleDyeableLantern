/**
 *
 */
package org.emrila.simpledyeablelantern;

import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;

public class ModUtil {

    public static String lanternPath(DyeColor color) {
        return /*color == DyeColor.WHITE
                ? ModConstants.DYEABLE_LANTERN
                : */color.getSerializedName() + "_" + ModConstants.DYEABLE_LANTERN;
    }

    public static Identifier id(DyeColor color) {
        return id(lanternPath(color));
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModConstants.MOD_ID, path);
    }

}
