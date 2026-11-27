package net.satisfy.griffins_and_roosts.core.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;

final class RouteFlight {
    private static final int TAKEOFF = 0;
    private static final int CRUISE = 1;
    private static final int CIRCLE = 2;
    private static final int TRICK_NONE = 0;
    private static final int TRICK_ROLL = 1;
    private static final int TRICK_LOOP = 2;

    private static final int TAKEOFF_TICKS = 90;
    private static final double TAKEOFF_HEIGHT = 14.0;
    private static final double TAKEOFF_RADIUS = 5.0;
    private static final double TAKEOFF_CLIMB = 0.35;
    private static final double CIRCLE_RADIUS = 10.0;
    private static final double CIRCLE_START = 26.0;
    private static final double CIRCLE_MIN_ROUTE = 60.0;
    private static final double CIRCLE_MIN_HEIGHT = 6.0;
    private static final int FLAP_CYCLE = 140;
    private static final int FLAP_PART = 40;
    private static final int FLAP_EVERY = 12;
    private static final int TAKEOFF_FLAP_EVERY = 8;
    private static final double FLAP_LIFT = 0.08;
    private static final double GLIDE_SINK = 0.04;
    private static final double WEAVE_SPEED = 0.025;
    private static final double WEAVE_ANGLE = 0.2;
    private static final double DIVE_LOOKAHEAD = 20.0;
    private static final double DIVE_DROP = 16.0;
    private static final double DIVE_DEPTH = 30.0;
    private static final int DIVE_TICKS = 30;
    private static final int DIVE_STEEP_TICKS = 18;
    private static final int DIVE_COOLDOWN = 600;
    private static final double DIVE_SINK = 0.9;
    private static final double DIVE_SPEED = 1.4;
    private static final int SKIM_TICKS = 100;
    private static final int SKIM_COOLDOWN = 900;
    private static final double SKIM_HEIGHT = 1.2;
    private static final double SKIM_MIN_ROUTE = 60.0;
    private static final double CLOUD_HEIGHT = 194.0;
    private static final int CLOUD_TICKS = 160;
    private static final int CLOUD_COOLDOWN = 4000;
    private static final int CLOUD_CHANCE = 400;
    private static final double CLOUD_MIN_ROUTE = 300.0;
    private static final double RAIN_DROP = 6.0;
    private static final double STORM_PUSH = 0.06;
    private static final int ROLL_TICKS = 24;
    private static final int LOOP_TICKS = 40;
    private static final int TRICK_CHANCE = 300;
    private static final int TRICK_COOLDOWN = 400;
    private static final int TRICK_COOLDOWN_PER_TIER = 60;
    private static final double TRICK_MIN_ROUTE = 50.0;
    private static final int VILLAGE_CHECK = 40;
    private static final int VILLAGE_COOLDOWN = 2400;
    private static final int COMPANION_CHECK = 100;
    private static final int COMPANION_TICKS = 200;
    private static final int COMPANION_COOLDOWN = 3000;
    private static final double COMPANION_RANGE = 40.0;
    private static final double COMPANION_SIDE = 7.0;
    private static final double COMPANION_MAX_SPEED = 1.2;
    private static final float MAX_BANK = 40.0F;
    private static final float BANK_PER_DEGREE = 6.0F;
    private static final float BANK_RESPONSE = 0.2F;

    private final Griffin griffin;
    private int ticks;
    private int phase = TAKEOFF;
    private Vec3 origin;
    private double routeLength = -1.0;
    private double circleTurned;
    private double lastCircleAngle = Double.NaN;
    private boolean circled;
    private int trick;
    private int trickTicks;
    private int trickCooldown = TRICK_COOLDOWN;
    private int diveTicks;
    private int diveCooldown;
    private int skimTicks;
    private int skimCooldown;
    private double skimY;
    private int cloudTicks;
    private int cloudCooldown;
    private int villageCooldown;
    @Nullable
    private Griffin companion;
    private int companionTicks;
    private int companionCooldown;
    private float lastYaw = Float.NaN;
    private float bank;
    private boolean gliding;
    private Vec3 trickHeading = Vec3.ZERO;

    RouteFlight(Griffin griffin, boolean takeoff) {
        this.griffin = griffin;
        this.origin = griffin.position();
        this.phase = takeoff ? TAKEOFF : CRUISE;
    }

    static final class Steer {
        Vec3 heading;
        double desiredY;
        double climbBias;
        double speed = 1.0;
        double sink = 1.0;
        @Nullable
        Vec3 forced;
    }

    boolean isGliding() {
        return gliding;
    }

    Steer steer(ServerLevel level, Vec3 pos, Vec3 goal, Vec3 heading, double horizontal, double desiredY, boolean landing) {
        ticks++;
        countDown();
        if (routeLength < 0.0) {
            routeLength = horizontal;
        }
        Steer steer = new Steer();
        steer.heading = heading;
        steer.desiredY = desiredY;
        gliding = false;
        if (phase == TAKEOFF && (ticks > TAKEOFF_TICKS || pos.y >= origin.y + TAKEOFF_HEIGHT || horizontal < CIRCLE_START)) {
            phase = CRUISE;
        }
        if (phase == CRUISE && !circled && routeLength >= CIRCLE_MIN_ROUTE && horizontal < CIRCLE_START) {
            phase = CIRCLE;
        }
        if (phase == TAKEOFF) {
            steer.heading = around(pos, origin, TAKEOFF_RADIUS, heading);
            steer.climbBias = TAKEOFF_CLIMB;
            steer.speed = 0.6;
            if (ticks % TAKEOFF_FLAP_EVERY == 0) {
                griffin.routeFlap(level);
            }
            return steer;
        }
        if (phase == CIRCLE) {
            circle(pos, goal, steer);
            steer.desiredY = Math.max(goal.y + CIRCLE_MIN_HEIGHT, desiredY);
            return steer;
        }
        if (landing) {
            if (horizontal < 6.0 && ticks % 10 == 0) {
                griffin.routeFlap(level);
            }
            return steer;
        }
        cruise(level, pos, horizontal, steer);
        return steer;
    }

    private void countDown() {
        if (trickCooldown > 0) {
            trickCooldown--;
        }
        if (diveCooldown > 0) {
            diveCooldown--;
        }
        if (skimCooldown > 0) {
            skimCooldown--;
        }
        if (cloudCooldown > 0) {
            cloudCooldown--;
        }
        if (villageCooldown > 0) {
            villageCooldown--;
        }
        if (companionCooldown > 0) {
            companionCooldown--;
        }
    }

    private static Vec3 around(Vec3 pos, Vec3 center, double radius, Vec3 fallback) {
        Vec3 radial = new Vec3(pos.x - center.x, 0.0, pos.z - center.z);
        double distance = radial.length();
        if (distance < 0.5) {
            return fallback;
        }
        Vec3 out = radial.scale(1.0 / distance);
        Vec3 tangent = new Vec3(-out.z, 0.0, out.x);
        return tangent.add(out.scale((radius - distance) * 0.2)).normalize();
    }

    private void circle(Vec3 pos, Vec3 goal, Steer steer) {
        steer.heading = around(pos, goal, CIRCLE_RADIUS, steer.heading);
        steer.speed = 0.8;
        gliding = true;
        double angle = Math.atan2(pos.z - goal.z, pos.x - goal.x);
        if (!Double.isNaN(lastCircleAngle)) {
            circleTurned += Math.abs(Mth.wrapDegrees((angle - lastCircleAngle) * Mth.RAD_TO_DEG));
        }
        lastCircleAngle = angle;
        if (circleTurned >= 360.0) {
            circled = true;
            phase = CRUISE;
        }
    }

    private void cruise(ServerLevel level, Vec3 pos, double horizontal, Steer steer) {
        double weave = Math.sin(ticks * WEAVE_SPEED) * WEAVE_ANGLE;
        steer.heading = steer.heading.yRot((float) weave);
        if (trick == TRICK_NONE) {
            int cycle = ticks % FLAP_CYCLE;
            if (cycle < FLAP_PART) {
                steer.climbBias += FLAP_LIFT;
                if (cycle % FLAP_EVERY == 0) {
                    griffin.routeFlap(level);
                }
            } else {
                steer.climbBias -= GLIDE_SINK;
                gliding = true;
            }
        }
        if (level.isRainingAt(griffin.blockPosition())) {
            steer.desiredY -= RAIN_DROP;
        }
        dive(level, pos, steer);
        skim(level, pos, horizontal, steer);
        clouds(level, pos, horizontal, steer);
        trick(level, pos, horizontal, steer);
        village(level);
        companion(level, pos, steer.heading);
    }

    private int ground(Level level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
    }

    private void dive(ServerLevel level, Vec3 pos, Steer steer) {
        if (diveTicks <= 0 && diveCooldown <= 0 && trick == TRICK_NONE && ticks % 10 == 0) {
            Vec3 ahead = pos.add(steer.heading.scale(DIVE_LOOKAHEAD));
            if (level.hasChunkAt(BlockPos.containing(ahead))) {
                int here = ground(level, pos.x, pos.z);
                int there = ground(level, ahead.x, ahead.z);
                if (there < here - DIVE_DROP && pos.y - there > DIVE_DEPTH) {
                    diveTicks = DIVE_TICKS;
                    diveCooldown = DIVE_COOLDOWN;
                    level.playSound(null, griffin.getX(), griffin.getY(), griffin.getZ(), SoundEvents.PHANTOM_SWOOP, griffin.getSoundSource(), 0.8F, 1.2F);
                }
            }
        }
        if (diveTicks > 0) {
            diveTicks--;
            gliding = true;
            if (diveTicks > DIVE_TICKS - DIVE_STEEP_TICKS) {
                steer.climbBias = -DIVE_SINK;
                steer.sink = 2.0;
                steer.speed = DIVE_SPEED;
            }
        }
    }

    private void skim(ServerLevel level, Vec3 pos, double horizontal, Steer steer) {
        if (skimTicks <= 0 && skimCooldown <= 0 && horizontal > SKIM_MIN_ROUTE && ticks % 20 == 0) {
            int surface = ground(level, pos.x, pos.z);
            Vec3 ahead = pos.add(steer.heading.scale(16.0));
            if (isWater(level, pos.x, surface - 1, pos.z) && isWater(level, ahead.x, ground(level, ahead.x, ahead.z) - 1, ahead.z)) {
                skimTicks = SKIM_TICKS;
                skimCooldown = SKIM_COOLDOWN;
                skimY = surface + SKIM_HEIGHT;
            }
        }
        if (skimTicks <= 0) {
            return;
        }
        skimTicks--;
        int surface = ground(level, pos.x, pos.z);
        if (!isWater(level, pos.x, surface - 1, pos.z)) {
            skimTicks = 0;
            return;
        }
        skimY = surface + SKIM_HEIGHT;
        steer.desiredY = skimY;
        steer.sink = 1.5;
        if (pos.y - surface < 3.0) {
            gliding = true;
            Vec3 behind = pos.subtract(steer.heading.scale(1.5));
            level.sendParticles(ParticleTypes.SPLASH, behind.x, surface + 0.1, behind.z, 6, 0.4, 0.05, 0.4, 0.1);
            if (ticks % 6 == 0) {
                level.sendParticles(ParticleTypes.BUBBLE_POP, behind.x, surface + 0.1, behind.z, 3, 0.3, 0.0, 0.3, 0.02);
            }
        }
    }

    private static boolean isWater(Level level, double x, int y, double z) {
        return level.getFluidState(BlockPos.containing(x, y, z)).is(FluidTags.WATER);
    }

    private void clouds(ServerLevel level, Vec3 pos, double horizontal, Steer steer) {
        if (level.dimension() != Level.OVERWORLD) {
            return;
        }
        if (cloudTicks <= 0 && cloudCooldown <= 0 && horizontal > CLOUD_MIN_ROUTE && griffin.getRandom().nextInt(CLOUD_CHANCE) == 0 && level.canSeeSky(griffin.blockPosition())) {
            cloudTicks = CLOUD_TICKS;
            cloudCooldown = CLOUD_COOLDOWN;
        }
        if (cloudTicks > 0) {
            cloudTicks--;
            steer.desiredY = Math.max(steer.desiredY, Math.min(CLOUD_HEIGHT, level.getMaxBuildHeight() - 8));
        }
        if (Math.abs(pos.y - 192.0) < 5.0) {
            level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y + 1.0, pos.z, 8, 3.0, 1.0, 3.0, 0.01);
        }
    }

    private void trick(ServerLevel level, Vec3 pos, double horizontal, Steer steer) {
        int tier = griffin.bondTier();
        if (trick == TRICK_NONE && trickCooldown <= 0 && tier >= Griffin.TIER_TRUSTED && diveTicks <= 0 && skimTicks <= 0 && horizontal > TRICK_MIN_ROUTE && griffin.getRandom().nextInt(TRICK_CHANCE) == 0) {
            boolean loop = tier >= Griffin.TIER_BONDED && griffin.getRandom().nextInt(3) == 0 && clear(level, 6.0, 10.0);
            if (loop || clear(level, 4.0, 3.0)) {
                trick = loop ? TRICK_LOOP : TRICK_ROLL;
                trickTicks = loop ? LOOP_TICKS : ROLL_TICKS;
                trickHeading = steer.heading;
                trickCooldown = TRICK_COOLDOWN - tier * TRICK_COOLDOWN_PER_TIER;
                level.playSound(null, griffin.getX(), griffin.getY(), griffin.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, griffin.getSoundSource(), 0.7F, 1.2F);
                griffin.routeFlap(level);
            }
        }
        if (trick == TRICK_NONE) {
            return;
        }
        if (--trickTicks <= 0) {
            trick = TRICK_NONE;
            return;
        }
        gliding = true;
        if (trick == TRICK_LOOP) {
            double angle = loopAngle();
            double speed = griffin.flightSpeed() * 0.9;
            steer.heading = trickHeading;
            steer.forced = trickHeading.scale(Math.cos(angle) * speed).add(0.0, Math.sin(angle) * speed, 0.0);
        }
    }

    private double loopAngle() {
        return Mth.TWO_PI * (1.0 - (double) trickTicks / LOOP_TICKS);
    }

    private boolean clear(ServerLevel level, double side, double vertical) {
        AABB box = griffin.getBoundingBox().inflate(side, vertical, side);
        return !level.getBlockCollisions(null, box).iterator().hasNext();
    }

    private void village(ServerLevel level) {
        if (villageCooldown > 0 || ticks % VILLAGE_CHECK != 0) {
            return;
        }
        BlockPos below = BlockPos.containing(griffin.getX(), ground(level, griffin.getX(), griffin.getZ()), griffin.getZ());
        if (level.isVillage(below)) {
            villageCooldown = VILLAGE_COOLDOWN;
            griffin.routeCall(3.0F);
        }
    }

    private void companion(ServerLevel level, Vec3 pos, Vec3 heading) {
        if (companion == null) {
            if (companionCooldown > 0 || ticks % COMPANION_CHECK != 0) {
                return;
            }
            List<Griffin> wild = level.getEntitiesOfClass(Griffin.class, griffin.getBoundingBox().inflate(COMPANION_RANGE), other -> other != griffin && other.isAlive() && !other.isTamed() && !other.isBaby() && !other.isVehicle() && other.getState() == Griffin.FREE);
            if (wild.isEmpty()) {
                return;
            }
            companion = wild.get(griffin.getRandom().nextInt(wild.size()));
            companionTicks = COMPANION_TICKS;
            companionCooldown = COMPANION_COOLDOWN;
            companion.setNoGravity(true);
            companion.getNavigation().stop();
            companion.routeCall(1.5F);
        }
        Griffin other = companion;
        if (!other.isAlive() || other.distanceTo(griffin) > COMPANION_RANGE * 1.5 || --companionTicks <= 0) {
            releaseCompanion();
            return;
        }
        Vec3 side = new Vec3(-heading.z, 0.0, heading.x);
        Vec3 target = pos.add(side.scale(COMPANION_SIDE)).add(0.0, 1.0, 0.0);
        Vec3 move = target.subtract(other.position()).scale(0.2);
        if (move.length() > COMPANION_MAX_SPEED) {
            move = move.normalize().scale(COMPANION_MAX_SPEED);
        }
        other.setDeltaMovement(move);
        other.setPos(other.position().add(move));
        other.snapYaw(griffin.getYRot());
        other.resetFallDistance();
        if (ticks % FLAP_EVERY == 0) {
            other.routeFlap(level);
        }
    }

    void releaseCompanion() {
        if (companion != null) {
            companion.setNoGravity(false);
            companion.routeCall(1.2F);
            companion = null;
        }
    }

    Vec3 weather(Vec3 motion) {
        float storm = StormWind.strength(griffin);
        if (storm <= 0.0F) {
            return motion;
        }
        float gust = StormWind.gust(griffin);
        Vec3 wind = StormWind.direction(griffin.level()).scale(STORM_PUSH * storm * gust);
        return motion.add(wind.x, STORM_PUSH * 0.5 * storm * gust * StormWind.wobble(griffin), wind.z);
    }

    void orient(Vec3 motion) {
        float yaw = griffin.getYRot();
        float turn = Float.isNaN(lastYaw) ? 0.0F : Mth.wrapDegrees(yaw - lastYaw);
        lastYaw = yaw;
        float wanted = Mth.clamp(turn * BANK_PER_DEGREE, -MAX_BANK, MAX_BANK);
        bank += (wanted - bank) * BANK_RESPONSE;
        float pitch = (float) Mth.clamp(-motion.y * 45.0, -30.0, 40.0);
        float roll = bank;
        if (trick == TRICK_ROLL) {
            float progress = 1.0F - (float) trickTicks / ROLL_TICKS;
            roll += 360.0F * progress * progress * (3.0F - 2.0F * progress);
        } else if (trick == TRICK_LOOP) {
            pitch = (float) (-loopAngle() * Mth.RAD_TO_DEG);
        }
        griffin.setOrientation(Griffin.orientation(yaw, pitch, roll));
    }
}
