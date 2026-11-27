package net.satisfy.griffins_and_roosts.core.entity;

import net.satisfy.griffins_and_roosts.core.network.GriffinRoostsNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.ThrowablePotionItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GriffinGadgets {
    private static final int CARGO_START = 1;
    private static final int MAX_HEIGHT = 24;
    private static final int LOW_HEIGHT = 6;
    private static final int LOW_RADIUS = 2;
    private static final int HIGH_RADIUS = 3;
    private static final float HIGH_CHANCE = 0.4F;
    private static final int BONE_MEAL_PER_USE = 3;
    private static final int SAPLING_SPACING = 4;
    private static final float THROW_SPEED = 1.8F;
    private static final double DROP_OFFSET = 0.6;

    private GriffinGadgets() {
    }

    public static boolean dispense(ServerLevel level, Griffin griffin, ServerPlayer pilot, Container cargo, Vec3 motion) {
        for (int slot = CARGO_START; slot < cargo.getContainerSize(); slot++) {
            ItemStack stack = cargo.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            if (!release(level, griffin, pilot, stack, motion)) {
                continue;
            }
            cargo.setChanged();
            level.playSound(null, griffin.getX(), griffin.getY(), griffin.getZ(), SoundEvents.DISPENSER_DISPENSE, SoundSource.NEUTRAL, 0.7F, 1.0F);
            return true;
        }
        return false;
    }

    private static boolean release(ServerLevel level, Griffin griffin, ServerPlayer pilot, ItemStack stack, Vec3 motion) {
        Vec3 origin = griffin.position().add(0.0, -DROP_OFFSET, 0.0);
        if (stack.is(Items.TNT)) {
            return dropTnt(level, pilot, stack, origin, motion);
        }
        if (stack.is(Items.BONE_MEAL)) {
            return fertilize(level, griffin, pilot, stack);
        }
        if (stack.getItem() instanceof BlockItem item && (item.getBlock() instanceof CropBlock || item.getBlock() instanceof StemBlock || item.getBlock() instanceof SaplingBlock)) {
            return plant(level, griffin, pilot, stack, item.getBlock());
        }
        if (stack.getItem() instanceof ProjectileItem item) {
            return shoot(level, pilot, stack, item, origin, motion);
        }
        ItemEntity drop = new ItemEntity(level, origin.x, origin.y, origin.z, stack.split(1), motion.x, motion.y, motion.z);
        drop.setDefaultPickUpDelay();
        level.addFreshEntity(drop);
        return true;
    }

    private static boolean dropTnt(ServerLevel level, ServerPlayer pilot, ItemStack stack, Vec3 origin, Vec3 motion) {
        if (!PlatformHelper.enableTntDrops() || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !pilot.mayBuild()) {
            GriffinRoostsNetworking.screenNotice(pilot, Component.translatable("message.griffins_and_roosts.gadget.tnt_off"));
            return false;
        }
        PrimedTnt tnt = new PrimedTnt(level, origin.x, origin.y, origin.z, pilot);
        tnt.setDeltaMovement(motion);
        level.addFreshEntity(tnt);
        level.playSound(null, origin.x, origin.y, origin.z, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
        stack.shrink(1);
        return true;
    }

    private static boolean shoot(ServerLevel level, ServerPlayer pilot, ItemStack stack, ProjectileItem item, Vec3 origin, Vec3 motion) {
        Vec3 direction = stack.getItem() instanceof ThrowablePotionItem ? motion.add(0.0, -0.5, 0.0) : pilot.getLookAngle();
        Projectile projectile = item.asProjectile(level, origin, stack.copyWithCount(1), Direction.DOWN);
        projectile.setOwner(pilot);
        item.shoot(projectile, direction.x, direction.y, direction.z, THROW_SPEED, 1.0F);
        level.addFreshEntity(projectile);
        stack.shrink(1);
        return true;
    }

    private static boolean plant(ServerLevel level, Griffin griffin, ServerPlayer pilot, ItemStack stack, Block block) {
        if (!pilot.mayBuild()) {
            return false;
        }
        boolean planted = false;
        boolean spaced = block instanceof SaplingBlock;
        for (BlockPos ground : targets(level, griffin, pilot)) {
            if (stack.isEmpty()) {
                break;
            }
            if (spaced && (Math.floorMod(ground.getX(), SAPLING_SPACING) != 0 || Math.floorMod(ground.getZ(), SAPLING_SPACING) != 0)) {
                continue;
            }
            BlockPos pos = ground.above();
            BlockState state = block.defaultBlockState();
            if (!level.getBlockState(pos).isAir() || !state.canSurvive(level, pos)) {
                continue;
            }
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.gameEvent(GameEvent.BLOCK_PLACE, pos, GameEvent.Context.of(pilot, state));
            stack.shrink(1);
            planted = true;
        }
        return planted;
    }

    private static boolean fertilize(ServerLevel level, Griffin griffin, ServerPlayer pilot, ItemStack stack) {
        if (!pilot.mayBuild()) {
            return false;
        }
        int used = 0;
        for (BlockPos pos : targets(level, griffin, pilot)) {
            if (stack.isEmpty() || used >= BONE_MEAL_PER_USE) {
                break;
            }
            Block block = level.getBlockState(pos).getBlock();
            if ((block instanceof CropBlock || block instanceof StemBlock || block instanceof SaplingBlock) && BoneMealItem.growCrop(stack, level, pos)) {
                level.levelEvent(1505, pos, 15);
                used++;
            }
        }
        return used > 0;
    }

    private static List<BlockPos> targets(ServerLevel level, Griffin griffin, ServerPlayer pilot) {
        List<BlockPos> targets = new ArrayList<>();
        BlockPos center = griffin.blockPosition();
        for (int x = -HIGH_RADIUS; x <= HIGH_RADIUS; x++) {
            for (int z = -HIGH_RADIUS; z <= HIGH_RADIUS; z++) {
                BlockPos ground = ground(level, center.offset(x, 0, z));
                if (ground == null || !level.mayInteract(pilot, ground)) {
                    continue;
                }
                boolean low = center.getY() - ground.getY() <= LOW_HEIGHT;
                if (low ? Math.max(Math.abs(x), Math.abs(z)) <= LOW_RADIUS : griffin.getRandom().nextFloat() < HIGH_CHANCE) {
                    targets.add(ground);
                }
            }
        }
        return targets;
    }

    @Nullable
    private static BlockPos ground(ServerLevel level, BlockPos start) {
        if (!level.isLoaded(start)) {
            return null;
        }
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i <= MAX_HEIGHT; i++) {
            if (!level.getBlockState(pos).isAir()) {
                return pos.immutable();
            }
            pos.move(Direction.DOWN);
        }
        return null;
    }

    public static void pour(ServerLevel level, Griffin griffin, ServerPlayer pilot) {
        BlockPos center = griffin.blockPosition();
        if (level.dimensionType().ultraWarm()) {
            level.playSound(null, center, SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.7F, 1.4F);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, griffin.getX(), griffin.getY(), griffin.getZ(), 12, 0.6, 0.2, 0.6, 0.02);
            return;
        }
        for (int x = -LOW_RADIUS; x <= LOW_RADIUS; x++) {
            for (int z = -LOW_RADIUS; z <= LOW_RADIUS; z++) {
                drench(level, pilot, center.offset(x, 0, z));
            }
        }
        AABB area = new AABB(griffin.getX() - LOW_RADIUS - 0.5, griffin.getY() - MAX_HEIGHT, griffin.getZ() - LOW_RADIUS - 0.5, griffin.getX() + LOW_RADIUS + 0.5, griffin.getY() + 2.0, griffin.getZ() + LOW_RADIUS + 0.5);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isOnFire)) {
            entity.extinguishFire();
        }
        level.playSound(null, center, SoundEvents.GENERIC_SPLASH, SoundSource.NEUTRAL, 0.6F, 1.1F);
        level.sendParticles(ParticleTypes.FALLING_WATER, griffin.getX(), griffin.getY() - 0.3, griffin.getZ(), 60, 1.2, 0.2, 1.2, 0.0);
    }

    private static void drench(ServerLevel level, ServerPlayer pilot, BlockPos start) {
        if (!level.isLoaded(start)) {
            return;
        }
        BlockPos.MutableBlockPos pos = start.mutable();
        for (int i = 0; i <= MAX_HEIGHT; i++, pos.move(Direction.DOWN)) {
            BlockState state = level.getBlockState(pos);
            if (state.isAir()) {
                continue;
            }
            if (!level.mayInteract(pilot, pos)) {
                return;
            }
            if (state.getBlock() instanceof BaseFireBlock) {
                level.removeBlock(pos, false);
                level.levelEvent(1009, pos, 0);
                continue;
            }
            if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS) || state.is(BlockTags.CROPS)) {
                continue;
            }
            if (state.getBlock() instanceof FarmBlock) {
                level.setBlock(pos, state.setValue(FarmBlock.MOISTURE, FarmBlock.MAX_MOISTURE), Block.UPDATE_CLIENTS);
            }
            level.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5, 3, 0.3, 0.0, 0.3, 0.0);
            return;
        }
    }

    public static boolean overWater(ServerLevel level, Griffin griffin, double reach) {
        BlockPos base = griffin.blockPosition();
        for (int i = 0; i <= Mth.ceil(reach); i++) {
            if (level.getFluidState(base.below(i)).is(FluidTags.WATER)) {
                return true;
            }
        }
        return false;
    }
}
