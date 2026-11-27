package net.satisfy.griffins_and_roosts.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;

public final class StormWind {
    private StormWind() {
    }

    public static float strength(Entity entity) {
        Level level = entity.level();
        if (!PlatformHelper.enableStormWinds() || !level.isThundering()) {
            return 0.0F;
        }
        BlockPos pos = entity.blockPosition();
        if (!level.canSeeSky(pos) || level.getBiome(pos).value().getPrecipitationAt(pos) != Biome.Precipitation.RAIN) {
            return 0.0F;
        }
        return level.getThunderLevel(1.0F);
    }

    public static Vec3 direction(Level level) {
        double time = level.getGameTime();
        double angle = time * 0.0004 + Math.sin(time * 0.0013) * 1.2;
        return new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
    }

    public static float gust(Entity entity) {
        double time = entity.level().getGameTime() + entity.getId() * 37.0;
        return (float) Mth.clamp(0.55 + 0.45 * Math.sin(time * 0.09) * Math.sin(time * 0.023 + 2.0), 0.1, 1.0);
    }

    public static float wobble(Entity entity) {
        double time = entity.level().getGameTime() + entity.getId() * 11.0;
        return (float) (Math.sin(time * 0.37) * Math.sin(time * 0.11 + 1.0));
    }
}
