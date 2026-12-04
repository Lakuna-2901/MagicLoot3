package me.mrCookieSlime.MagicLoot;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Orientable;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.MultipleFacing;
import org.bukkit.block.data.Openable;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Farmland;
import org.bukkit.block.data.type.Switch;
import org.bukkit.block.data.Rail;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.TrapDoor;

/**
 * Converts pre-1.13 (legacy numeric ID + data value) blocks, as stored in the
 * bundled .schematic files, into modern BlockData. Only the conversions needed
 * by the bundled schematics are exact; other common legacy IDs are mapped on a
 * best-effort basis and unknown IDs fall back to STONE.
 */
public class LegacyBlockMapper {

    private static final String[] COLORS = { "WHITE", "ORANGE", "MAGENTA", "LIGHT_BLUE", "YELLOW", "LIME", "PINK",
            "GRAY", "LIGHT_GRAY", "CYAN", "PURPLE", "BLUE", "BROWN", "GREEN", "RED", "BLACK" };
    private static final String[] WOODS = { "OAK", "SPRUCE", "BIRCH", "JUNGLE", "ACACIA", "DARK_OAK" };

    private static BlockData of(String materialName) {
        Material m = Material.matchMaterial(materialName);
        if (m == null) m = Material.STONE;
        return Bukkit.createBlockData(m);
    }

    private static BlockData directional(BlockData data, BlockFace face) {
        if (data instanceof Directional) ((Directional) data).setFacing(face);
        return data;
    }

    /** Legacy facing table used by chests, furnaces, ladders, wall signs. */
    private static BlockFace facingNESW(int data) {
        switch (data) {
        case 2: return BlockFace.NORTH;
        case 3: return BlockFace.SOUTH;
        case 4: return BlockFace.WEST;
        case 5: return BlockFace.EAST;
        default: return BlockFace.NORTH;
        }
    }

    /** Legacy facing table used by doors, fence gates, pumpkins (0=S,1=W,2=N,3=E). */
    private static BlockFace facingSWNE(int data) {
        switch (data & 3) {
        case 0: return BlockFace.SOUTH;
        case 1: return BlockFace.WEST;
        case 2: return BlockFace.NORTH;
        default: return BlockFace.EAST;
        }
    }

    private static BlockData stairs(String materialName, int data) {
        BlockData data2 = of(materialName);
        if (data2 instanceof Stairs) {
            Stairs stairs = (Stairs) data2;
            switch (data & 3) {
            case 0: stairs.setFacing(BlockFace.EAST); break;
            case 1: stairs.setFacing(BlockFace.WEST); break;
            case 2: stairs.setFacing(BlockFace.SOUTH); break;
            default: stairs.setFacing(BlockFace.NORTH); break;
            }
            stairs.setHalf((data & 4) != 0 ? Bisected.Half.TOP : Bisected.Half.BOTTOM);
            stairs.setShape(Stairs.Shape.STRAIGHT);
        }
        return data2;
    }

    private static BlockData slab(String materialName, boolean top) {
        BlockData data = of(materialName);
        if (data instanceof Slab) ((Slab) data).setType(top ? Slab.Type.TOP : Slab.Type.BOTTOM);
        return data;
    }

    private static BlockData log(String wood, int data) {
        int axis = (data >> 2) & 3;
        if (axis == 3) return of(wood + "_WOOD");
        BlockData d = of(wood + "_LOG");
        if (d instanceof Orientable) {
            ((Orientable) d).setAxis(axis == 1 ? org.bukkit.Axis.X : axis == 2 ? org.bukkit.Axis.Z : org.bukkit.Axis.Y);
        }
        return d;
    }

    private static BlockData trapdoor(String materialName, int data) {
        BlockData d = of(materialName);
        if (d instanceof TrapDoor) {
            TrapDoor td = (TrapDoor) d;
            switch (data & 3) {
            case 0: td.setFacing(BlockFace.NORTH); break;
            case 1: td.setFacing(BlockFace.SOUTH); break;
            case 2: td.setFacing(BlockFace.WEST); break;
            default: td.setFacing(BlockFace.EAST); break;
            }
            td.setOpen((data & 4) != 0);
            td.setHalf((data & 8) != 0 ? Bisected.Half.TOP : Bisected.Half.BOTTOM);
        }
        return d;
    }

    public static BlockData map(int id, int data) {
        switch (id) {
        case 0: return of("AIR");
        case 1: return of("STONE");
        case 2: return of("GRASS_BLOCK");
        case 3: return of(data == 2 ? "PODZOL" : data == 1 ? "COARSE_DIRT" : "DIRT");
        case 4: return of("COBBLESTONE");
        case 5: return of(WOODS[Math.min(data & 7, 5)] + "_PLANKS");
        case 6: return of(WOODS[Math.min(data & 7, 5)] + "_SAPLING");
        case 7: return of("BEDROCK");
        case 8: case 9: return of("WATER");
        case 10: case 11: return of("LAVA");
        case 12: return of("SAND");
        case 13: return of("GRAVEL");
        case 14: return of("GOLD_ORE");
        case 15: return of("IRON_ORE");
        case 16: return of("COAL_ORE");
        case 17: return log(WOODS[data & 3], data);
        case 18: return of(WOODS[data & 3] + "_LEAVES");
        case 19: return of(data == 1 ? "WET_SPONGE" : "SPONGE");
        case 20: return of("GLASS");
        case 21: return of("LAPIS_ORE");
        case 22: return of("LAPIS_BLOCK");
        case 23: return directional(of("DISPENSER"), data == 0 ? BlockFace.DOWN : data == 1 ? BlockFace.UP : facingNESW(data));
        case 24: return of(data == 1 ? "CHISELED_SANDSTONE" : data == 2 ? "SMOOTH_SANDSTONE" : "SANDSTONE");
        case 25: return of("NOTE_BLOCK");
        case 26: {
            BlockData d = of("RED_BED");
            if (d instanceof Bed) {
                Bed bed = (Bed) d;
                bed.setPart((data & 8) != 0 ? Bed.Part.HEAD : Bed.Part.FOOT);
                bed.setFacing(facingSWNE(data));
            }
            return d;
        }
        case 27: {
            BlockData d = of("POWERED_RAIL");
            if (d instanceof Powerable) ((Powerable) d).setPowered((data & 8) != 0);
            return d;
        }
        case 28: return of("DETECTOR_RAIL");
        case 30: return of("COBWEB");
        case 31: return of(data == 0 ? "DEAD_BUSH" : data == 2 ? "FERN" : "SHORT_GRASS");
        case 32: return of("DEAD_BUSH");
        case 35: return of(COLORS[data & 15] + "_WOOL");
        case 37: return of("DANDELION");
        case 38: {
            String[] flowers = { "POPPY", "BLUE_ORCHID", "ALLIUM", "AZURE_BLUET", "RED_TULIP", "ORANGE_TULIP",
                    "WHITE_TULIP", "PINK_TULIP", "OXEYE_DAISY" };
            return of(flowers[Math.min(data, 8)]);
        }
        case 39: return of("BROWN_MUSHROOM");
        case 40: return of("RED_MUSHROOM");
        case 41: return of("GOLD_BLOCK");
        case 42: return of("IRON_BLOCK");
        case 43: {
            String[] doubles = { "SMOOTH_STONE", "SANDSTONE", "OAK_PLANKS", "COBBLESTONE", "BRICKS", "STONE_BRICKS",
                    "NETHER_BRICKS", "QUARTZ_BLOCK" };
            return of(doubles[data & 7]);
        }
        case 44: {
            String[] slabs = { "STONE_SLAB", "SANDSTONE_SLAB", "OAK_SLAB", "COBBLESTONE_SLAB", "BRICK_SLAB",
                    "STONE_BRICK_SLAB", "NETHER_BRICK_SLAB", "QUARTZ_SLAB" };
            return slab(slabs[data & 7], (data & 8) != 0);
        }
        case 45: return of("BRICKS");
        case 46: return of("TNT");
        case 47: return of("BOOKSHELF");
        case 48: return of("MOSSY_COBBLESTONE");
        case 49: return of("OBSIDIAN");
        case 50: {
            switch (data) {
            case 1: return directional(of("WALL_TORCH"), BlockFace.EAST);
            case 2: return directional(of("WALL_TORCH"), BlockFace.WEST);
            case 3: return directional(of("WALL_TORCH"), BlockFace.SOUTH);
            case 4: return directional(of("WALL_TORCH"), BlockFace.NORTH);
            default: return of("TORCH");
            }
        }
        case 51: return of("FIRE");
        case 52: return of("SPAWNER");
        case 53: return stairs("OAK_STAIRS", data);
        case 54: return directional(of("CHEST"), facingNESW(data));
        case 55: return of("REDSTONE_WIRE");
        case 56: return of("DIAMOND_ORE");
        case 57: return of("DIAMOND_BLOCK");
        case 58: return of("CRAFTING_TABLE");
        case 59: {
            BlockData d = of("WHEAT");
            if (d instanceof Ageable) ((Ageable) d).setAge(Math.min(data, 7));
            return d;
        }
        case 60: {
            BlockData d = of("FARMLAND");
            if (d instanceof Farmland) ((Farmland) d).setMoisture(Math.min(data, 7));
            return d;
        }
        case 61: case 62: return directional(of("FURNACE"), facingNESW(data));
        case 63: return of("OAK_SIGN");
        case 64: case 71: {
            BlockData d = of(id == 64 ? "OAK_DOOR" : "IRON_DOOR");
            if (d instanceof Bisected) ((Bisected) d).setHalf((data & 8) != 0 ? Bisected.Half.TOP : Bisected.Half.BOTTOM);
            if (d instanceof Directional) ((Directional) d).setFacing(facingSWNE(data));
            return d;
        }
        case 65: return directional(of("LADDER"), facingNESW(data));
        case 66: {
            BlockData d = of("RAIL");
            if (d instanceof Rail) {
                Rail rail = (Rail) d;
                switch (data) {
                case 1: rail.setShape(Rail.Shape.EAST_WEST); break;
                case 2: rail.setShape(Rail.Shape.ASCENDING_EAST); break;
                case 3: rail.setShape(Rail.Shape.ASCENDING_WEST); break;
                case 4: rail.setShape(Rail.Shape.ASCENDING_NORTH); break;
                case 5: rail.setShape(Rail.Shape.ASCENDING_SOUTH); break;
                default: rail.setShape(Rail.Shape.NORTH_SOUTH); break;
                }
            }
            return d;
        }
        case 67: return stairs("COBBLESTONE_STAIRS", data);
        case 68: return directional(of("OAK_WALL_SIGN"), facingNESW(data));
        case 69: {
            BlockData d = of("LEVER");
            if (d instanceof Switch) {
                Switch lever = (Switch) d;
                lever.setPowered((data & 8) != 0);
                switch (data & 7) {
                case 1: lever.setFace(Switch.Face.WALL); lever.setFacing(BlockFace.EAST); break;
                case 2: lever.setFace(Switch.Face.WALL); lever.setFacing(BlockFace.WEST); break;
                case 3: lever.setFace(Switch.Face.WALL); lever.setFacing(BlockFace.SOUTH); break;
                case 4: lever.setFace(Switch.Face.WALL); lever.setFacing(BlockFace.NORTH); break;
                case 6: lever.setFace(Switch.Face.FLOOR); lever.setFacing(BlockFace.NORTH); break;
                case 7: lever.setFace(Switch.Face.CEILING); lever.setFacing(BlockFace.SOUTH); break;
                case 0: lever.setFace(Switch.Face.CEILING); lever.setFacing(BlockFace.EAST); break;
                default: lever.setFace(Switch.Face.FLOOR); lever.setFacing(BlockFace.EAST); break;
                }
            }
            return d;
        }
        case 70: return of("STONE_PRESSURE_PLATE");
        case 72: return of("OAK_PRESSURE_PLATE");
        case 73: case 74: return of("REDSTONE_ORE");
        case 75: case 76: {
            switch (data) {
            case 1: return directional(of("REDSTONE_WALL_TORCH"), BlockFace.EAST);
            case 2: return directional(of("REDSTONE_WALL_TORCH"), BlockFace.WEST);
            case 3: return directional(of("REDSTONE_WALL_TORCH"), BlockFace.SOUTH);
            case 4: return directional(of("REDSTONE_WALL_TORCH"), BlockFace.NORTH);
            default: return of("REDSTONE_TORCH");
            }
        }
        case 77: return of("STONE_BUTTON");
        case 78: return of("SNOW");
        case 79: return of("ICE");
        case 80: return of("SNOW_BLOCK");
        case 81: return of("CACTUS");
        case 82: return of("CLAY");
        case 83: return of("SUGAR_CANE");
        case 84: return of("JUKEBOX");
        case 85: return of("OAK_FENCE");
        case 86: return directional(of("PUMPKIN"), facingSWNE(data));
        case 87: return of("NETHERRACK");
        case 88: return of("SOUL_SAND");
        case 89: return of("GLOWSTONE");
        case 90: {
            BlockData d = of("NETHER_PORTAL");
            if (d instanceof Orientable) ((Orientable) d).setAxis((data & 1) == 1 ? org.bukkit.Axis.X : org.bukkit.Axis.Z);
            return d;
        }
        case 91: return directional(of("JACK_O_LANTERN"), facingSWNE(data));
        case 92: case 93: return of("REPEATER");
        case 95: return of(COLORS[data & 15] + "_STAINED_GLASS");
        case 96: return trapdoor("OAK_TRAPDOOR", data);
        case 98: {
            String[] bricks = { "STONE_BRICKS", "MOSSY_STONE_BRICKS", "CRACKED_STONE_BRICKS", "CHISELED_STONE_BRICKS" };
            return of(bricks[Math.min(data, 3)]);
        }
        case 99: return of("BROWN_MUSHROOM_BLOCK");
        case 100: return of("RED_MUSHROOM_BLOCK");
        case 101: return of("IRON_BARS");
        case 102: return of("GLASS_PANE");
        case 103: return of("MELON");
        case 104: case 105: {
            BlockData d = of(id == 104 ? "PUMPKIN_STEM" : "MELON_STEM");
            if (d instanceof Ageable) ((Ageable) d).setAge(Math.min(data, 7));
            return d;
        }
        case 106: {
            BlockData d = of("VINE");
            if (d instanceof MultipleFacing) {
                MultipleFacing vine = (MultipleFacing) d;
                if ((data & 1) != 0) vine.setFace(BlockFace.SOUTH, true);
                if ((data & 2) != 0) vine.setFace(BlockFace.WEST, true);
                if ((data & 4) != 0) vine.setFace(BlockFace.NORTH, true);
                if ((data & 8) != 0) vine.setFace(BlockFace.EAST, true);
                if (!vine.hasFace(BlockFace.SOUTH) && !vine.hasFace(BlockFace.WEST) && !vine.hasFace(BlockFace.NORTH)
                        && !vine.hasFace(BlockFace.EAST)) vine.setFace(BlockFace.NORTH, true);
            }
            return d;
        }
        case 107: {
            BlockData d = directional(of("OAK_FENCE_GATE"), facingSWNE(data));
            if (d instanceof Openable) ((Openable) d).setOpen((data & 4) != 0);
            return d;
        }
        case 108: return stairs("BRICK_STAIRS", data);
        case 109: return stairs("STONE_BRICK_STAIRS", data);
        case 110: return of("MYCELIUM");
        case 111: return of("LILY_PAD");
        case 112: return of("NETHER_BRICKS");
        case 113: return of("NETHER_BRICK_FENCE");
        case 114: return stairs("NETHER_BRICK_STAIRS", data);
        case 115: {
            BlockData d = of("NETHER_WART");
            if (d instanceof Ageable) ((Ageable) d).setAge(Math.min(data, 3));
            return d;
        }
        case 116: return of("ENCHANTING_TABLE");
        case 117: return of("BREWING_STAND");
        case 118: return of("CAULDRON");
        case 121: return of("END_STONE");
        case 122: return of("DRAGON_EGG");
        case 123: case 124: return of("REDSTONE_LAMP");
        case 125: return of(WOODS[Math.min(data & 7, 5)] + "_PLANKS");
        case 126: return slab(WOODS[Math.min(data & 7, 5)] + "_SLAB", (data & 8) != 0);
        case 127: {
            BlockData d = of("COCOA");
            if (d instanceof Ageable) ((Ageable) d).setAge(Math.min(data >> 2, 2));
            if (d instanceof Directional) ((Directional) d).setFacing(facingSWNE(data));
            return d;
        }
        case 128: return stairs("SANDSTONE_STAIRS", data);
        case 129: return of("EMERALD_ORE");
        case 130: return of("TRIPWIRE_HOOK");
        case 131: return of("TRIPWIRE");
        case 132: case 137: return of("COMMAND_BLOCK");
        case 133: return of("EMERALD_BLOCK");
        case 134: return stairs("SPRUCE_STAIRS", data);
        case 135: return stairs("BIRCH_STAIRS", data);
        case 136: return stairs("JUNGLE_STAIRS", data);
        case 138: return of("BEACON");
        case 139: return of(data == 1 ? "MOSSY_COBBLESTONE_WALL" : "COBBLESTONE_WALL");
        case 140: return of("FLOWER_POT");
        case 141: case 142: {
            BlockData d = of(id == 141 ? "CARROTS" : "POTATOES");
            if (d instanceof Ageable) ((Ageable) d).setAge(Math.min(data, 7));
            return d;
        }
        case 143: return of("OAK_BUTTON");
        case 144: return of("SKELETON_SKULL");
        case 145: return directional(of("ANVIL"), facingSWNE(data));
        case 147: return of("LIGHT_WEIGHTED_PRESSURE_PLATE");
        case 148: return of("HEAVY_WEIGHTED_PRESSURE_PLATE");
        case 149: return of("COMPARATOR");
        case 150: return of("DAYLIGHT_DETECTOR");
        case 151: return of("REDSTONE_BLOCK");
        case 152: return of("NETHER_QUARTZ_ORE");
        case 153: return directional(of("HOPPER"), data == 0 ? BlockFace.DOWN : facingNESW(data));
        case 154: {
            if (data == 1) return of("CHISELED_QUARTZ_BLOCK");
            if (data >= 2) {
                BlockData d = of("QUARTZ_PILLAR");
                if (d instanceof Orientable) ((Orientable) d).setAxis(data == 3 ? org.bukkit.Axis.X : data == 4 ? org.bukkit.Axis.Z : org.bukkit.Axis.Y);
                return d;
            }
            return of("QUARTZ_BLOCK");
        }
        case 155: return stairs("QUARTZ_STAIRS", data);
        case 156: return stairs("QUARTZ_STAIRS", data);
        case 157: return of("ACTIVATOR_RAIL");
        case 158: return directional(of("DROPPER"), data == 0 ? BlockFace.DOWN : data == 1 ? BlockFace.UP : facingNESW(data));
        case 159: return of(COLORS[data & 15] + "_TERRACOTTA");
        case 160: return of(COLORS[data & 15] + "_STAINED_GLASS_PANE");
        case 161: return of(data == 1 ? "DARK_OAK_LEAVES" : "ACACIA_LEAVES");
        case 162: return log(data == 1 ? "DARK_OAK" : "ACACIA", data);
        case 163: return stairs("ACACIA_STAIRS", data);
        case 164: return stairs("DARK_OAK_STAIRS", data);
        case 165: return of("SLIME_BLOCK");
        case 166: return of("BARRIER");
        case 167: return trapdoor("IRON_TRAPDOOR", data);
        case 168: case 170: {
            BlockData d = of("HAY_BLOCK");
            if (d instanceof Orientable) ((Orientable) d).setAxis(data == 4 ? org.bukkit.Axis.X : data == 8 ? org.bukkit.Axis.Z : org.bukkit.Axis.Y);
            return d;
        }
        case 171: return of(COLORS[data & 15] + "_CARPET");
        case 172: return of("TERRACOTTA");
        case 173: return of("COAL_BLOCK");
        case 174: return of("PACKED_ICE");
        case 175: {
            String[] tall = { "SUNFLOWER", "LILAC", "TALL_GRASS", "LARGE_FERN", "ROSE_BUSH", "PEONY" };
            return of(tall[Math.min(data & 7, 5)]);
        }
        case 176: case 177: return of("SPRIG");
        case 180: return stairs("RED_SANDSTONE_STAIRS", data);
        case 182: return slab("RED_SANDSTONE_SLAB", (data & 8) != 0);
        case 183: return stairs("SPRUCE_STAIRS", data);
        case 184: return stairs("BIRCH_STAIRS", data);
        case 185: return stairs("JUNGLE_STAIRS", data);
        case 186: return stairs("ACACIA_STAIRS", data);
        case 187: return stairs("DARK_OAK_STAIRS", data);
        default: return of("STONE");
        }
    }
}
