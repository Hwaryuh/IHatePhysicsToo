package semicolon.murinn.ihatephysics;

import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;

public class DirectionUtil {
    public static BlockFace getCardinalDirection(Player player) {
        float yaw = player.getYaw();
        yaw = (yaw % 360 + 360) % 360;
        int division = (int) ((yaw + 22.5f) / 45.0f) % 8;

        return switch (division) {
            case 1 -> BlockFace.SOUTH_WEST;
            case 2 -> BlockFace.WEST;
            case 3 -> BlockFace.NORTH_WEST;
            case 4 -> BlockFace.NORTH;
            case 5 -> BlockFace.NORTH_EAST;
            case 6 -> BlockFace.EAST;
            case 7 -> BlockFace.SOUTH_EAST;
            default -> BlockFace.SOUTH;
        };
    }
}