package semicolon.murinn.ihatephysics;

import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Lantern;
import org.bukkit.block.data.type.HangingSign;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockCanBuildEvent;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class GlobalListener implements Listener {

    @EventHandler
    public void onBlockPhysics(BlockPhysicsEvent e) {
        if (Main.PHYSICS_REMOVER) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onBlockPlacingTried(BlockCanBuildEvent e) {
        Player player = e.getPlayer();
        if (player != null && Main.PHYSICS_REMOVER && player.getGameMode() == GameMode.CREATIVE) {
            e.setBuildable(true);
        }
    }

    @EventHandler
    public void onBlockRightClicked(PlayerInteractEvent e) {
        ItemStack item = e.getItem();
        if (item == null) return;

        Block targetBlock = e.getClickedBlock();
        if (!(Main.PHYSICS_REMOVER && targetBlock != null && e.getAction() == Action.RIGHT_CLICK_BLOCK && e.getPlayer().getGameMode() == GameMode.CREATIVE)) return;

        Material itemType = item.getType();
        World world = targetBlock.getWorld();
        Location location = targetBlock.getLocation();
        BlockFace face = e.getBlockFace();

        if (BlockTypeManager.isHangingSign(itemType)) {
            onHangingSign(e, world, location, face, itemType);
        } else if (BlockTypeManager.isForcePlaceBlock(itemType)) {
            onForcePlaceBlock(world, location, face, itemType);
        } else if (BlockTypeManager.isDoubleFlower(itemType)) {
            onDoubleFlower(e, world, location, face, itemType, targetBlock);
        } else if (BlockTypeManager.isRedstoneBlock(itemType)) {
            onRedstoneBlock(targetBlock);
        }
    }

    private void onHangingSign(PlayerInteractEvent e, World world, Location loc, BlockFace face, Material sign) {
        if (isSideFace(face)) {
            forceBlockUpdate(e.getClickedBlock());
            return;
        }

        if (face != BlockFace.DOWN && face != BlockFace.UP) return;

        Location signLoc = calculateOffsetLocation(loc, face);
        Block signBlock = world.getBlockAt(signLoc);
        signBlock.setType(sign);

        HangingSign signData = (HangingSign) signBlock.getBlockData();
        BlockFace direction = DirectionUtil.getCardinalDirection(e.getPlayer());
        if (direction != null) {
            signData.setRotation(direction.getOppositeFace());
            signBlock.setBlockData(signData);
        }
    }

    private void onForcePlaceBlock(World world, Location loc, BlockFace face, Material blockType) {
        Location targetLoc = calculateOffsetLocation(loc, face);
        Block targetBlock = world.getBlockAt(targetLoc);
        targetBlock.setType(blockType);

        if (isLantern(blockType) && face == BlockFace.DOWN) {
            Lantern lanternData = (Lantern) targetBlock.getBlockData();
            lanternData.setHanging(true);
            targetBlock.setBlockData(lanternData);
        }
    }

    private void onDoubleFlower(PlayerInteractEvent e, World world, Location loc, BlockFace face, Material flower, Block targetBlock) {
        Location offset = new Location(world, loc.getX(), loc.getY() + 1, loc.getZ());

        if (face == BlockFace.DOWN) {
            onDownwardFlowerPlacement(world, offset, flower);
        } else {
            onComplexFlowerPlacement(e, offset, targetBlock);
        }
    }

    private void onDownwardFlowerPlacement(World world, Location loc, Material flower) {
        Material originalMaterial = world.getBlockAt(loc).getType();
        Location flowerLoc = new Location(world, loc.getX(), loc.getY() - 2, loc.getZ());
        world.getBlockAt(flowerLoc).setType(flower);

        Bukkit.getScheduler().runTask(Main.inst(), () -> {
            world.getBlockAt(loc).setType(originalMaterial);
        });
    }

    private void onComplexFlowerPlacement(PlayerInteractEvent e, Location loc, Block targetBlock) {
        e.setCancelled(true);

        BlockData[] savedBlocks = new BlockData[9];
        captureAndClear(loc, savedBlocks);

        e.setCancelled(false);

        Bukkit.getScheduler().runTask(Main.inst(), () -> {
            Location restoreLoc = targetBlock.getLocation();
            Location center = new Location(restoreLoc.getWorld(), restoreLoc.getX(), restoreLoc.getY() + 1, restoreLoc.getZ());
            restoreBlocks(center, savedBlocks);
        });
    }

    private void onRedstoneBlock(Block targetBlock) {
        forceBlockUpdate(targetBlock);
    }

    private void forceBlockUpdate(Block block) {
        if (block != null) {
            block.getState().update(true, true);
        }
    }

    private Location calculateOffsetLocation(Location loc, BlockFace face) {
        World world = loc.getWorld();
        double x = loc.getX();
        double y = loc.getY();
        double z = loc.getZ();

        return switch (face) {
            case EAST -> new Location(world, x + 1, y, z);
            case WEST -> new Location(world, x - 1, y, z);
            case SOUTH -> new Location(world, x, y, z + 1);
            case NORTH -> new Location(world, x, y, z - 1);
            case UP -> new Location(world, x, y + 1, z);
            case DOWN -> new Location(world, x, y - 1, z);
            default -> new Location(world, x, y, z);
        };
    }

    private void captureAndClear(Location loc, BlockData[] storage) {
        World world = loc.getWorld();
        double centerX = loc.getX();
        double centerY = loc.getY();
        double centerZ = loc.getZ();

        int idx = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Location location = new Location(world, centerX + x, centerY, centerZ + z);
                Block block = world.getBlockAt(location);
                storage[idx++] = block.getBlockData();
                block.setType(Material.AIR);
            }
        }
    }

    private void restoreBlocks(Location loc, BlockData[] storage) {
        World world = loc.getWorld();
        double centerX = loc.getX();
        double centerY = loc.getY();
        double centerZ = loc.getZ();

        int idx = 0;
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (storage[idx] != null && storage[idx].getMaterial() != Material.AIR) {
                    Location location = new Location(world, centerX + x, centerY, centerZ + z);
                    world.getBlockAt(location).setBlockData(storage[idx]);
                }
                idx++;
            }
        }
    }

    private boolean isSideFace(BlockFace face) {
        return face == BlockFace.EAST || face == BlockFace.WEST || face == BlockFace.NORTH || face == BlockFace.SOUTH;
    }

    private boolean isLantern(Material material) {
        return material == Material.LANTERN || material == Material.SOUL_LANTERN;
    }
}