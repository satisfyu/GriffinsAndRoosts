package net.satisfy.griffins_and_roosts.core.entity;

import net.satisfy.griffins_and_roosts.core.network.GriffinRoostsNetworking;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.core.BlockPos;
import net.satisfy.griffins_and_roosts.core.network.RoostFlightsPayload;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ticks.ContainerSingleItem;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.world.SimpleMenuProvider;
import java.util.ArrayList;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import java.util.EnumSet;
import java.util.Optional;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.ChatFormatting;
import net.satisfy.griffins_and_roosts.core.menu.GriffinInventoryMenu;
import net.satisfy.griffins_and_roosts.core.item.GriffinRiderArmorItem;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.satisfy.griffins_and_roosts.core.registry.SoundEventRegistry;
import net.satisfy.griffins_and_roosts.core.registry.TriggerRegistry;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import net.satisfy.griffins_and_roosts.core.world.TerrainSampler;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

public class Griffin extends AbstractChestedHorse {
    public static final double BASE_FLIGHT_SPEED = 1.1;
    public static final int FREE = 0;
    public static final int CARRYING = 2;
    public static final int RETURNING = 3;
    public static final int DELIVERING = 4;
    public static final int BOARDING = 5;
    public static final int FETCHING = 6;
    public static final String SADDLE_KEY = "SaddleItem";
    public static final String CHEST_KEY = "ChestedHorse";
    private static final int LANTERN_LIGHT = 15;
    private static final double RIDER_SET_SPEED = 1.1;
    private static final int RIDER_SET_SLOW_FALL = 200;
    public static final String BOND_KEY = "Bond";
    private static final ResourceLocation ICON_FONT = GriffinRoosts.identifier("icons");
    public static final int MAX_BOND = 100;
    public static final int[] BOND_TIERS = {0, 25, 50, 80};
    private static final String[] BOND_NAMES = {"shy", "trusted", "bonded", "soulbound"};
    private static final int FEED_BOND = 2;
    private static final int FLIGHT_BOND = 1;
    private static final int DELIVERY_BOND = 2;
    private static final int HURT_BOND = -1;
    private static final double BOND_DISTANCE = 200.0;
    private static final long DAY_TICKS = 24000L;
    private static final int SOUL_LANTERN_LIGHT = 10;
    private static final int TOGETHER_BOARDING_TICKS = 300;
    private static final double PICKUP_RANGE = 8.0;
    private static final float FRONT_SEAT = 0.3F;
    private static final float BACK_SEAT = -0.55F;
    public static final int CHEST_RADIUS = 2;
    private static final double NOTICE_RANGE = 32.0;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> BOND = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Quaternionf> ORIENTATION = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.QUATERNION);
    private static final EntityDataAccessor<Boolean> GLIDING = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.BOOLEAN);
    private static final Quaternionf NO_ORIENTATION = new Quaternionf(0.0F, 0.0F, 0.0F, 0.0F);
    private static final float TILT_RESPONSE = 0.6F;
    private static final float TILT_FADE = 0.2F;
    private static final double TILT_PIVOT = 0.8;
    private final Quaternionf bodyOrientation = new Quaternionf();
    private final Quaternionf bodyOrientationO = new Quaternionf();
    private float tiltStrength;
    private float tiltStrengthO;
    @Nullable
    private Quaternionf pilotOrientation;
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.INT);
    public static final int VARIANT_BROWN = 0;
    public static final int VARIANT_GRAY = 1;
    public static final int VARIANT_WHITE = 2;
    public static final int VARIANT_DARK = 3;
    private static final int VARIANT_COUNT = 4;
    private static final EntityDataAccessor<Boolean> MISSING = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.BOOLEAN);
    public static final int TIER_TRUSTED = 1;
    public static final int TIER_BONDED = 2;
    public static final int TIER_SOULBOUND = 3;
    private static final byte CELEBRATE_EVENT = 70;
    private static final byte SPOOK_EVENT = 80;
    private static final byte FLAP_EVENT = 81;
    private static final float GLIDE_FADE = 0.05F;
    private static final int SPOOK_TICKS = 20;
    private static final int LIGHTNING_RARITY = 400;
    private static final int LIGHTNING_MIN_DISTANCE = 10;
    private static final int LIGHTNING_MAX_DISTANCE = 20;
    private static final int SPOOK_SLOW_FALL = 100;
    private static final int STORM_CHASER_TICKS = 1200;
    private static final double GUST_PUSH = 0.05;
    private static final double GUST_WOBBLE = 0.035;
    private static final double STORM_GAIN = 0.012;
    private static final double STORM_BONUS = 0.5;
    private static final double SPOOK_KICK = 0.6;
    private static final double SPOOK_MOMENTUM_LOSS = 0.4;
    private static final int CELEBRATE_TICKS = 40;
    private static final long MISSING_TICKS = 2L * 24000L;
    private static final double CATCH_RANGE = 32.0;
    private static final float CATCH_FALL = 8.0F;
    private static final int CATCH_COOLDOWN = 200;
    private static final double GUARD_RANGE = 16.0;
    private static final int GUARD_MEMORY = 100;
    private static final float GUARD_DAMAGE = 6.0F;
    private static final int GUARD_COOLDOWN = 20;
    private static final int FAVORITE_BOND = 8;
    private static final int DAILY_FEED_BOND = 16;
    private static final int GREET_AFTER = 1200;
    private static final double GREET_RANGE = 16.0;
    private static final double AWAY_RANGE = 48.0;
    private Item favorite;
    private boolean favoriteKnown;
    private long favoriteDay = -1L;
    private long feedDay = -1L;
    private int feedBondToday;
    private int ownerAwayTicks = GREET_AFTER;
    private int celebrateTicks;
    private static final byte WARN_EVENT = 71;
    private static final int WARN_TICKS = 40;
    private static final double WARN_RANGE = 8.0;
    private static final int WARN_COOLDOWN = 100;
    private int warnTicks;
    private int warnCooldown;
    @Nullable
    private Player warnTarget;
    private static final byte FEED_EVENT = 69;
    public static final int FEED_TICKS = 40;
    private static final float FEED_CATCH = 0.6F;
    private static final EntityDataAccessor<ItemStack> FEED_ITEM = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.ITEM_STACK);
    private int feedTicks;
    private int dustTicks;
    private float riderLift;
    private float riderForward;
    private float riderPitch;
    private float riderRoll;
    private int catchCooldown;
    private int guardCooldown;
    private static final TicketType<ChunkPos> FLIGHT_TICKET = TicketType.create("griffins_and_roosts_flight", Comparator.comparingLong(ChunkPos::toLong), 100);
    private static final double TAKE_OFF_SPEED = 0.6;
    private static final double TAKE_OFF_RISE = 0.25;
    private static final double STEP_DROP = 1.5;
    private static final int STEP_AIR_TICKS = 10;
    private boolean flying;
    private int airTicks;
    private static final double CLIMB_SPEED = 0.5;
    private static final double MAX_MOMENTUM = 0.9;
    private static final float[] MOMENTUM_LIMITS = {0.3F, 0.5F, 0.8F, 1.0F};
    public static final int NO_MANEUVER = 0;
    public static final int LAUNCH = 1;
    public static final int STOP = 2;
    public static final int ROLL = 3;
    public static final int TURN = 4;
    private static final byte MANEUVER_EVENT = 71;
    private static final String[] MANEUVER_NAMES = {"none", "launch", "stop", "roll", "turn"};
    private static final int[] MANEUVER_TICKS = {0, 14, 12, 14, 30};
    private static final int[] MANEUVER_TIERS = {0, TIER_TRUSTED, 0, TIER_BONDED, TIER_BONDED};
    private static final float[] MANEUVER_COSTS = {0.0F, 0.0F, 0.0F, 0.15F, 0.3F};
    private static final int LAUNCH_CHARGE = 8;
    private static final int LAUNCH_COOLDOWN = 100;
    private static final double LAUNCH_SPEED = 1.5;
    private static final double LAUNCH_MOMENTUM = 0.25;
    private static final double ROLL_PUSH = 0.6;
    private int maneuver;
    private int maneuverTicks;
    private int pendingManeuver;
    private int launchCharge;
    private int launchCooldown;
    private int maneuverCooldown;
    private int shownManeuver;
    private int shownTicks;
    private static final double DIVE_GAIN = 0.04;
    private static final double RIDER_SET_DIVE = 1.5;
    private static final EntityDataAccessor<Optional<BlockPos>> HOME = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    private static final double CLIMB_COST = 0.06;
    private static final double MOMENTUM_DECAY = 0.004;
    private static final int FLAP_COOLDOWN = 30;
    private static final double FLAP_PUSH = 0.45;
    private static final double FLAP_LIFT = 0.35;
    private double momentum;
    private int spookTicks;
    @Nullable
    private RouteFlight routeFlight;
    private float glide;
    private float glideO;
    private int stormFlightTicks;
    private int flapCooldown;
    private boolean wasJumping;
    private static final double LOOKAHEAD = 40.0;
    private static final double OBSTACLE_CLEARANCE = 8.0;
    private static final double CRUISE_CLEARANCE = 16.0;
    private static final double MAX_CLIMB = 0.6;
    private static final double NEST_HEIGHT = 0.4;
    private static final int STUCK_TICKS = 40;
    private static final int GHOST_TICKS = 40;
    private static final double FINAL_APPROACH = 4.0;
    private static final int ROUTE_STALL_TICKS = 200;
    private static final double ROUTE_STALL_ARRIVE = 8.0;
    private static final double SINK_SPEED = -0.45;

    @Nullable
    private BlockPos homePos;
    @Nullable
    private BlockPos targetPos;
    @Nullable
    private UUID riderId;
    private final Set<UUID> offlineRiders = new HashSet<>();
    private int stuckTicks;
    private int ghostTicks;
    private BlockPos stallGoal;
    private double stallBest;
    private int stallTicks;
    private int boardingTicks;
    private int returnTicks;
    private static final int TAME_MOLT_TICKS = 6000;
    private static final int WILD_MOLT_TICKS = 12000;
    private static final int FEED_FEATHER_CHANCE = 25;
    private static final int GRIFFIN_FEED_FEATHER_CHANCE = 50;
    private static final float MEAT_HEAL = 4.0F;
    private static final float FEED_HEAL = 10.0F;
    private static final int GRIFFIN_FEED_BOND = 6;
    private int moltTicks = WILD_MOLT_TICKS + (int) (Math.random() * WILD_MOLT_TICKS);
    private static final int RETURN_FLIGHT_TICKS = 100;
    @Nullable
    private UUID callerId;
    @Nullable
    private BlockPos lightPos;
    private boolean summoned;
    private static final double SUMMON_RANGE = 160.0;
    private long lastCare = -1L;
    private double flownDistance;

    public static final int GADGET_NONE = 0;
    public static final int GADGET_CHEST = 1;
    public static final int GADGET_DISPENSER = 2;
    public static final int GADGET_CAULDRON = 3;
    public static final int UTILITY_NONE = 0;
    public static final int UTILITY_LANTERN = 1;
    public static final int UTILITY_BELL = 2;
    public static final int UTILITY_BRIDLE = 3;
    private static final String UTILITY_KEY = "Utility";
    private static final int BELL_CHANCE = 90;
    private static final float BRIDLE_HANDLING = 1.3F;
    public static final int GADGET_COOLDOWN = 5;
    private static final String LEGACY_GEAR_KEY = "Gear";
    private static final String BODY_KEY = "body_armor_item";
    private static final String DECORATION_KEY = "Decoration";
    private static final int DISPENSER_COLUMNS = 3;
    private static final int MAX_WATER = 12;
    private static final int REFILL_INTERVAL = 5;
    private static final int RAIN_INTERVAL = 100;
    private static final double REFILL_REACH = 2.0;
    private static final double MAX_DROP_MOTION = 2.0;
    private static final EntityDataAccessor<Integer> GADGET = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> WATER = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<ItemStack> GADGET_LOAD = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<ItemStack> UTILITY = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.ITEM_STACK);
    private boolean wasFlying;
    private static final EntityDataAccessor<ItemStack> DECORATION = SynchedEntityData.defineId(Griffin.class, EntityDataSerializers.ITEM_STACK);
    private final List<ItemStack> pendingDrops = new ArrayList<>();
    private static final int WATER_PER_LEVEL = 4;
    private static final double ANCHOR_BACK = 0.75;
    private static final double CHAIN_LENGTH = 1.2;
    private static final double CAULDRON_HEIGHT = 0.6;
    private static final double GROUND_REACH = 0.05;
    private static final double DRAG_FRICTION = 0.55;
    private static final double DUST_SPEED = 0.04;
    private static final double SPARK_SPEED = 0.2;
    private static final double CLANK_DISTANCE = 1.2;
    private static final double LAND_SPEED = 0.15;
    private static final int CLONK_COOLDOWN = 12;
    private static final float UPRIGHT_RESPONSE = 0.25F;
    private static final float DRAG_WOBBLE = 0.18F;
    private static final double SWING_DAMPING = 0.93;
    private static final double SWING_GRAVITY = 0.07;
    private static final double SWING_SNAP = 6.0;
    private static final double SPILL_SWING = 0.12;
    private static final float DRIP_CHANCE = 0.05F;
    @Nullable
    private Vec3 bob;
    private Vec3 bobO = Vec3.ZERO;
    private Vec3 anchorO = Vec3.ZERO;
    private static final float WATER_DRAG_RESPONSE = 0.12F;
    private static final float WATER_HANDLING_LOSS = 0.6F;
    private static final double WATER_SPEED_LOSS = 0.3;
    private float waterDrag;
    private boolean cauldronGrounded;
    private int clonkCooldown;
    private double dragged;
    private float upright;
    private float uprightO;
    private float dragWobble;
    private float dragWobbleO;
    private Vec3 serverMotion = Vec3.ZERO;
    @Nullable
    private Vec3 lastPosition;
    private int gadgetCooldown;
    private final List<UUID> reopenFor = new ArrayList<>();

    public Griffin(EntityType<? extends AbstractChestedHorse> type, Level level) {
        super(type, level);
    }

    public boolean isGearItem(ItemStack stack) {
        return gadgetOf(stack) != GADGET_NONE && gadgetBlocked(stack) == null;
    }

    public ItemStack getGear() {
        return getBodyArmorItem();
    }

    public ItemStack getDecoration() {
        return entityData.get(DECORATION);
    }

    public ItemStack getUtility() {
        return entityData.get(UTILITY);
    }

    public int utilityKind() {
        return utilityOf(getUtility());
    }

    public boolean isUtilityItem(ItemStack stack) {
        return utilityOf(stack) != UTILITY_NONE;
    }

    private static int utilityOf(ItemStack stack) {
        if (stack.is(Items.LANTERN) || stack.is(Items.SOUL_LANTERN)) {
            return UTILITY_LANTERN;
        }
        if (stack.is(Items.BELL)) {
            return UTILITY_BELL;
        }
        return stack.is(ObjectRegistry.GRIFFIN_BRIDLE.get()) ? UTILITY_BRIDLE : UTILITY_NONE;
    }

    private void setUtility(ItemStack stack) {
        boolean added = getUtility().isEmpty() && !stack.isEmpty();
        entityData.set(UTILITY, stack);
        if (added && tickCount > 0) {
            playSound(utilityOf(stack) == UTILITY_BELL ? SoundEvents.BELL_BLOCK : SoundEvents.ARMOR_EQUIP_CHAIN.value(), 0.6F, 1.2F);
        }
    }

    public Container getUtilityAccess() {
        return new ContainerSingleItem() {
            @Override
            public ItemStack getTheItem() {
                return getUtility();
            }

            @Override
            public void setTheItem(ItemStack stack) {
                if (!level().isClientSide) {
                    setUtility(stack);
                }
            }

            @Override
            public void setChanged() {
            }

            @Override
            public boolean stillValid(Player player) {
                return player.distanceToSqr(Griffin.this) < 64.0 && isAlive();
            }
        };
    }

    public boolean isLightOn() {
        return utilityKind() == UTILITY_LANTERN;
    }

    public boolean canRemoveGear() {
        return !(isVehicle() && isFlying()) && cargoEmpty();
    }

    private void onGearChanged() {
        if (level().isClientSide || isDeadOrDying()) {
            return;
        }
        int gadget = gadgetOf(getGear());
        if (gadget == getGadget()) {
            return;
        }
        int columns = getInventoryColumns();
        entityData.set(GADGET, gadget);
        setChest(gadget == GADGET_CHEST);
        if (gadget != GADGET_CAULDRON) {
            entityData.set(WATER, 0);
        }
        if (columns != getInventoryColumns()) {
            for (Player viewer : level().players()) {
                if (viewer.containerMenu instanceof GriffinInventoryMenu menu && menu.griffin() == this) {
                    reopenFor.add(viewer.getUUID());
                }
            }
            createInventory();
        }
        if (gadget != GADGET_NONE && tickCount > 0) {
            playChestEquipsSound();
        }
    }

    private static int gadgetOf(ItemStack stack) {
        if (stack.is(Items.CHEST)) {
            return GADGET_CHEST;
        }
        if (stack.is(Items.DISPENSER)) {
            return GADGET_DISPENSER;
        }
        return stack.is(Items.CAULDRON) ? GADGET_CAULDRON : GADGET_NONE;
    }

    @Nullable
    public Component gadgetBlocked(ItemStack stack) {
        int gadget = gadgetOf(stack);
        if (gadget == GADGET_NONE) {
            return null;
        }
        if (isVehicle() && isFlying()) {
            return Component.translatable("gui.griffins_and_roosts.gadget.land_first");
        }
        if (gadget == GADGET_DISPENSER && !hasBondTier(TIER_BONDED)) {
            return Component.translatable("gui.griffins_and_roosts.gadget.needs_bond", Component.translatable("bond.griffins_and_roosts." + BOND_NAMES[TIER_BONDED]));
        }
        return null;
    }

    public int getGadget() {
        return entityData.get(GADGET);
    }

    public int getWater() {
        return entityData.get(WATER);
    }

    public ItemStack getGadgetLoad() {
        return entityData.get(GADGET_LOAD);
    }

    public ItemStack gadgetIcon() {
        return getGadget() == GADGET_NONE ? ItemStack.EMPTY : getGear().copyWithCount(1);
    }

    public int waterLevel() {
        return Mth.ceil(getWater() / (float) WATER_PER_LEVEL);
    }

    public Vec3 cauldronAnchor(float partialTick) {
        float yaw = Mth.rotLerp(partialTick, yBodyRotO, yBodyRot);
        Vec3 offset = new Vec3(0.0, 0.0, -ANCHOR_BACK * getScale()).yRot(-yaw * Mth.DEG_TO_RAD);
        if (tiltStrength(partialTick) > 0.0F) {
            offset = new Vec3(tilt(partialTick).transform(offset.toVector3f()));
        }
        return getPosition(partialTick).add(0.0, tiltPivot(), 0.0).add(offset);
    }

    @Nullable
    public Vec3 cauldronPosition(float partialTick) {
        return bob == null || !hangs() ? null : bobO.lerp(bob, partialTick);
    }

    public boolean hangs() {
        return getGadget() == GADGET_CAULDRON;
    }

    private double hangHeight() {
        return CAULDRON_HEIGHT;
    }

    public float handling() {
        float bridle = utilityKind() == UTILITY_BRIDLE ? BRIDLE_HANDLING : 1.0F;
        return bridle * (1.0F - WATER_HANDLING_LOSS * waterDrag);
    }

    public float cauldronUpright(float partialTick) {
        return Mth.lerp(partialTick, uprightO, upright);
    }

    public float cauldronWobble(float partialTick) {
        return Mth.lerp(partialTick, dragWobbleO, dragWobble);
    }

    private void swingTick() {
        if (!hangs()) {
            bob = null;
            waterDrag = 0.0F;
            return;
        }
        Vec3 anchor = cauldronAnchor(1.0F);
        if (bob == null || bob.distanceToSqr(anchor) > SWING_SNAP * SWING_SNAP) {
            Vec3 back = new Vec3(0.0, 0.0, -CHAIN_LENGTH * 0.7).yRot(-yBodyRot * Mth.DEG_TO_RAD);
            bob = anchor.add(back).add(0.0, -0.2, 0.0);
            bobO = bob;
            anchorO = anchor;
            cauldronGrounded = false;
            return;
        }
        if (clonkCooldown > 0) {
            clonkCooldown--;
        }
        double friction = cauldronGrounded ? DRAG_FRICTION : SWING_DAMPING;
        Vec3 swing = bob.subtract(bobO).multiply(friction, SWING_DAMPING, friction);
        Vec3 next = reel(anchor, bob.add(swing).add(0.0, -SWING_GRAVITY, 0.0));
        double fall = next.y - bob.y;
        BlockHitResult ground = cauldronGround(next);
        boolean grounded = ground != null;
        boolean filling = grounded && getGadget() == GADGET_CAULDRON && getWater() < MAX_WATER && level().getFluidState(ground.getBlockPos()).is(FluidTags.WATER);
        waterDrag = Mth.lerp(WATER_DRAG_RESPONSE, waterDrag, filling ? 1.0F : 0.0F);
        if (grounded) {
            next = reel(anchor, new Vec3(next.x, ground.getLocation().y + hangHeight(), next.z));
        }
        double wobble = next.subtract(bob).subtract(anchor.subtract(anchorO)).length();
        bobO = bob;
        bob = next;
        anchorO = anchor;
        Vec3 motion = bob.subtract(bobO);
        double speed = motion.horizontalDistance();
        uprightO = upright;
        upright = Mth.lerp(UPRIGHT_RESPONSE, upright, grounded ? 1.0F : 0.0F);
        dragWobbleO = dragWobble;
        dragWobble = grounded ? Mth.sin(tickCount * 1.3F) * (float) Math.min(speed, 1.0) * DRAG_WOBBLE : dragWobble * 0.7F;
        if (grounded) {
            dragEffects(ground, motion, speed, fall);
        } else if (cauldronGrounded && clonkCooldown <= 0) {
            clonkCooldown = CLONK_COOLDOWN;
            level().playLocalSound(bob.x, bob.y, bob.z, SoundEvents.CHAIN_HIT, getSoundSource(), 0.6F, 0.8F, false);
            spill(getWater() > 0 ? 6 : 0, motion);
        }
        cauldronGrounded = grounded;
        if (getWater() <= 0) {
            return;
        }
        if (wobble > SPILL_SWING) {
            spill(1, motion);
        } else if (!grounded && random.nextFloat() < DRIP_CHANCE) {
            level().addParticle(ParticleTypes.FALLING_WATER, bob.x + spread(0.4), bob.y - hangHeight(), bob.z + spread(0.4), 0.0, 0.0, 0.0);
        }
    }

    private static Vec3 reel(Vec3 anchor, Vec3 point) {
        Vec3 hang = point.subtract(anchor);
        return hang.lengthSqr() > CHAIN_LENGTH * CHAIN_LENGTH ? anchor.add(hang.normalize().scale(CHAIN_LENGTH)) : point;
    }

    @Nullable
    private BlockHitResult cauldronGround(Vec3 point) {
        double height = hangHeight();
        Vec3 from = point.add(0.0, height, 0.0);
        Vec3 to = point.add(0.0, -height - GROUND_REACH, 0.0);
        BlockHitResult hit = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.WATER, this));
        return hit.getType() == HitResult.Type.BLOCK ? hit : null;
    }

    private void dragEffects(BlockHitResult ground, Vec3 motion, double speed, double fall) {
        BlockState state = level().getBlockState(ground.getBlockPos());
        boolean water = !level().getFluidState(ground.getBlockPos()).isEmpty();
        double bottom = bob.y - hangHeight() + 0.05;
        if (!cauldronGrounded && fall < -LAND_SPEED && clonkCooldown <= 0) {
            clonkCooldown = CLONK_COOLDOWN;
            SoundEvent sound = water ? SoundEvents.GENERIC_SPLASH : SoundEvents.ANVIL_LAND;
            level().playLocalSound(bob.x, bob.y, bob.z, sound, getSoundSource(), water ? 0.4F : 0.15F, 1.5F, false);
            for (int i = 0; i < 12; i++) {
                dust(state, water, bottom, spread(0.3), 0.15, spread(0.3));
            }
            spill(getWater() > 0 ? 4 : 0, motion);
        }
        if (speed <= DUST_SPEED) {
            return;
        }
        int count = 1 + (int) Math.min(speed * 8.0, 4.0);
        for (int i = 0; i < count; i++) {
            dust(state, water, bottom, -motion.x * 0.3, 0.06, -motion.z * 0.3);
        }
        if (water) {
            return;
        }
        if (speed > SPARK_SPEED && state.is(BlockTags.MINEABLE_WITH_PICKAXE) && random.nextInt(3) == 0) {
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, bob.x + spread(0.4), bottom, bob.z + spread(0.4), -motion.x, 0.1, -motion.z);
        }
        dragged += speed;
        if (dragged > CLANK_DISTANCE) {
            dragged = 0.0;
            level().playLocalSound(bob.x, bob.y, bob.z, SoundEvents.CHAIN_STEP, getSoundSource(), 0.35F, 0.7F + random.nextFloat() * 0.3F, false);
        }
    }

    private void dust(BlockState state, boolean water, double bottom, double x, double y, double z) {
        level().addParticle(water ? ParticleTypes.SPLASH : new BlockParticleOption(ParticleTypes.BLOCK, state), bob.x + spread(0.6), bottom, bob.z + spread(0.6), x, y, z);
    }

    private void spill(int count, Vec3 motion) {
        for (int i = 0; i < count; i++) {
            level().addParticle(ParticleTypes.SPLASH, bob.x + spread(0.5), bob.y, bob.z + spread(0.5), motion.x, 0.1, motion.z);
            level().addParticle(ParticleTypes.FALLING_WATER, bob.x + spread(0.6), bob.y - 0.1, bob.z + spread(0.6), 0.0, 0.0, 0.0);
        }
    }

    private double spread(double width) {
        return (random.nextDouble() - 0.5) * width;
    }

    public boolean canUseGadget() {
        int gadget = getGadget();
        return canManeuver() && (gadget == GADGET_DISPENSER || gadget == GADGET_CAULDRON);
    }

    public void useGadget(ServerPlayer pilot) {
        if (gadgetCooldown > 0 || !canUseGadget() || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        gadgetCooldown = GADGET_COOLDOWN - 1;
        if (getGadget() == GADGET_DISPENSER) {
            GriffinGadgets.dispense(serverLevel, this, pilot, inventory, serverMotion);
        } else if (getWater() > 0) {
            entityData.set(WATER, getWater() - 1);
            GriffinGadgets.pour(serverLevel, this, pilot);
        }
    }

    private void gadgetTick(ServerLevel level) {
        serverMotion = lastPosition == null ? Vec3.ZERO : position().subtract(lastPosition);
        if (serverMotion.lengthSqr() > MAX_DROP_MOTION * MAX_DROP_MOTION) {
            serverMotion = serverMotion.normalize().scale(MAX_DROP_MOTION);
        }
        lastPosition = position();
        if (gadgetCooldown > 0) {
            gadgetCooldown--;
        }
        if (tickCount % REFILL_INTERVAL != 0) {
            return;
        }
        if (getGadget() == GADGET_CAULDRON && getWater() < MAX_WATER) {
            if (GriffinGadgets.overWater(level, this, REFILL_REACH)) {
                entityData.set(WATER, getWater() + 1);
                level.playSound(null, getX(), getY(), getZ(), SoundEvents.BUCKET_FILL, getSoundSource(), 0.5F, 1.0F + getWater() * 0.04F);
                level.sendParticles(ParticleTypes.SPLASH, getX(), getY() - 0.5, getZ(), 20, 0.7, 0.1, 0.7, 0.1);
            } else if (tickCount % RAIN_INTERVAL == 0 && level.isRainingAt(blockPosition().above())) {
                entityData.set(WATER, getWater() + 1);
            }
        }
        ItemStack load = ItemStack.EMPTY;
        if (getGadget() == GADGET_DISPENSER) {
            for (int i = 1; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (stack.isEmpty()) {
                    continue;
                }
                if (load.isEmpty()) {
                    load = stack.copy();
                } else if (ItemStack.isSameItemSameComponents(load, stack)) {
                    load.grow(stack.getCount());
                }
            }
        }
        if (!load.isEmpty()) {
            load.setCount(Math.min(load.getCount(), load.getMaxStackSize()));
        }
        if (!ItemStack.matches(load, getGadgetLoad())) {
            entityData.set(GADGET_LOAD, load);
        }
    }

    @Override
    public int getInventoryColumns() {
        return getGadget() == GADGET_DISPENSER ? DISPENSER_COLUMNS : super.getInventoryColumns();
    }

    private void reopenTick(ServerLevel level) {
        if (reopenFor.isEmpty()) {
            return;
        }
        for (UUID id : List.copyOf(reopenFor)) {
            if (level.getPlayerByUUID(id) instanceof ServerPlayer viewer && viewer.containerMenu == viewer.inventoryMenu) {
                reopenFor.remove(id);
                openCustomInventoryScreen(viewer);
            }
        }
        if (tickCount % 20 == 0) {
            reopenFor.clear();
        }
    }

    @Override
    protected void dropEquipment() {
        if (getGadget() == GADGET_CHEST) {
            setChest(false);
        }
        super.dropEquipment();
        if (!getUtility().isEmpty()) {
            spawnAtLocation(getUtility());
            entityData.set(UTILITY, ItemStack.EMPTY);
        }
        if (!getDecoration().isEmpty()) {
            spawnAtLocation(getDecoration());
            entityData.set(DECORATION, ItemStack.EMPTY);
        }
    }

    public static AttributeSupplier.Builder createAttributes() {
        return createBaseHorseAttributes()
                .add(Attributes.MAX_HEALTH, 40.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.JUMP_STRENGTH, 0.7)
                .add(Attributes.FLYING_SPEED, 0.6);
    }

    public static boolean checkGriffinSpawnRules(EntityType<Griffin> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return Mob.checkMobSpawnRules(type, level, spawnType, pos, random) && level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(STATE, FREE);
        builder.define(BOND, 0);
        builder.define(MISSING, false);
        builder.define(VARIANT, VARIANT_BROWN);
        builder.define(GADGET, GADGET_NONE);
        builder.define(WATER, 0);
        builder.define(UTILITY, ItemStack.EMPTY);
        builder.define(DECORATION, ItemStack.EMPTY);
        builder.define(GADGET_LOAD, ItemStack.EMPTY);
        builder.define(ORIENTATION, NO_ORIENTATION);
        builder.define(GLIDING, false);
        builder.define(HOME, Optional.empty());
        builder.define(FEED_ITEM, ItemStack.EMPTY);
    }

    public int getState() {
        return entityData.get(STATE);
    }

    private void setState(int state) {
        entityData.set(STATE, state);
    }

    public boolean isOnRoute() {
        int state = getState();
        return state == CARRYING || state == RETURNING || state == DELIVERING || state == FETCHING;
    }

    public boolean isOwnedBy(Player player) {
        return player.getUUID().equals(getOwnerUUID());
    }

    public void setHome(BlockPos roost) {
        homePos = roost.immutable();
    }

    public void storeInRoost(ServerLevel level, BlockPos roost) {
        ejectPassengers();
        homePos = roost.immutable();
        targetPos = null;
        riderId = null;
        callerId = null;
        setState(FREE);
        setNoAi(false);
        setNoGravity(false);
        noPhysics = false;
        setInvulnerable(false);
        setDeltaMovement(Vec3.ZERO);
        CompoundTag tag = new CompoundTag();
        saveWithoutId(tag);
        RoostData.get(level.getServer()).storeGriffin(GlobalPos.of(level.dimension(), roost), tag);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0, getZ(), 6, 0.4, 0.4, 0.4, 0.02);
        discard();
    }

    public void release(ServerLevel level) {
        if (homePos != null) {
            RoostData.get(level.getServer()).clearAway(GlobalPos.of(level.dimension(), homePos));
        }
        homePos = null;
        targetPos = null;
        setState(FREE);
        setNoAi(false);
        setNoGravity(false);
        noPhysics = false;
        setInvulnerable(false);
    }

    public void startFlight(ServerPlayer player, BlockPos target, boolean together) {
        player.stopRiding();
        targetPos = target.immutable();
        riderId = player.getUUID();
        leaveHome(player.serverLevel());
        player.startRiding(this, true);
        if (together) {
            boardingTicks = TOGETHER_BOARDING_TICKS;
            setState(BOARDING);
        } else {
            setState(CARRYING);
        }
    }

    public static void summon(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        BlockPos pickup = player.blockPosition();
        Griffin griffin = level.getEntitiesOfClass(Griffin.class, player.getBoundingBox().inflate(SUMMON_RANGE), candidate -> candidate.isOwnedBy(player) && candidate.hasBondTier(TIER_BONDED) && candidate.getState() == FREE && !candidate.isVehicle() && !candidate.isBaby())
                .stream().min(Comparator.comparingDouble(candidate -> candidate.distanceToSqr(player))).orElse(null);
        if (griffin == null) {
            GlobalPos roost = RoostData.get(level.getServer()).nearestGriffinOf(player.getUUID(), GlobalPos.of(level.dimension(), pickup), BOND_TIERS[TIER_BONDED]);
            if (roost != null) {
                griffin = RoostData.spawnGriffin(level, roost.pos());
            }
        }
        if (griffin == null) {
            BlockNotice.send(player, pickup, Component.translatable("notice.griffins_and_roosts.flare.no_griffin"));
            return;
        }
        griffin.summoned = true;
        griffin.fetch(level, pickup, player.getUUID());
        BlockNotice.send(player, pickup, Component.translatable("notice.griffins_and_roosts.roost.griffin_called"));
    }

    public static List<RoostFlightsPayload.Flight> flightsFor(ServerPlayer player) {
        List<RoostFlightsPayload.Flight> flights = new ArrayList<>();
        for (Entity entity : player.serverLevel().getAllEntities()) {
            if (!(entity instanceof Griffin griffin) || griffin.targetPos == null || griffin.hasPassenger(player)) {
                continue;
            }
            int state = griffin.getState();
            if (state != DELIVERING && state != FETCHING && state != RETURNING && state != CARRYING) {
                continue;
            }
            if (!griffin.isOwnedBy(player) && !player.getUUID().equals(griffin.callerId)) {
                continue;
            }
            flights.add(new RoostFlightsPayload.Flight(griffin.getId(), griffin.getX(), griffin.getZ(), griffin.targetPos, state, griffin.hasCustomName() ? griffin.getCustomName().getString() : ""));
        }
        return flights;
    }

    public void fetch(ServerLevel level, BlockPos pickup, UUID caller) {
        targetPos = pickup.immutable();
        callerId = caller;
        leaveHome(level);
        routeFlight = new RouteFlight(this, false);
        setState(FETCHING);
    }

    private void leaveHome(ServerLevel level) {
        routeFlight = new RouteFlight(this, true);
        setNoAi(true);
        setNoGravity(true);
        setInvulnerable(true);
    }

    public int seats(boolean doubleSaddle) {
        if (!isSaddled()) {
            return 0;
        }
        return doubleSaddle && !hasChest() && getGadget() != GADGET_DISPENSER ? 2 : 1;
    }

    public int boardingSecondsLeft() {
        return boardingTicks / 20;
    }

    public int getVariant() {
        return entityData.get(VARIANT);
    }

    public void setVariant(int variant) {
        entityData.set(VARIANT, Mth.clamp(variant, 0, VARIANT_COUNT - 1));
    }

    public int getBond() {
        return entityData.get(BOND);
    }

    private void setBond(int value) {
        entityData.set(BOND, Mth.clamp(value, 0, MAX_BOND));
    }

    public boolean isMissingOwner() {
        return entityData.get(MISSING);
    }

    public boolean hasBondTier(int tier) {
        return bondTier() >= tier;
    }

    public float feeding(float partialTick) {
        return feedTicks > 0 ? Mth.clamp(1.0F - (feedTicks - partialTick) / FEED_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    public void setRiderSway(float lift, float forward, float pitch, float roll) {
        riderLift = lift;
        riderForward = forward;
        riderPitch = pitch;
        riderRoll = roll;
    }

    public float riderLift() {
        return riderLift;
    }

    public float riderForward() {
        return riderForward;
    }

    public float riderPitch() {
        return riderPitch;
    }

    public float riderRoll() {
        return riderRoll;
    }

    public ItemStack feedItem() {
        return entityData.get(FEED_ITEM);
    }

    private void startFeeding(ItemStack food) {
        entityData.set(FEED_ITEM, food.copyWithCount(1));
        feedTicks = FEED_TICKS;
        level().broadcastEntityEvent(this, FEED_EVENT);
    }

    private void feedTick(ServerLevel level) {
        if (feedTicks <= 0) {
            return;
        }
        feedTicks--;
        if (feedTicks == Math.round(FEED_TICKS * (1.0F - FEED_CATCH))) {
            Vec3 look = Vec3.directionFromRotation(0.0F, yBodyRot);
            Vec3 beak = position().add(look.scale(1.7)).add(0.0, 2.9, 0.0);
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, feedItem()), beak.x, beak.y, beak.z, 8, 0.15, 0.1, 0.15, 0.05);
            playSound(SoundEvents.PARROT_EAT, 1.0F, 0.6F);
        }
        if (feedTicks == 0) {
            entityData.set(FEED_ITEM, ItemStack.EMPTY);
        }
    }

    private void bellTick() {
        boolean flyingNow = isFlying();
        if (utilityKind() == UTILITY_BELL) {
            boolean landed = wasFlying && !flyingNow;
            if (landed || flyingNow && random.nextInt(BELL_CHANCE) == 0) {
                playSound(SoundEvents.BELL_BLOCK, landed ? 0.7F : 0.4F, 1.3F + random.nextFloat() * 0.3F);
            }
        }
        wasFlying = flyingNow;
    }

    private void launchDust(ServerLevel level, float strength) {
        BlockPos.MutableBlockPos pos = blockPosition().mutable();
        BlockState ground = null;
        for (int i = 0; i < 5; i++) {
            BlockState state = level.getBlockState(pos.move(0, -1, 0));
            if (!state.isAir() && state.getRenderShape() != RenderShape.INVISIBLE) {
                ground = state;
                break;
            }
        }
        if (ground == null) {
            return;
        }
        BlockParticleOption dust = new BlockParticleOption(ParticleTypes.BLOCK, ground);
        double y = pos.getY() + 1.05;
        int count = Math.round(28 * strength);
        for (int i = 0; i < count; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = 0.6 + random.nextDouble() * 1.4;
            double dx = Math.cos(angle);
            double dz = Math.sin(angle);
            double speed = (0.25 + random.nextDouble() * 0.35) * strength;
            level.sendParticles(dust, getX() + dx * radius, y, getZ() + dz * radius, 0, dx * speed, 0.15 + random.nextDouble() * 0.2, dz * speed, 1.0);
        }
        level.sendParticles(ParticleTypes.POOF, getX(), y + 0.2, getZ(), Math.round(6 * strength), 1.2, 0.1, 1.2, 0.02);
    }

    public float warning(float partialTick) {
        return warnTicks > 0 ? Mth.clamp(1.0F - (warnTicks - partialTick) / WARN_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    private void warnTick(ServerLevel level) {
        if (warnCooldown > 0) {
            warnCooldown--;
        }
        if (warnTicks > 0) {
            warnTicks--;
            if (warnTarget != null && warnTarget.isAlive()) {
                getLookControl().setLookAt(warnTarget, 30.0F, 30.0F);
            }
            return;
        }
        warnTarget = null;
        if (warnCooldown > 0 || isTamed() || isBaby() || isFlying() || isVehicle() || feedTicks > 0 || tickCount % 10 != 0) {
            return;
        }
        Player intruder = level.getNearestPlayer(getX(), getY(), getZ(), WARN_RANGE, player -> !player.isSpectator() && !((Player) player).isCreative() && !isGriffinFeed(((Player) player).getMainHandItem()) && !isGriffinFeed(((Player) player).getOffhandItem()));
        if (intruder == null) {
            return;
        }
        warnTarget = intruder;
        warnTicks = WARN_TICKS;
        warnCooldown = WARN_COOLDOWN + random.nextInt(WARN_COOLDOWN);
        getNavigation().stop();
        level.broadcastEntityEvent(this, WARN_EVENT);
        playSound(SoundEventRegistry.GRIFFIN_WARN.get(), 1.2F, 0.9F + random.nextFloat() * 0.2F);
    }

    public float celebration(float partialTick) {
        return celebrateTicks > 0 ? Mth.clamp((celebrateTicks - partialTick) / CELEBRATE_TICKS, 0.0F, 1.0F) : 0.0F;
    }

    public static float tierProgress(int bond) {
        int tier = bondTier(bond);
        if (tier >= BOND_TIERS.length - 1) {
            return 1.0F;
        }
        return (bond - BOND_TIERS[tier]) / (float) (BOND_TIERS[tier + 1] - BOND_TIERS[tier]);
    }

    public static Component bondHearts(int bond) {
        int hearts = 5;
        int full = bondTier(bond) >= BOND_TIERS.length - 1 ? hearts : Mth.floor(tierProgress(bond) * hearts);
        return Component.literal("\ue000".repeat(full) + "\ue001".repeat(hearts - full)).withStyle(style -> style.withFont(ICON_FONT).withColor(ChatFormatting.WHITE));
    }

    public static int bondTier(int bond) {
        int tier = 0;
        for (int i = 0; i < BOND_TIERS.length; i++) {
            if (bond >= BOND_TIERS[i]) {
                tier = i;
            }
        }
        return tier;
    }

    public static Component bondName(int bond) {
        return Component.translatable("bond.griffins_and_roosts." + BOND_NAMES[bondTier(bond)]);
    }

    public int bondTier() {
        return isTamed() ? bondTier(getBond()) : 0;
    }

    public void markCared() {
        lastCare = level().getGameTime();
        entityData.set(MISSING, false);
    }

    public void addBond(int amount) {
        if (!isTamed() || amount == 0) {
            return;
        }
        int before = bondTier(getBond());
        setBond(getBond() + amount);
        if (amount > 0) {
            markCared();
        }
        int after = bondTier(getBond());
        if (after > before && level() instanceof ServerLevel serverLevel) {
            celebrate(serverLevel, after);
        } else if (after < before && getOwner() instanceof ServerPlayer owner && owner.distanceToSqr(this) < NOTICE_RANGE * NOTICE_RANGE) {
            BlockNotice.send(owner, blockPosition(), Component.translatable("message.griffins_and_roosts.griffin.bond_faded", bondName(getBond())));
        }
    }

    private void celebrate(ServerLevel level, int tier) {
        level.broadcastEntityEvent(this, CELEBRATE_EVENT);
        level.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.8, getZ(), 10, 0.8, 0.4, 0.8, 0.0);
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 1.2, getZ(), 30, 1.0, 0.8, 1.0, 0.08);
        level.playSound(null, getX(), getY(), getZ(), SoundEventRegistry.GRIFFIN_WING_FLAP.get(), getSoundSource(), 1.0F, 1.1F);
        level.playSound(null, getX(), getY(), getZ(), SoundEvents.PLAYER_LEVELUP, getSoundSource(), 0.8F, 1.2F);
        SoundEvent call = getAmbientSound();
        if (call != null) {
            level.playSound(null, getX(), getY(), getZ(), call, getSoundSource(), 1.5F, 1.0F);
        }
        TriggerRegistry.trigger(getOwner(), "bond_" + BOND_NAMES[tier]);
        if (getOwner() instanceof ServerPlayer owner && owner.distanceToSqr(this) < NOTICE_RANGE * NOTICE_RANGE) {
            BlockNotice.send(owner, blockPosition(), Component.translatable("notice.griffins_and_roosts.bond." + BOND_NAMES[tier]), List.of(Component.translatable("message.griffins_and_roosts.griffin.unlocked." + BOND_NAMES[tier]).withStyle(ChatFormatting.GREEN)));
        }
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == CELEBRATE_EVENT) {
            celebrateTicks = CELEBRATE_TICKS;
            return;
        }
        if (id == WARN_EVENT) {
            warnTicks = WARN_TICKS;
            return;
        }
        if (id == FEED_EVENT) {
            feedTicks = FEED_TICKS;
            return;
        }
        if (id == SPOOK_EVENT) {
            spookTicks = SPOOK_TICKS;
            return;
        }
        if (id == FLAP_EVENT) {
            flapCooldown = FLAP_COOLDOWN;
            return;
        }
        if (id > MANEUVER_EVENT && id <= MANEUVER_EVENT + TURN) {
            shownManeuver = id - MANEUVER_EVENT;
            shownTicks = MANEUVER_TICKS[shownManeuver];
            return;
        }
        super.handleEntityEvent(id);
    }


    private void neglectTick() {
        long now = level().getGameTime();
        if (lastCare < 0L || lastCare > now) {
            lastCare = now;
            return;
        }
        boolean missing = now - lastCare > MISSING_TICKS;
        if (missing != isMissingOwner()) {
            entityData.set(MISSING, missing);
        }
    }

    private void catchTick(ServerLevel level, ServerPlayer owner) {
        if (catchCooldown > 0) {
            catchCooldown--;
            return;
        }
        if (isVehicle() || isBaby() || owner.isPassenger() || owner.onGround() || owner.isFallFlying() || owner.getAbilities().flying || owner.fallDistance < CATCH_FALL || owner.distanceToSqr(this) > CATCH_RANGE * CATCH_RANGE) {
            return;
        }
        catchCooldown = CATCH_COOLDOWN;
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0, getZ(), 12, 0.6, 0.4, 0.6, 0.05);
        moveTo(owner.getX(), owner.getY() - 1.6, owner.getZ(), owner.getYRot(), 0.0F);
        setDeltaMovement(Vec3.ZERO);
        owner.resetFallDistance();
        if (isSaddled()) {
            owner.startRiding(this, true);
        } else {
            owner.setDeltaMovement(Vec3.ZERO);
            owner.hurtMarked = true;
            owner.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 100));
        }
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0, getZ(), 20, 0.8, 0.4, 0.8, 0.08);
        level.playSound(null, getX(), getY(), getZ(), SoundEventRegistry.GRIFFIN_WING_FLAP.get(), getSoundSource(), 1.0F, 1.0F);
        BlockNotice.send(owner, owner.blockPosition(), Component.translatable("notice.griffins_and_roosts.griffin.caught"));
    }

    private void guardTick(ServerPlayer owner) {
        if (guardCooldown > 0) {
            guardCooldown--;
        }
        LivingEntity attacker = owner.getLastHurtByMob();
        if (attacker == null || attacker == this || !attacker.isAlive() || isVehicle() || owner.tickCount - owner.getLastHurtByMobTimestamp() > GUARD_MEMORY || attacker.distanceToSqr(this) > GUARD_RANGE * GUARD_RANGE) {
            return;
        }
        if (attacker instanceof Player || attacker instanceof Griffin) {
            return;
        }
        getLookControl().setLookAt(attacker);
        if (distanceToSqr(attacker) > 6.0) {
            getNavigation().moveTo(attacker, 1.4);
        } else if (guardCooldown <= 0) {
            guardCooldown = GUARD_COOLDOWN;
            swing(InteractionHand.MAIN_HAND);
            attacker.hurt(damageSources().mobAttack(this), GUARD_DAMAGE);
            attacker.knockback(0.6, getX() - attacker.getX(), getZ() - attacker.getZ());
        }
    }

    private void trackFlight(Vec3 before) {
        flownDistance += Math.sqrt(position().distanceToSqr(before));
        while (flownDistance >= BOND_DISTANCE) {
            flownDistance -= BOND_DISTANCE;
            addBond(FLIGHT_BOND);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isRolling() && source.is(DamageTypeTags.IS_PROJECTILE)) {
            return false;
        }
        boolean hurt = super.hurt(source, amount);
        if (hurt && !level().isClientSide && isTamed() && isAlive()) {
            addBond(HURT_BOND);
        }
        return hurt;
    }

    public boolean hasDoubleSaddle() {
        return inventory.getItem(0).is(ObjectRegistry.DOUBLE_SADDLE.get());
    }

    public int seats() {
        return seats(hasDoubleSaddle());
    }

    public static boolean isSaddled(CompoundTag tag) {
        return tag.contains(SADDLE_KEY);
    }

    public static boolean hasDispenser(CompoundTag tag) {
        return tag.getCompound(BODY_KEY).getString("id").equals(BuiltInRegistries.ITEM.getKey(Items.DISPENSER).toString());
    }

    public static boolean hasTwoSeats(CompoundTag tag) {
        return !tag.getBoolean(CHEST_KEY) && !hasDispenser(tag) && tag.getCompound(SADDLE_KEY).getString("id").equals(ObjectRegistry.DOUBLE_SADDLE.getId().toString());
    }

    public double gearSpeed() {
        double base = getAttributeBaseValue(Attributes.MOVEMENT_SPEED);
        return base > 0.0 ? getAttributeValue(Attributes.MOVEMENT_SPEED) / base : 1.0;
    }

    public static double estimatedFlightSpeed(Player rider) {
        double speed = BASE_FLIGHT_SPEED * PlatformHelper.griffinFlightSpeedMultiplier();
        return GriffinRiderArmorItem.wearsFullSet(rider) ? speed * RIDER_SET_SPEED : speed;
    }

    double flightSpeed() {
        double speed = BASE_FLIGHT_SPEED * PlatformHelper.griffinFlightSpeedMultiplier() * gearSpeed();
        if (getFirstPassenger() instanceof Player rider && GriffinRiderArmorItem.wearsFullSet(rider)) {
            speed *= RIDER_SET_SPEED;
        }
        return speed;
    }

    @Override
    protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        if (!level().isClientSide && passenger instanceof Player rider && !rider.onGround() && GriffinRiderArmorItem.wearsFullSet(rider)) {
            rider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, RIDER_SET_SLOW_FALL));
        }
    }

    @Override
    public boolean canUseSlot(EquipmentSlot slot) {
        if (slot == EquipmentSlot.BODY) {
            return isAlive() && !isBaby() && isTamed();
        }
        return super.canUseSlot(slot);
    }

    @Override
    public boolean isBodyArmorItem(ItemStack stack) {
        return isGearItem(stack);
    }

    @Override
    public void setBodyArmorItem(ItemStack stack) {
        super.setBodyArmorItem(stack);
        setGuaranteedDrop(EquipmentSlot.BODY);
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        super.setItemSlot(slot, stack);
        if (slot == EquipmentSlot.BODY) {
            onGearChanged();
        }
    }

    @Override
    public void openCustomInventoryScreen(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || !isTamed() || !isOwnedBy(player) || isOnRoute() || getState() == BOARDING || (isVehicle() && !hasPassenger(player))) {
            return;
        }
        if (serverPlayer.containerMenu != serverPlayer.inventoryMenu) {
            serverPlayer.closeContainer();
        }
        int columns = getInventoryColumns();
        MenuRegistry.openExtendedMenu(serverPlayer, new SimpleMenuProvider((id, playerInventory, opener) -> new GriffinInventoryMenu(id, playerInventory, inventory, this, columns), getDisplayName()), buf -> {
            buf.writeVarInt(getId());
            buf.writeVarInt(columns);
        });
    }

    private int lanternLight() {
        if (!isLightOn()) {
            return 0;
        }
        return getUtility().is(Items.SOUL_LANTERN) ? SOUL_LANTERN_LIGHT : LANTERN_LIGHT;
    }

    private void lightTick(ServerLevel level) {
        int light = isAlive() ? lanternLight() : 0;
        BlockPos wanted = light > 0 ? BlockPos.containing(getX(), getY() + 1.0, getZ()) : null;
        if (wanted != null && wanted.equals(lightPos)) {
            return;
        }
        clearLight(level);
        if (wanted != null && level.getBlockState(wanted).isAir()) {
            level.setBlock(wanted, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, light), 3);
            lightPos = wanted;
        }
    }

    private void clearLight(ServerLevel level) {
        if (lightPos != null) {
            if (level.getBlockState(lightPos).is(Blocks.LIGHT)) {
                level.setBlock(lightPos, Blocks.AIR.defaultBlockState(), 3);
            }
            lightPos = null;
        }
    }

    @Override
    public void remove(RemovalReason reason) {
        if (level() instanceof ServerLevel serverLevel) {
            clearLight(serverLevel);
        }
        super.remove(reason);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().size() < seats();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity passenger, EntityDimensions dimensions, float partialTick) {
        Vec3 base = super.getPassengerAttachmentPoint(passenger, dimensions, partialTick);
        int index = getPassengers().indexOf(passenger);
        if (getPassengers().size() < 2 || index < 0) {
            return base;
        }
        float offset = index == 0 ? FRONT_SEAT : BACK_SEAT;
        return base.add(new Vec3(0.0, 0.0, offset).yRot(-getYRot() * Mth.DEG_TO_RAD));
    }

    public int deliver(ServerLevel level, BlockPos origin, BlockPos target) {
        Container source = findChest(level, origin);
        if (source == null) {
            return -1;
        }
        int moved = transfer(source, 0, inventory, 1);
        if (moved == 0) {
            return 0;
        }
        targetPos = target.immutable();
        riderId = null;
        leaveHome(level);
        setState(DELIVERING);
        return moved;
    }

    public static @Nullable Container findChest(ServerLevel level, BlockPos roost) {
        for (BlockPos pos : BlockPos.betweenClosed(roost.offset(-CHEST_RADIUS, -1, -CHEST_RADIUS), roost.offset(CHEST_RADIUS, 1, CHEST_RADIUS))) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof ChestBlock chest) {
                Container container = ChestBlock.getContainer(chest, state, level, pos, true);
                if (container != null) {
                    return container;
                }
            }
            if (level.getBlockEntity(pos) instanceof BarrelBlockEntity barrel) {
                return barrel;
            }
        }
        return null;
    }

    private static int transfer(Container from, int fromStart, Container to, int toStart) {
        int moved = 0;
        for (int i = fromStart; i < from.getContainerSize(); i++) {
            ItemStack stack = from.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            int before = stack.getCount();
            for (int j = toStart; j < to.getContainerSize() && !stack.isEmpty(); j++) {
                ItemStack existing = to.getItem(j);
                if (existing.isEmpty()) {
                    to.setItem(j, stack.copy());
                    stack.setCount(0);
                } else if (ItemStack.isSameItemSameComponents(existing, stack) && existing.getCount() < existing.getMaxStackSize()) {
                    int amount = Math.min(stack.getCount(), existing.getMaxStackSize() - existing.getCount());
                    existing.grow(amount);
                    stack.shrink(amount);
                }
            }
            moved += before - stack.getCount();
            from.setItem(i, stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
        if (moved > 0) {
            from.setChanged();
            to.setChanged();
        }
        return moved;
    }

    public boolean isFlying() {
        return flying;
    }

    private void updateFlying() {
        if (onGround() || isInWater()) {
            airTicks = 0;
            flying = false;
            return;
        }
        airTicks++;
        if (!flying) {
            flying = getDeltaMovement().y > TAKE_OFF_RISE || airTicks > STEP_AIR_TICKS || !groundBelow();
        }
    }

    private boolean groundBelow() {
        Vec3 from = position();
        Vec3 to = from.add(0.0, -STEP_DROP, 0.0);
        return level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this)).getType() == HitResult.Type.BLOCK;
    }

    public boolean hasManeuver(int id) {
        return id > NO_MANEUVER && id <= TURN && hasBondTier(MANEUVER_TIERS[id]);
    }

    public int getManeuver() {
        return maneuver;
    }

    public boolean startManeuver(int id) {
        if (!hasManeuver(id) || speedEffect() < MANEUVER_COSTS[id]) {
            return false;
        }
        momentum = id == STOP ? 0.0 : Math.max(0.0, momentum - MANEUVER_COSTS[id] * MAX_MOMENTUM * flightSpeed());
        maneuver = id;
        maneuverTicks = MANEUVER_TICKS[id];
        pendingManeuver = id;
        return true;
    }

    public void pushSideways(int side) {
        Vec3 right = new Vec3(-Mth.cos(getYRot() * Mth.DEG_TO_RAD), 0.0, -Mth.sin(getYRot() * Mth.DEG_TO_RAD));
        setDeltaMovement(getDeltaMovement().add(right.scale(ROLL_PUSH * side)));
    }

    public int pollManeuver() {
        int id = pendingManeuver;
        pendingManeuver = NO_MANEUVER;
        return id;
    }

    public void performManeuver(int id) {
        if (!hasManeuver(id) || maneuverCooldown > 0 || getState() != FREE || !(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        maneuver = id;
        maneuverTicks = MANEUVER_TICKS[id];
        maneuverCooldown = MANEUVER_TICKS[id] / 2;
        serverLevel.broadcastEntityEvent(this, (byte) (MANEUVER_EVENT + id));
        TriggerRegistry.trigger(getControllingPassenger(), "maneuver_" + MANEUVER_NAMES[id]);
        SoundEvent sound = id == ROLL ? SoundEvents.PLAYER_ATTACK_SWEEP : SoundEventRegistry.GRIFFIN_WING_FLAP.get();
        serverLevel.playSound(null, getX(), getY(), getZ(), sound, getSoundSource(), 0.7F, id == STOP ? 0.9F : 1.2F);
        if (id == LAUNCH) {
            launchDust(serverLevel, 1.0F);
            dustTicks = 8;
        } else if (id == STOP) {
            serverLevel.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0, getZ(), 10, 0.8, 0.4, 0.8, 0.05);
        }
    }

    public boolean isRolling() {
        return maneuver == ROLL;
    }

    public int shownManeuver() {
        return shownManeuver;
    }

    public float shownProgress(float partialTick) {
        return shownManeuver == NO_MANEUVER ? 0.0F : Mth.clamp(1.0F - (shownTicks - partialTick) / MANEUVER_TICKS[shownManeuver], 0.0F, 1.0F);
    }

    public boolean canManeuver() {
        return isAlive() && getState() == FREE && isFlying() && getControllingPassenger() instanceof Player;
    }

    public void setOrientation(Quaternionf orientation) {
        entityData.set(ORIENTATION, orientation);
    }

    public void setPilotOrientation(@Nullable Quaternionf orientation) {
        pilotOrientation = orientation;
    }

    public void snapYaw(float yaw) {
        setYRot(yaw);
        yRotO = yaw;
        yBodyRot = yaw;
        yBodyRotO = yaw;
        yHeadRot = yaw;
        yHeadRotO = yaw;
    }

    public static Quaternionf orientation(float yaw, float pitch, float roll) {
        return new Quaternionf().rotationYXZ((180.0F - yaw) * Mth.DEG_TO_RAD, -pitch * Mth.DEG_TO_RAD, -roll * Mth.DEG_TO_RAD);
    }

    private void tiltTick() {
        tiltStrengthO = tiltStrength;
        bodyOrientationO.set(bodyOrientation);
        Quaternionf target = pilotOrientation;
        if (target == null && !isControlledByLocalInstance()) {
            Quaternionf synced = entityData.get(ORIENTATION);
            target = synced.lengthSquared() > 0.0F ? synced : null;
        }
        if (target == null && tiltStrength <= 0.0F) {
            return;
        }
        if (tiltStrength <= 0.0F) {
            bodyOrientation.set(orientation(yBodyRot, 0.0F, 0.0F));
            bodyOrientationO.set(bodyOrientation);
        }
        tiltStrength = Mth.approach(tiltStrength, target == null ? 0.0F : 1.0F, TILT_FADE);
        bodyOrientation.slerp(target == null ? orientation(yBodyRot, 0.0F, 0.0F) : target, TILT_RESPONSE);
    }

    public float tiltStrength(float partialTick) {
        return Mth.lerp(partialTick, tiltStrengthO, tiltStrength);
    }

    public double tiltPivot() {
        return TILT_PIVOT * getScale();
    }

    public Quaternionf tilt(float partialTick) {
        Quaternionf level = orientation(Mth.rotLerp(partialTick, yBodyRotO, yBodyRot), 0.0F, 0.0F);
        return bodyOrientationO.slerp(bodyOrientation, partialTick, new Quaternionf()).mul(level.conjugate());
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(ItemTags.MEAT) || stack.is(ItemTags.FISHES) || stack.is(ObjectRegistry.GRIFFIN_FAVORITES) || isGriffinFeed(stack);
    }

    public Item favorite() {
        if (favorite == null) {
            List<Item> options = BuiltInRegistries.ITEM.getTag(ObjectRegistry.GRIFFIN_FAVORITES).map(set -> set.stream().map(Holder::value).toList()).orElse(List.of());
            favorite = options.isEmpty() ? Items.BEEF : options.get(random.nextInt(options.size()));
        }
        return favorite;
    }

    public int tameChance() {
        return Mth.clamp(PlatformHelper.griffinTameChance(), 0, 100);
    }

    public Optional<BlockPos> syncedHome() {
        return entityData.get(HOME);
    }

    public String favoriteHint() {
        return new ItemStack(favorite()).is(ItemTags.FISHES) ? "fish" : "meat";
    }

    public boolean isFavoriteKnown() {
        return favoriteKnown;
    }

    private void feedBond(Player player, int amount, boolean loved) {
        long day = level().getGameTime() / DAY_TICKS;
        if (day != feedDay) {
            feedDay = day;
            feedBondToday = 0;
        }
        if (loved && favoriteDay != day) {
            favoriteDay = day;
            amount = FAVORITE_BOND;
            lovedReaction(player);
        }
        int gain = Math.min(amount, Math.max(0, DAILY_FEED_BOND - feedBondToday));
        feedBondToday += gain;
        markCared();
        addBond(gain);
    }

    private void lovedReaction(Player player) {
        if (!(level() instanceof ServerLevel serverLevel)) {
            return;
        }
        serverLevel.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.8, getZ(), 8, 0.6, 0.3, 0.6, 0.0);
        SoundEvent call = getAmbientSound();
        if (call != null) {
            playSound(call, 1.2F, 1.3F);
        }
        if (!favoriteKnown) {
            favoriteKnown = true;
            serverLevel.broadcastEntityEvent(this, CELEBRATE_EVENT);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, blockPosition(), Component.translatable("notice.griffins_and_roosts.griffin.favorite", favorite().getDescription()));
            }
        }
    }

    private void greetTick(ServerLevel level) {
        if (!(getOwner() instanceof ServerPlayer owner) || owner.level() != level || owner.distanceToSqr(this) > AWAY_RANGE * AWAY_RANGE) {
            ownerAwayTicks = Math.min(ownerAwayTicks + 20, GREET_AFTER);
            return;
        }
        if (ownerAwayTicks >= GREET_AFTER && owner.distanceToSqr(this) < GREET_RANGE * GREET_RANGE && !isVehicle()) {
            level.broadcastEntityEvent(this, CELEBRATE_EVENT);
            getLookControl().setLookAt(owner);
            SoundEvent call = getAmbientSound();
            if (call != null) {
                playSound(call, 1.5F, 1.0F);
            }
            level.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.8, getZ(), 4, 0.5, 0.3, 0.5, 0.0);
        }
        ownerAwayTicks = 0;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new BondGoal(this));
    }

    private static boolean isGriffinFeed(ItemStack stack) {
        return stack.is(ObjectRegistry.GRIFFIN_FEED.get());
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (getState() == BOARDING) {
            if (!player.isPassenger() && getPassengers().size() < seats()) {
                if (!level().isClientSide) {
                    player.startRiding(this, true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (isOnRoute()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (isTamed() && !isBaby() && isUtilityItem(stack)) {
            if (getUtility().isEmpty()) {
                if (!level().isClientSide) {
                    setUtility(stack.consumeAndReturn(1, player));
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (isTamed() && !isBaby() && gadgetOf(stack) != GADGET_NONE) {
            if (getGear().isEmpty() && isGearItem(stack)) {
                if (!level().isClientSide) {
                    setBodyArmorItem(stack.consumeAndReturn(1, player));
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return InteractionResult.PASS;
        }
        if (isTamed() && !isBaby() && isOwnedBy(player) && stack.is(ItemTags.BANNERS) && getDecoration().isEmpty()) {
            if (!level().isClientSide) {
                entityData.set(DECORATION, stack.consumeAndReturn(1, player));
                playSound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.0F, 1.0F);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isOwnedBy(player) && stack.is(Items.SHEARS) && !getDecoration().isEmpty()) {
            if (!level().isClientSide) {
                spawnAtLocation(getDecoration());
                entityData.set(DECORATION, ItemStack.EMPTY);
                playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                stack.hurtAndBreak(1, player, getSlotForHand(hand));
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTamed() && !isBaby() && isFood(stack) && !player.isSecondaryUseActive() && !isVehicle()) {
            if (feedTicks > 0) {
                return InteractionResult.PASS;
            }
            if (!level().isClientSide) {
                boolean feed = isGriffinFeed(stack);
                boolean loved = stack.is(favorite());
                ItemStack eaten = stack.copyWithCount(1);
                stack.consume(1, player);
                heal(feed ? FEED_HEAL : MEAT_HEAL);
                feedBond(player, feed ? GRIFFIN_FEED_BOND : FEED_BOND, loved);
                TriggerRegistry.trigger(player, "feed");
                if (loved) {
                    TriggerRegistry.trigger(player, "feed_favorite");
                }
                startFeeding(eaten);
                if (random.nextInt(100) < (feed ? GRIFFIN_FEED_FEATHER_CHANCE : FEED_FEATHER_CHANCE)) {
                    spawnAtLocation(ObjectRegistry.GRIFFIN_FEATHER.get());
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTamed() && !isBaby() && stack.isEmpty() && !player.isSecondaryUseActive() && !player.isPassenger() && !isSaddled()) {
            if (!level().isClientSide) {
                if (player instanceof ServerPlayer serverPlayer) {
                    BlockNotice.send(serverPlayer, blockPosition(), Component.translatable("message.griffins_and_roosts.griffin.needs_saddle"));
                }
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (isTamed() && isVehicle() && !player.isPassenger() && !player.isSecondaryUseActive() && getPassengers().size() < seats()) {
            if (!level().isClientSide) {
                player.startRiding(this);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!isTamed() && !isBaby()) {
            if (isGriffinFeed(stack)) {
                if (!level().isClientSide) {
                    stack.consume(1, player);
                    if (random.nextInt(100) < tameChance()) {
                        tameWithName(player);
                        level().broadcastEntityEvent(this, (byte) 7);
                    } else {
                        makeMad();
                        level().broadcastEntityEvent(this, (byte) 6);
                    }
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            makeMad();
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    @Override
    public @Nullable LivingEntity getControllingPassenger() {
        int state = getState();
        return state == CARRYING || state == BOARDING ? null : super.getControllingPassenger();
    }

    @Override
    public boolean isPushable() {
        return getState() == FREE && super.isPushable();
    }

    @Override
    public boolean canJump() {
        return false;
    }

    @Override
    protected void tickRidden(Player rider, Vec3 input) {
        super.tickRidden(rider, input);
        if (!isControlledByLocalInstance()) {
            return;
        }
        if (launchCooldown > 0) {
            launchCooldown--;
        }
        if (!onGround() && !isInWater()) {
            launchCharge = 0;
            return;
        }
        boolean canLaunch = hasManeuver(LAUNCH) && launchCooldown <= 0;
        if (rider.jumping && canLaunch) {
            launchCharge++;
            return;
        }
        boolean release = launchCharge > 0;
        boolean launch = launchCharge >= LAUNCH_CHARGE && canLaunch;
        launchCharge = 0;
        if (launch && startManeuver(LAUNCH)) {
            launchCooldown = LAUNCH_COOLDOWN;
            double speed = flightSpeed();
            momentum = Math.min(LAUNCH_MOMENTUM * speed, MAX_MOMENTUM * speed * momentumLimit());
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x, LAUNCH_SPEED, motion.z);
            hasImpulse = true;
        } else if (release || rider.jumping) {
            Vec3 motion = getDeltaMovement();
            setDeltaMovement(motion.x, TAKE_OFF_SPEED, motion.z);
            hasImpulse = true;
        }
    }

    @Override
    public void tick() {
        updateFlying();
        super.tick();
        if (celebrateTicks > 0) {
            celebrateTicks--;
        }
        if (shownTicks > 0 && --shownTicks <= 0) {
            shownManeuver = NO_MANEUVER;
        }
        if (maneuverTicks > 0 && --maneuverTicks <= 0) {
            maneuver = NO_MANEUVER;
        }
        if (maneuverCooldown > 0) {
            maneuverCooldown--;
        }
        if (spookTicks > 0) {
            spookTicks--;
        }
        if (level().isClientSide) {
            tiltTick();
            swingTick();
            glideO = glide;
            glide = Mth.approach(glide, entityData.get(GLIDING) ? 1.0F : 0.0F, GLIDE_FADE);
            if (flapCooldown > 0 && !(getControllingPassenger() instanceof Player)) {
                flapCooldown--;
            }
        } else if (!canManeuver() && !isOnRoute()) {
            setOrientation(NO_ORIENTATION);
        }
        if (!level().isClientSide && !isOnRoute() && routeFlight != null) {
            routeFlight.releaseCompanion();
            routeFlight = null;
            entityData.set(GLIDING, false);
        }
        if (level().isClientSide && feedTicks > 0) {
            feedTicks--;
        }
        if (level().isClientSide && warnTicks > 0) {
            warnTicks--;
        }
        if (level() instanceof ServerLevel serverLevel) {
            feedTick(serverLevel);
            warnTick(serverLevel);
            bellTick();
            if (dustTicks > 0 && --dustTicks % 2 == 0) {
                launchDust(serverLevel, dustTicks / 8.0F);
            }
            if (getState() == FREE && isAlive() && !isBaby() && --moltTicks <= 0) {
                spawnAtLocation(ObjectRegistry.GRIFFIN_FEATHER.get());
                moltTicks = isTamed() ? TAME_MOLT_TICKS + random.nextInt(TAME_MOLT_TICKS) : WILD_MOLT_TICKS + random.nextInt(WILD_MOLT_TICKS);
                if (bondTier() == BOND_TIERS.length - 1) {
                    moltTicks /= 2;
                }
            }
            if (!pendingDrops.isEmpty()) {
                pendingDrops.forEach(this::spawnAtLocation);
                pendingDrops.clear();
            }
            lightTick(serverLevel);
            gadgetTick(serverLevel);
            stormTick(serverLevel);
            if (tickCount % 20 == 0) {
                Optional<BlockPos> home = Optional.ofNullable(homePos);
                if (!home.equals(entityData.get(HOME))) {
                    entityData.set(HOME, home);
                }
            }
            if (getState() == FREE && hasBondTier(TIER_SOULBOUND) && getOwner() instanceof ServerPlayer owner && owner.level() == serverLevel) {
                catchTick(serverLevel, owner);
                guardTick(owner);
            }
            reopenTick(serverLevel);
            if (isTamed() && getState() == FREE && tickCount % 1200 == 0) {
                neglectTick();
            }
            if (isTamed() && getState() == FREE && hasBondTier(TIER_SOULBOUND) && tickCount % 20 == 0) {
                greetTick(serverLevel);
            }
            if (getState() == FREE && getPassengers().size() > Math.max(1, seats())) {
                getPassengers().get(getPassengers().size() - 1).stopRiding();
            }
            if (isVehicle() && tickCount % 20 == 0) {
                TerrainSampler.explore(serverLevel, blockPosition(), 3, false);
            }
            if (getState() == BOARDING) {
                boardingTick(serverLevel);
            } else if (isOnRoute()) {
                routeTick(serverLevel);
            }
        }
    }

    @Override
    public void travel(Vec3 input) {
        if (isOnRoute() || getState() == BOARDING) {
            return;
        }
        if (isAlive() && getControllingPassenger() instanceof Player rider && isFlying()) {
            fly(rider);
            return;
        }
        if (maneuver != LAUNCH) {
            momentum = 0.0;
            maneuver = NO_MANEUVER;
        }
        super.travel(input);
        if (isFlying() && getDeltaMovement().y < -0.15) {
            setDeltaMovement(getDeltaMovement().multiply(1.0, 0.8, 1.0));
        }
    }

    private void fly(Player rider) {
        setYRot(rider.getYRot());
        yRotO = getYRot();
        setXRot(rider.getXRot() * 0.5F);
        yBodyRot = getYRot();
        yHeadRot = yBodyRot;

        double speed = flightSpeed();
        Vec3 motion = getDeltaMovement();
        updateMomentum(rider, speed);
        Vec3 target;
        boolean forward = rider.zza > 0 || maneuver == ROLL || maneuver == TURN;
        boolean climbing = rider.jumping && maneuver != TURN && maneuver != STOP;
        if (maneuver == STOP) {
            target = Vec3.ZERO;
        } else if (forward) {
            target = rider.getLookAngle().scale((speed + momentum) * (1.0 - WATER_SPEED_LOSS * waterDrag));
        } else if (rider.zza < 0) {
            target = new Vec3(motion.x * 0.9, SINK_SPEED, motion.z * 0.9);
        } else {
            target = new Vec3(motion.x * 0.9, -0.08, motion.z * 0.9);
        }
        if (climbing) {
            target = new Vec3(target.x, Math.max(target.y, CLIMB_SPEED), target.z);
        }
        motion = flap(rider, motion, speed);
        if (maneuver == LAUNCH) {
            target = new Vec3(target.x, LAUNCH_SPEED * maneuverTicks / MANEUVER_TICKS[LAUNCH], target.z);
        }

        double response = maneuver == STOP ? 0.4 : maneuver == TURN ? 0.25 : forward ? 0.08 : 0.15;
        motion = motion.lerp(target, response * handling());
        motion = storm(motion);
        setDeltaMovement(motion);
        Vec3 before = position();
        move(MoverType.SELF, motion);
        if (!level().isClientSide) {
            trackFlight(before);
        }
        if (horizontalCollision && rider.zza > 0) {
            setDeltaMovement(getDeltaMovement().add(0.0, 0.25, 0.0));
        }
        resetFallDistance();
        calculateEntityAnimation(true);
    }

    private void updateMomentum(Player rider, double speed) {
        float pitch = rider.getXRot();
        if (rider.zza > 0 && pitch > 15.0F) {
            momentum += DIVE_GAIN * speed * (pitch / 90.0F) * (GriffinRiderArmorItem.wearsFullSet(rider) ? RIDER_SET_DIVE : 1.0);
        } else if (rider.zza > 0 && pitch < -10.0F) {
            momentum -= CLIMB_COST * speed * (-pitch / 90.0F);
        } else {
            momentum -= MOMENTUM_DECAY * speed * (rider.zza > 0 ? 1.0 : 4.0);
        }
        float storm = StormWind.strength(this);
        if (storm > 0.0F) {
            Vec3 look = rider.getLookAngle().multiply(1.0, 0.0, 1.0);
            double tailwind = look.lengthSqr() < 1.0E-4 ? 0.0 : look.normalize().dot(StormWind.direction(level()));
            momentum += STORM_GAIN * speed * storm * StormWind.gust(this) * tailwind;
        }
        momentum = Mth.clamp(momentum, 0.0, MAX_MOMENTUM * speed * momentumLimit() * (1.0 + STORM_BONUS * storm));
    }

    private Vec3 storm(Vec3 motion) {
        if (spookTicks == SPOOK_TICKS) {
            momentum *= SPOOK_MOMENTUM_LOSS;
            float angle = random.nextFloat() * Mth.TWO_PI;
            motion = motion.add(Mth.cos(angle) * SPOOK_KICK, 0.2, Mth.sin(angle) * SPOOK_KICK);
        }
        float storm = StormWind.strength(this);
        if (storm <= 0.0F) {
            return motion;
        }
        float gust = StormWind.gust(this);
        Vec3 wind = StormWind.direction(level()).scale(GUST_PUSH * storm * gust);
        return motion.add(wind.x, GUST_WOBBLE * storm * gust * StormWind.wobble(this), wind.z);
    }

    private void stormTick(ServerLevel level) {
        if (!(getControllingPassenger() instanceof ServerPlayer rider) || !isFlying() || StormWind.strength(this) <= 0.0F) {
            stormFlightTicks = 0;
            return;
        }
        if (++stormFlightTicks == STORM_CHASER_TICKS) {
            TriggerRegistry.trigger(rider, "storm_flight");
        }
        if (random.nextInt(LIGHTNING_RARITY) != 0) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            float angle = random.nextFloat() * Mth.TWO_PI;
            int distance = Mth.nextInt(random, LIGHTNING_MIN_DISTANCE, LIGHTNING_MAX_DISTANCE);
            double x = getX() + Mth.cos(angle) * distance;
            double z = getZ() + Mth.sin(angle) * distance;
            bolt.moveTo(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z)), z);
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.broadcastEntityEvent(this, SPOOK_EVENT);
        SoundEvent call = getAmbientSound();
        if (call != null) {
            playSound(call, 1.5F, 0.7F);
        }
        int tier = bondTier();
        if (tier == 0 || (tier == TIER_TRUSTED && random.nextBoolean())) {
            rider.stopRiding();
            rider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SPOOK_SLOW_FALL));
            GriffinRoostsNetworking.screenNotice(rider, Component.translatable("message.griffins_and_roosts.griffin.spooked_off"));
        } else {
            GriffinRoostsNetworking.screenNotice(rider, Component.translatable("message.griffins_and_roosts.griffin.spooked"));
        }
    }

    private Vec3 flap(Player rider, Vec3 motion, double speed) {
        if (flapCooldown > 0) {
            flapCooldown--;
        }
        boolean pressed = rider.jumping && !wasJumping && maneuver == NO_MANEUVER && !(rider.zza < 0.0F && hasManeuver(TURN));
        wasJumping = rider.jumping;
        if (!pressed || flapCooldown > 0 || !hasBondTier(TIER_TRUSTED)) {
            return motion;
        }
        flapCooldown = FLAP_COOLDOWN;
        momentum = Math.min(momentum + 0.25 * speed, MAX_MOMENTUM * speed * momentumLimit());
        if (!level().isClientSide) {
            level().playSound(null, getX(), getY(), getZ(), SoundEventRegistry.GRIFFIN_WING_FLAP.get(), getSoundSource(), 0.6F, 1.3F + random.nextFloat() * 0.2F);
        }
        Vec3 look = rider.getLookAngle();
        return motion.add(look.x * FLAP_PUSH, FLAP_LIFT, look.z * FLAP_PUSH);
    }

    public float momentumLimit() {
        return MOMENTUM_LIMITS[bondTier()];
    }

    public float speedEffect() {
        double speed = flightSpeed();
        return speed > 0.0 ? (float) Mth.clamp(momentum / (MAX_MOMENTUM * speed), 0.0, 1.0) : 0.0F;
    }

    public float flapProgress() {
        return flapProgress(0.0F);
    }

    public float flapProgress(float partialTick) {
        return flapCooldown > 0 ? Math.max(0.0F, flapCooldown - partialTick) / FLAP_COOLDOWN : 0.0F;
    }

    private void boardingTick(ServerLevel level) {
        setDeltaMovement(Vec3.ZERO);
        boolean pilotReady = getFirstPassenger() instanceof ServerPlayer pilot && pilot.jumping;
        if (getPassengers().size() >= seats() || pilotReady || --boardingTicks <= 0) {
            if (getFirstPassenger() instanceof ServerPlayer pilot) {
                riderId = pilot.getUUID();
                setState(CARRYING);
            } else {
                returnHome(level);
            }
        }
    }

    private void routeTick(ServerLevel level) {
        offlineRiders.removeIf(id -> level.getServer().getPlayerList().getPlayer(id) != null && !hasPassenger(level.getServer().getPlayerList().getPlayer(id)));
        if (getState() == CARRYING && !(getFirstPassenger() instanceof ServerPlayer) && offlineRiders.isEmpty()) {
            if (riderId != null && level.getPlayerByUUID(riderId) instanceof ServerPlayer rider && !rider.onGround()) {
                rider.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200));
            }
            returnHome(level);
            return;
        }
        if (getState() == RETURNING && --returnTicks <= 0) {
            storeHome(level);
            return;
        }
        if (targetPos == null) {
            returnHome(level);
            return;
        }

        Vec3 pos = position();
        Vec3 goal = new Vec3(targetPos.getX() + 0.5, targetPos.getY() + NEST_HEIGHT, targetPos.getZ() + 0.5);
        Vec3 toGoal = goal.subtract(pos);
        double horizontal = Math.sqrt(toGoal.x * toGoal.x + toGoal.z * toGoal.z);
        if (horizontal < 1.0 && Math.abs(toGoal.y) < 1.5) {
            arrive(level, goal);
            return;
        }
        double remaining = toGoal.length();
        if (!targetPos.equals(stallGoal) || remaining < stallBest - 0.5) {
            stallGoal = targetPos;
            stallBest = remaining;
            stallTicks = 0;
        } else if (++stallTicks > ROUTE_STALL_TICKS) {
            stallTicks = 0;
            stallBest = remaining;
            if (remaining < ROUTE_STALL_ARRIVE) {
                arrive(level, goal);
                return;
            }
            ghostTicks = GHOST_TICKS;
        }

        Vec3 heading = horizontal > 1.0E-3 ? new Vec3(toGoal.x / horizontal, 0.0, toGoal.z / horizontal) : Vec3.ZERO;
        if (tickCount % 20 == 0) {
            ChunkPos here = new ChunkPos(blockPosition());
            ChunkPos ahead = new ChunkPos(BlockPos.containing(pos.add(heading.scale(48.0))));
            level.getChunkSource().addRegionTicket(FLIGHT_TICKET, here, 2, here);
            level.getChunkSource().addRegionTicket(FLIGHT_TICKET, ahead, 2, ahead);
        }

        double speed = flightSpeed();
        double landingDistance = Math.max(16.0, (pos.y - goal.y) * 1.8 + 8.0);
        boolean landing = horizontal < landingDistance;
        double desiredY = landing ? goal.y : cruiseHeight(level, pos, heading, goal.y);
        if (routeFlight == null) {
            routeFlight = new RouteFlight(this, false);
        }
        RouteFlight.Steer steer = routeFlight.steer(level, pos, goal, heading, horizontal, desiredY, landing);
        heading = steer.heading;
        desiredY = steer.desiredY;
        Vec3 eye = pos.add(0.0, 1.0, 0.0);
        BlockHitResult hit = level.clip(new ClipContext(eye, eye.add(heading.scale(Math.min(LOOKAHEAD, Math.max(horizontal, 8.0)))), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        boolean blocked = hit.getType() == HitResult.Type.BLOCK;
        if (blocked) {
            desiredY = Math.max(desiredY, hit.getLocation().y + OBSTACLE_CLEARANCE);
        }

        double climb = Mth.clamp((desiredY - pos.y) * 0.08 + (blocked ? 0.0 : steer.climbBias), -MAX_CLIMB * steer.sink, MAX_CLIMB);
        double horizontalSpeed = Math.min(speed * steer.speed, Math.max(0.15, horizontal * 0.08));
        if (climb > MAX_CLIMB * 0.7) {
            horizontalSpeed *= 0.4;
        }
        Vec3 motion = steer.forced != null && !blocked ? steer.forced : getDeltaMovement().lerp(heading.scale(horizontalSpeed).add(0.0, climb, 0.0), 0.15);
        motion = routeFlight.weather(motion);
        entityData.set(GLIDING, routeFlight.isGliding());

        noPhysics = ghostTicks > 0 || horizontal < FINAL_APPROACH;
        if (ghostTicks > 0) {
            ghostTicks--;
        }
        setDeltaMovement(motion);
        move(MoverType.SELF, motion);
        if (!noPhysics && horizontalCollision) {
            setDeltaMovement(getDeltaMovement().add(0.0, 0.3, 0.0));
        }
        if (position().distanceToSqr(pos) < 0.0025) {
            if (++stuckTicks > STUCK_TICKS) {
                ghostTicks = GHOST_TICKS;
                stuckTicks = 0;
            }
        } else {
            stuckTicks = 0;
        }

        if (horizontal > 0.5) {
            float yaw = (float) (Mth.atan2(heading.z, heading.x) * Mth.RAD_TO_DEG) - 90.0F;
            setYRot(Mth.approachDegrees(getYRot(), yaw, 10.0F));
        }
        yBodyRot = getYRot();
        yHeadRot = getYRot();
        routeFlight.orient(motion);
        resetFallDistance();
        if (getFirstPassenger() instanceof ServerPlayer rider) {
            rider.resetFallDistance();
        }
    }

    public void dismountRefused(Player player) {
        if (player instanceof ServerPlayer serverPlayer && tickCount % 20 == 0) {
            GriffinRoostsNetworking.screenNotice(serverPlayer, Component.translatable("message.griffins_and_roosts.griffin.hold_on"));
        }
    }

    public void riderLeaving(ServerPlayer player) {
        if (!(level() instanceof ServerLevel level) || !hasPassenger(player)) {
            return;
        }
        if (getState() == CARRYING && targetPos != null) {
            offlineRiders.add(player.getUUID());
            player.addTag(ROUTE_TAG_PREFIX + getUUID() + ":" + targetPos.getX() + ":" + targetPos.getY() + ":" + targetPos.getZ());
            player.stopRiding();
            return;
        }
        if (getState() == BOARDING) {
            player.stopRiding();
        }
    }

    public static final String ROUTE_TAG_PREFIX = "griffins_and_roosts.route:";

    public static void rejoinRoute(ServerPlayer player) {
        String tag = null;
        for (String candidate : player.getTags()) {
            if (candidate.startsWith(ROUTE_TAG_PREFIX)) {
                tag = candidate;
                break;
            }
        }
        if (tag == null) {
            return;
        }
        player.removeTag(tag);
        String[] parts = tag.substring(ROUTE_TAG_PREFIX.length()).split(":");
        if (parts.length != 4) {
            return;
        }
        ServerLevel level = player.serverLevel();
        try {
            UUID griffinId = UUID.fromString(parts[0]);
            BlockPos destination = new BlockPos(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
            if (level.getEntity(griffinId) instanceof Griffin griffin && griffin.getState() == CARRYING && griffin.offlineRiders.remove(player.getUUID())) {
                player.teleportTo(griffin.getX(), griffin.getY(), griffin.getZ());
                player.startRiding(griffin, true);
                return;
            }
            player.teleportTo(destination.getX() + 0.5, destination.getY() + NEST_HEIGHT, destination.getZ() + 0.5);
        } catch (IllegalArgumentException ignored) {
        }
    }

    void routeFlap(ServerLevel level) {
        level.broadcastEntityEvent(this, FLAP_EVENT);
        level.playSound(null, getX(), getY(), getZ(), SoundEventRegistry.GRIFFIN_WING_FLAP.get(), getSoundSource(), 0.5F, 1.1F + random.nextFloat() * 0.2F);
    }

    void routeCall(float volume) {
        SoundEvent call = getAmbientSound();
        if (call != null) {
            playSound(call, volume, 0.9F + random.nextFloat() * 0.2F);
        }
    }

    public float glide(float partialTick) {
        return Mth.lerp(partialTick, glideO, glide);
    }

    private double cruiseHeight(ServerLevel level, Vec3 pos, Vec3 heading, double goalY) {
        double highest = goalY;
        for (int distance = 0; distance <= 64; distance += 8) {
            int x = Mth.floor(pos.x + heading.x * distance);
            int z = Mth.floor(pos.z + heading.z * distance);
            if (level.hasChunk(x >> 4, z >> 4)) {
                highest = Math.max(highest, level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z));
            } else {
                highest = Math.max(highest, pos.y - CRUISE_CLEARANCE);
            }
        }
        return highest + CRUISE_CLEARANCE;
    }

    private void arrive(ServerLevel level, Vec3 goal) {
        noPhysics = false;
        if (getState() == DELIVERING && targetPos != null) {
            Container destination = findChest(level, targetPos);
            int moved = destination == null ? 0 : transfer(inventory, 1, destination, 0);
            boolean complete = moved > 0 && cargoEmpty();
            Component message = Component.translatable(complete ? "notice.griffins_and_roosts.roost.delivered" : "notice.griffins_and_roosts.roost.delivery_failed");
            if (complete) {
                addBond(DELIVERY_BOND);
                TriggerRegistry.trigger(getOwner(), "delivery");
                if (getOwner() instanceof ServerPlayer owner && !owner.position().closerThan(goal, NOTICE_RANGE)) {
                    String name = RoostData.get(level.getServer()).name(GlobalPos.of(level.dimension(), targetPos));
                    Component roost = name == null || name.isEmpty() ? Component.translatable("gui.griffins_and_roosts.roost_at", targetPos.getX(), targetPos.getZ()) : Component.literal(name);
                    GriffinRoostsNetworking.screenNotice(owner, Component.translatable("message.griffins_and_roosts.roost.delivered_to", moved, roost));
                }
            }
            for (ServerPlayer player : level.getPlayers(player -> player.position().closerThan(goal, NOTICE_RANGE))) {
                BlockNotice.send(player, targetPos, message);
            }
            returnHome(level);
            return;
        }
        if (getState() == FETCHING && targetPos != null && summoned) {
            BlockPos pickup = targetPos;
            summoned = false;
            moveTo(goal.x, goal.y, goal.z, getYRot(), 0.0F);
            setDeltaMovement(Vec3.ZERO);
            release(level);
            if (callerId != null && level.getPlayerByUUID(callerId) instanceof ServerPlayer caller && caller.position().closerThan(goal, PICKUP_RANGE) && !caller.isPassenger() && isSaddled()) {
                caller.startRiding(this, true);
            }
            if (callerId != null && level.getPlayerByUUID(callerId) instanceof ServerPlayer caller) {
                BlockNotice.send(caller, pickup, Component.translatable("notice.griffins_and_roosts.roost.griffin_arrived"));
            }
            callerId = null;
            return;
        }
        if (getState() == FETCHING && targetPos != null) {
            BlockPos pickup = targetPos;
            for (ServerPlayer player : level.getPlayers(player -> player.position().closerThan(goal, NOTICE_RANGE))) {
                BlockNotice.send(player, pickup, Component.translatable("notice.griffins_and_roosts.roost.griffin_arrived"));
            }
            callerId = null;
            if (!settleAt(level, pickup)) {
                returnHome(level);
            }
            return;
        }
        if (getState() == CARRYING) {
            addBond(FLIGHT_BOND);
            List<Entity> riders = List.copyOf(getPassengers());
            for (Entity rider : riders) {
                TriggerRegistry.trigger(rider, "route");
                if (riders.size() > 1) {
                    TriggerRegistry.trigger(rider, "route_together");
                }
            }
            ejectPassengers();
            for (int i = 0; i < riders.size(); i++) {
                if (riders.get(i) instanceof ServerPlayer rider) {
                    rider.teleportTo(goal.x + (i == 0 ? 0.0 : 0.8), goal.y, goal.z);
                    if (targetPos != null) {
                        BlockNotice.send(rider, targetPos, Component.translatable("notice.griffins_and_roosts.roost.arrived"));
                    }
                }
            }
            if (targetPos != null && settleAt(level, targetPos)) {
                return;
            }
            returnHome(level);
            return;
        }
        storeHome(level);
    }

    private boolean settleAt(ServerLevel level, BlockPos roost) {
        RoostData data = RoostData.get(level.getServer());
        GlobalPos destination = GlobalPos.of(level.dimension(), roost);
        if (!data.isRoost(destination) || data.griffinState(destination) != RoostData.NO_GRIFFIN) {
            return false;
        }
        if (homePos != null && !homePos.equals(roost)) {
            data.clearAway(GlobalPos.of(level.dimension(), homePos));
        }
        if (routeFlight != null) {
            routeFlight.releaseCompanion();
            routeFlight = null;
        }
        storeInRoost(level, roost);
        return true;
    }

    private void storeHome(ServerLevel level) {
        if (homePos != null) {
            RoostData data = RoostData.get(level.getServer());
            GlobalPos home = GlobalPos.of(level.dimension(), homePos);
            if (data.isRoost(home) && data.griffinState(home) != RoostData.GRIFFIN_HOME) {
                storeInRoost(level, homePos);
                return;
            }
        }
        release(level);
    }

    private void migrateGear(CompoundTag tag) {
        ItemStack body = getBodyArmorItem();
        ItemStack legacy = tag.contains(LEGACY_GEAR_KEY) ? ItemStack.parseOptional(registryAccess(), tag.getCompound(LEGACY_GEAR_KEY)) : ItemStack.EMPTY;
        if (legacy.isEmpty() && hasChest() && gadgetOf(body) != GADGET_CHEST) {
            legacy = new ItemStack(Items.CHEST);
        }
        if (!body.isEmpty() && utilityOf(body) != UTILITY_NONE && gadgetOf(body) == GADGET_NONE) {
            if (getUtility().isEmpty()) {
                entityData.set(UTILITY, body.copy());
            } else {
                pendingDrops.add(body.copy());
            }
            super.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
            body = ItemStack.EMPTY;
        }
        if (!body.isEmpty() && (gadgetOf(body) == GADGET_NONE || !legacy.isEmpty())) {
            if (body.is(ItemTags.BANNERS) && getDecoration().isEmpty()) {
                entityData.set(DECORATION, body.copy());
            } else {
                pendingDrops.add(body.copy());
            }
            super.setItemSlot(EquipmentSlot.BODY, ItemStack.EMPTY);
        }
        if (!legacy.isEmpty()) {
            super.setItemSlot(EquipmentSlot.BODY, legacy);
            setGuaranteedDrop(EquipmentSlot.BODY);
        }
    }

    private boolean cargoEmpty() {
        for (int i = 1; i < inventory.getContainerSize(); i++) {
            if (!inventory.getItem(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void returnHome(ServerLevel level) {
        ejectPassengers();
        riderId = null;
        if (homePos == null) {
            release(level);
            return;
        }
        targetPos = homePos;
        returnTicks = RETURN_FLIGHT_TICKS;
        setState(RETURNING);
        if (routeFlight != null) {
            routeFlight.releaseCompanion();
        }
        routeFlight = new RouteFlight(this, false);
        level.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.0, getZ(), 6, 0.4, 0.4, 0.4, 0.02);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("RoostState", getState());
        tag.putInt("Variant", getVariant());
        tag.putInt(BOND_KEY, getBond());
        tag.putString("Favorite", BuiltInRegistries.ITEM.getKey(favorite()).toString());
        tag.putBoolean("FavoriteKnown", favoriteKnown);
        tag.putLong("FavoriteDay", favoriteDay);
        tag.putLong("FeedDay", feedDay);
        tag.putInt("FeedBondToday", feedBondToday);
        tag.putLong("LastCare", lastCare);
        if (!getDecoration().isEmpty()) {
            tag.put(DECORATION_KEY, getDecoration().save(registryAccess()));
        }
        if (!getUtility().isEmpty()) {
            tag.put(UTILITY_KEY, getUtility().save(registryAccess()));
        }
        if (!getGear().isEmpty()) {
            tag.putInt("Water", getWater());
            if (getGadget() == GADGET_DISPENSER) {
                tag.put("GadgetItems", ContainerHelper.saveAllItems(new CompoundTag(), inventory.getItems(), registryAccess()));
            }
        }
        if (homePos != null) {
            tag.putLong("HomeRoost", homePos.asLong());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains(SADDLE_KEY, Tag.TAG_COMPOUND)) {
            ItemStack saddle = ItemStack.parse(registryAccess(), tag.getCompound(SADDLE_KEY)).orElse(ItemStack.EMPTY);
            if (saddle.is(ObjectRegistry.DOUBLE_SADDLE.get())) {
                inventory.setItem(0, saddle);
                syncSaddleToClients();
            }
        }
        homePos = tag.contains("HomeRoost") ? BlockPos.of(tag.getLong("HomeRoost")) : null;
        setBond(tag.getInt(BOND_KEY));
        setVariant(tag.getInt("Variant"));
        ResourceLocation favoriteId = ResourceLocation.tryParse(tag.getString("Favorite"));
        favorite = favoriteId != null && BuiltInRegistries.ITEM.containsKey(favoriteId) ? BuiltInRegistries.ITEM.get(favoriteId) : null;
        favoriteKnown = tag.getBoolean("FavoriteKnown");
        favoriteDay = tag.contains("FavoriteDay") ? tag.getLong("FavoriteDay") : -1L;
        feedDay = tag.contains("FeedDay") ? tag.getLong("FeedDay") : -1L;
        feedBondToday = tag.getInt("FeedBondToday");
        lastCare = tag.contains("LastCare") ? tag.getLong("LastCare") : -1L;
        entityData.set(MISSING, false);
        entityData.set(DECORATION, tag.contains(DECORATION_KEY) ? ItemStack.parseOptional(registryAccess(), tag.getCompound(DECORATION_KEY)) : ItemStack.EMPTY);
        entityData.set(UTILITY, tag.contains(UTILITY_KEY) ? ItemStack.parseOptional(registryAccess(), tag.getCompound(UTILITY_KEY)) : ItemStack.EMPTY);
        migrateGear(tag);
        onGearChanged();
        entityData.set(WATER, getGadget() == GADGET_CAULDRON ? Mth.clamp(tag.getInt("Water"), 0, MAX_WATER) : 0);
        if (getGadget() == GADGET_DISPENSER && tag.contains("GadgetItems")) {
            NonNullList<ItemStack> items = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound("GadgetItems"), items, registryAccess());
            for (int i = 1; i < items.size(); i++) {
                inventory.setItem(i, items.get(i));
            }
        }
        int state = tag.getInt("RoostState");
        if (state == CARRYING || state == RETURNING || state == DELIVERING || state == BOARDING || state == FETCHING) {
            targetPos = homePos;
            returnTicks = 1;
            state = homePos == null ? FREE : RETURNING;
        }
        setState(state);
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource source) {
        return false;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PARROT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PARROT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PARROT_DEATH;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        Griffin child = EntityTypeRegistry.GRIFFIN.get().create(level);
        if (child != null) {
            int other = partner instanceof Griffin griffin ? griffin.getVariant() : getVariant();
            if (random.nextInt(100) < PlatformHelper.griffinDarkColorChance()) {
                child.setVariant(VARIANT_DARK);
            } else {
                child.setVariant(random.nextBoolean() ? getVariant() : other);
            }
        }
        return child;
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData data) {
        if (spawnType != MobSpawnType.BREEDING) {
            RandomSource rng = level.getRandom();
            setVariant(rng.nextInt(100) < PlatformHelper.griffinRareColorChance() ? (rng.nextBoolean() ? VARIANT_GRAY : VARIANT_WHITE) : VARIANT_BROWN);
        }
        return super.finalizeSpawn(level, difficulty, spawnType, data);
    }

    private static final class BondGoal extends Goal {
        private final Griffin griffin;
        private Player owner;
        private int tier;
        private int repath;

        private BondGoal(Griffin griffin) {
            this.griffin = griffin;
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        private boolean ready() {
            if (!griffin.isTamed() || griffin.isBaby() || griffin.isVehicle() || griffin.isLeashed() || griffin.getState() != FREE || !(griffin.getOwner() instanceof Player player) || player.isSpectator()) {
                return false;
            }
            owner = player;
            tier = griffin.bondTier();
            return true;
        }

        private double range() {
            return tier == TIER_TRUSTED ? 14.0 : 24.0;
        }

        private double stopDistance() {
            return tier == TIER_TRUSTED ? 5.0 : 3.0;
        }

        @Override
        public boolean canUse() {
            if (!ready()) {
                return false;
            }
            double distance = griffin.distanceToSqr(owner);
            if (tier == 0) {
                return owner.isSprinting() && distance < 25.0;
            }
            double start = stopDistance() + 2.0;
            return distance > start * start && distance < range() * range();
        }

        @Override
        public void start() {
            repath = 0;
            if (tier == 0) {
                Vec3 away = DefaultRandomPos.getPosAway(griffin, 10, 5, owner.position());
                if (away != null) {
                    griffin.getNavigation().moveTo(away.x, away.y, away.z, 1.3);
                }
            }
        }

        @Override
        public boolean canContinueToUse() {
            if (owner == null || !owner.isAlive() || griffin.isVehicle() || griffin.getState() != FREE) {
                return false;
            }
            if (tier == 0) {
                return !griffin.getNavigation().isDone();
            }
            double distance = griffin.distanceToSqr(owner);
            return distance > stopDistance() * stopDistance() && distance < range() * range() * 1.5;
        }

        @Override
        public void tick() {
            griffin.getLookControl().setLookAt(owner, 10.0F, griffin.getMaxHeadXRot());
            if (tier > 0 && --repath <= 0) {
                repath = 10;
                griffin.getNavigation().moveTo(owner, tier == TIER_TRUSTED ? 1.0 : 1.25);
            }
        }

        @Override
        public void stop() {
            griffin.getNavigation().stop();
            owner = null;
        }
    }
}
