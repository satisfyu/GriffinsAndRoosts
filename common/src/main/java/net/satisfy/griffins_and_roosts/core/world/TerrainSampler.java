package net.satisfy.griffins_and_roosts.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;

public final class TerrainSampler {
    public static final int SAMPLES = 8;
    public static final int STEP = 16 / SAMPLES;
    private static final int MAX_WATER_DEPTH = 12;

    private TerrainSampler() {
    }

    public static void explore(ServerLevel level, BlockPos center, int radius, boolean overwrite) {
        RoostData data = RoostData.get(level.getServer());
        ChunkPos middle = new ChunkPos(center);
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int cx = middle.x + dx;
                int cz = middle.z + dz;
                if (!level.hasChunk(cx, cz)) {
                    continue;
                }
                ChunkPos chunk = new ChunkPos(cx, cz);
                if (overwrite || !data.hasTerrain(level.dimension(), chunk.toLong())) {
                    data.putTerrain(level.dimension(), chunk.toLong(), sample(level, chunk));
                }
            }
        }
    }

    private static byte[] sample(ServerLevel level, ChunkPos chunk) {
        byte[] colors = new byte[SAMPLES * SAMPLES];
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < SAMPLES; i++) {
            for (int j = 0; j < SAMPLES; j++) {
                int x = chunk.getMinBlockX() + i * STEP;
                int z = chunk.getMinBlockZ() + j * STEP;
                int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
                pos.set(x, y, z);
                BlockState state = level.getBlockState(pos);
                MapColor color = state.getMapColor(level, pos);
                MapColor.Brightness brightness;
                if (color == MapColor.WATER) {
                    int depth = 0;
                    while (depth < MAX_WATER_DEPTH && level.getBlockState(pos.move(0, -1, 0)).getMapColor(level, pos) == MapColor.WATER) {
                        depth++;
                    }
                    brightness = depth > 6 ? MapColor.Brightness.LOW : depth > 2 ? MapColor.Brightness.NORMAL : MapColor.Brightness.HIGH;
                } else {
                    int northZ = z - STEP;
                    int northY = level.hasChunk(x >> 4, northZ >> 4) ? level.getHeight(Heightmap.Types.WORLD_SURFACE, x, northZ) - 1 : y;
                    brightness = y > northY ? MapColor.Brightness.HIGH : y < northY ? MapColor.Brightness.LOW : MapColor.Brightness.NORMAL;
                }
                colors[j * SAMPLES + i] = color == MapColor.NONE ? 0 : color.getPackedId(brightness);
            }
        }
        return colors;
    }
}
