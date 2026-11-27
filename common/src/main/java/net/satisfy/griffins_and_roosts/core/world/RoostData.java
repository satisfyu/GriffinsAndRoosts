package net.satisfy.griffins_and_roosts.core.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class RoostData extends SavedData {
    private static final String ID = "griffins_and_roosts_roosts";
    private static final Factory<RoostData> FACTORY = new Factory<>(RoostData::new, RoostData::load, null);

    private final Map<GlobalPos, String> roosts = new LinkedHashMap<>();
    private final Map<UUID, Set<GlobalPos>> discovered = new HashMap<>();
    private final Map<ResourceKey<Level>, Map<Long, byte[]>> terrain = new HashMap<>();
    private final Map<GlobalPos, CompoundTag> griffins = new HashMap<>();
    private final Set<GlobalPos> away = new HashSet<>();

    public record Roost(BlockPos pos, String name) {
    }

    public record TerrainChunk(long pos, byte[] colors) {
    }

    public static final int NO_GRIFFIN = 0;
    public static final int GRIFFIN_HOME = 1;
    public static final int GRIFFIN_AWAY = 2;
    private static final double SPAWN_HEIGHT = 1.4;

    public static @Nullable Griffin spawnGriffin(ServerLevel level, BlockPos roost) {
        RoostData data = get(level.getServer());
        GlobalPos global = GlobalPos.of(level.dimension(), roost);
        CompoundTag tag = data.griffins.get(global);
        if (tag == null) {
            return null;
        }
        Griffin griffin = EntityTypeRegistry.GRIFFIN.get().create(level);
        if (griffin == null) {
            return null;
        }
        griffin.load(tag);
        griffin.setHome(roost);
        griffin.markCared();
        griffin.moveTo(roost.getX() + 1.0, roost.getY() + SPAWN_HEIGHT, roost.getZ() + 0.5, griffin.getYRot(), 0.0F);
        data.griffins.remove(global);
        data.away.add(global);
        data.setDirty();
        level.addFreshEntity(griffin);
        return griffin;
    }

    public int griffinState(GlobalPos pos) {
        return griffins.containsKey(pos) ? GRIFFIN_HOME : away.contains(pos) ? GRIFFIN_AWAY : NO_GRIFFIN;
    }

    public @Nullable CompoundTag griffinTag(GlobalPos pos) {
        return griffins.get(pos);
    }

    public void storeGriffin(GlobalPos pos, CompoundTag tag) {
        griffins.put(pos, tag);
        away.remove(pos);
        setDirty();
    }

    public @Nullable GlobalPos nearestGriffinOf(UUID owner, GlobalPos from, int minBond) {
        GlobalPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Map.Entry<GlobalPos, CompoundTag> entry : griffins.entrySet()) {
            GlobalPos pos = entry.getKey();
            CompoundTag tag = entry.getValue();
            if (!pos.dimension().equals(from.dimension()) || !tag.hasUUID("Owner") || !tag.getUUID("Owner").equals(owner) || tag.getInt("Bond") < minBond) {
                continue;
            }
            double distance = pos.pos().distSqr(from.pos());
            if (distance < bestDistance) {
                bestDistance = distance;
                best = pos;
            }
        }
        return best;
    }

    public void clearAway(GlobalPos pos) {
        if (away.remove(pos)) {
            setDirty();
        }
    }

    public static RoostData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(FACTORY, ID);
    }

    public boolean isRoost(GlobalPos pos) {
        return roosts.containsKey(pos);
    }

    public String name(GlobalPos pos) {
        return roosts.getOrDefault(pos, "");
    }

    public void add(GlobalPos pos, String name) {
        roosts.put(pos, name);
        setDirty();
    }

    public void remove(GlobalPos pos) {
        griffins.remove(pos);
        away.remove(pos);
        if (roosts.remove(pos) != null) {
            discovered.values().forEach(set -> set.remove(pos));
            setDirty();
        }
    }

    public boolean discover(UUID player, GlobalPos pos) {
        boolean added = discovered.computeIfAbsent(player, id -> new LinkedHashSet<>()).add(pos);
        if (added) {
            setDirty();
        }
        return added;
    }

    public boolean hasDiscovered(UUID player, GlobalPos pos) {
        return discovered.getOrDefault(player, Set.of()).contains(pos);
    }

    public List<Roost> discoveredIn(UUID player, ResourceKey<Level> dimension) {
        List<Roost> result = new ArrayList<>();
        for (GlobalPos pos : discovered.getOrDefault(player, Set.of())) {
            if (pos.dimension().equals(dimension) && roosts.containsKey(pos)) {
                result.add(new Roost(pos.pos(), roosts.get(pos)));
            }
        }
        return result;
    }

    public boolean hasTerrain(ResourceKey<Level> dimension, long chunk) {
        return terrain.getOrDefault(dimension, Map.of()).containsKey(chunk);
    }

    public void putTerrain(ResourceKey<Level> dimension, long chunk, byte[] colors) {
        terrain.computeIfAbsent(dimension, key -> new HashMap<>()).put(chunk, colors);
        setDirty();
    }

    public List<TerrainChunk> terrainWithin(ResourceKey<Level> dimension, int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ, int limit) {
        List<TerrainChunk> result = new ArrayList<>();
        for (Map.Entry<Long, byte[]> entry : terrain.getOrDefault(dimension, Map.of()).entrySet()) {
            int x = ChunkPos.getX(entry.getKey());
            int z = ChunkPos.getZ(entry.getKey());
            if (x >= minChunkX && x <= maxChunkX && z >= minChunkZ && z <= maxChunkZ) {
                result.add(new TerrainChunk(entry.getKey(), entry.getValue()));
                if (result.size() >= limit) {
                    break;
                }
            }
        }
        return result;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag roostList = new ListTag();
        roosts.forEach((pos, name) -> {
            CompoundTag entry = writePos(pos);
            entry.putString("name", name);
            CompoundTag griffin = griffins.get(pos);
            if (griffin != null) {
                entry.put("griffin", griffin);
            }
            entry.putBoolean("away", away.contains(pos));
            roostList.add(entry);
        });
        tag.put("roosts", roostList);

        ListTag playerList = new ListTag();
        discovered.forEach((player, set) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("player", player);
            ListTag positions = new ListTag();
            set.forEach(pos -> positions.add(writePos(pos)));
            entry.put("roosts", positions);
            playerList.add(entry);
        });
        tag.put("discovered", playerList);

        ListTag terrainList = new ListTag();
        terrain.forEach((dimension, chunks) -> {
            CompoundTag entry = new CompoundTag();
            entry.putString("dimension", dimension.location().toString());
            ListTag chunkList = new ListTag();
            chunks.forEach((pos, colors) -> {
                CompoundTag chunk = new CompoundTag();
                chunk.putLong("pos", pos);
                chunk.putByteArray("colors", colors);
                chunkList.add(chunk);
            });
            entry.put("chunks", chunkList);
            terrainList.add(entry);
        });
        tag.put("terrain", terrainList);
        return tag;
    }

    private static RoostData load(CompoundTag tag, HolderLookup.Provider registries) {
        RoostData data = new RoostData();
        for (Tag element : tag.getList("roosts", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            GlobalPos pos = readPos(entry);
            data.roosts.put(pos, entry.getString("name"));
            if (entry.contains("griffin", Tag.TAG_COMPOUND)) {
                data.griffins.put(pos, entry.getCompound("griffin"));
            }
            if (entry.getBoolean("away")) {
                data.away.add(pos);
            }
        }
        for (Tag element : tag.getList("discovered", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            Set<GlobalPos> set = new LinkedHashSet<>();
            for (Tag pos : entry.getList("roosts", Tag.TAG_COMPOUND)) {
                set.add(readPos((CompoundTag) pos));
            }
            data.discovered.put(entry.getUUID("player"), set);
        }
        for (Tag element : tag.getList("terrain", Tag.TAG_COMPOUND)) {
            CompoundTag entry = (CompoundTag) element;
            ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(entry.getString("dimension")));
            Map<Long, byte[]> chunks = new HashMap<>();
            for (Tag chunk : entry.getList("chunks", Tag.TAG_COMPOUND)) {
                CompoundTag chunkTag = (CompoundTag) chunk;
                chunks.put(chunkTag.getLong("pos"), chunkTag.getByteArray("colors"));
            }
            data.terrain.put(dimension, chunks);
        }
        return data;
    }

    private static CompoundTag writePos(GlobalPos pos) {
        CompoundTag tag = new CompoundTag();
        tag.putString("dimension", pos.dimension().location().toString());
        tag.putLong("pos", pos.pos().asLong());
        return tag;
    }

    private static GlobalPos readPos(CompoundTag tag) {
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(tag.getString("dimension")));
        return GlobalPos.of(dimension, BlockPos.of(tag.getLong("pos")));
    }
}
