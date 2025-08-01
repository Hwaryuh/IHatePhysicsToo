package semicolon.murinn.ihatephysics;

import org.bukkit.Material;

import java.util.EnumSet;

public class BlockTypeManager {
    private static final EnumSet<Material> redstoneBlocks = EnumSet.of(
            Material.LEVER,
            Material.BAMBOO_BUTTON,
            Material.BIRCH_BUTTON,
            Material.ACACIA_BUTTON,
            Material.CHERRY_BUTTON,
            Material.JUNGLE_BUTTON,
            Material.CRIMSON_BUTTON,
            Material.DARK_OAK_BUTTON,
            Material.MANGROVE_BUTTON,
            Material.OAK_BUTTON,
            Material.SPRUCE_BUTTON,
            Material.STONE_BUTTON,
            Material.POLISHED_BLACKSTONE_BUTTON,
            Material.WARPED_BUTTON,
            Material.TRIPWIRE_HOOK
    );
    private static final EnumSet<Material> forcePlaceBlocks = EnumSet.of(
            Material.BAMBOO,
            Material.LANTERN,
            Material.SOUL_LANTERN
    );
    private static final EnumSet<Material> doubleFlowers = EnumSet.of(
            Material.SUNFLOWER,
            Material.LILAC,
            Material.ROSE_BUSH,
            Material.PEONY,
            Material.TALL_GRASS,
            Material.LARGE_FERN,
            Material.TALL_SEAGRASS
    );
    private static final EnumSet<Material> hangingSigns = EnumSet.of(
            Material.OAK_HANGING_SIGN,
            Material.SPRUCE_HANGING_SIGN,
            Material.BIRCH_HANGING_SIGN,
            Material.JUNGLE_HANGING_SIGN,
            Material.ACACIA_HANGING_SIGN,
            Material.DARK_OAK_HANGING_SIGN,
            Material.MANGROVE_HANGING_SIGN,
            Material.CHERRY_HANGING_SIGN,
            Material.BAMBOO_HANGING_SIGN,
            Material.CRIMSON_HANGING_SIGN,
            Material.WARPED_HANGING_SIGN
    );

    public static boolean isRedstoneBlock(Material material) { return redstoneBlocks.contains(material); }
    public static boolean isForcePlaceBlock(Material material) { return forcePlaceBlocks.contains(material); }
    public static boolean isDoubleFlower(Material material) { return doubleFlowers.contains(material); }
    public static boolean isHangingSign(Material material) { return hangingSigns.contains(material); }
}