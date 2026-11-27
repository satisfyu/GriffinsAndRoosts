package net.satisfy.griffins_and_roosts.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.registry.DataComponentRegistry;
import net.satisfy.griffins_and_roosts.core.registry.EntityTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.TriggerRegistry;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GriffinEggBlockEntity extends BlockEntity {
    public static final int NEED_NONE = 0;
    public static final int NEED_COLD = 1;
    public static final int NEED_WET = 2;
    public static final int NEED_HOT = 3;
    public static final int NEED_TURNING = 4;
    public static final int HATCH_JUMPS = 5;
    private static final int TICK_INTERVAL = 20;
    private static final int SYNC_INTERVAL = 200;
    private static final int MIN_NEED_DELAY = 1000;
    private static final int MAX_NEED_DELAY = 2400;
    private static final int CLIMATE_RANGE = 2;
    private static final int NOISE_RANGE = 8;
    private static final float HOT_TEMPERATURE = 0.9F;
    private static final float COLD_TEMPERATURE = 1.0F;
    private static final float MIN_JUMP_FALL = 0.4F;

    private int progress;
    private int need;
    private int needDelay = MIN_NEED_DELAY;
    private int jumps;
    private boolean guarded;
    private boolean noisy;
    private boolean everGuarded;

    public GriffinEggBlockEntity(BlockPos pos, BlockState state) {
        super(EntityTypeRegistry.GRIFFIN_EGG.get(), pos, state);
    }

    public int getProgress() {
        return progress;
    }

    public int getNeed() {
        return need;
    }

    public int getJumps() {
        return jumps;
    }

    public boolean isGuarded() {
        return guarded;
    }

    public boolean isNoisy() {
        return noisy;
    }

    public static int duration() {
        return Math.max(1, PlatformHelper.eggHatchDuration());
    }

    public boolean isReady() {
        return progress >= duration();
    }

    public int percent() {
        return Mth.clamp(progress * 100 / duration(), 0, 100);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GriffinEggBlockEntity egg) {
        if (!(level instanceof ServerLevel serverLevel) || level.getGameTime() % TICK_INTERVAL != 0) {
            return;
        }
        egg.update(serverLevel);
    }

    private void update(ServerLevel level) {
        if (isReady()) {
            return;
        }
        int oldNeed = need;
        boolean oldGuarded = guarded;
        boolean oldNoisy = noisy;
        guarded = griffinNearby(level);
        noisy = !guarded && enemyNearby(level);
        if (guarded) {
            everGuarded = true;
            need = NEED_NONE;
            progress += TICK_INTERVAL;
        } else if (!noisy) {
            if (need != NEED_NONE && solvedByClimate(level, need)) {
                need = NEED_NONE;
            }
            if (need == NEED_NONE) {
                progress += TICK_INTERVAL;
                needDelay -= TICK_INTERVAL;
                if (needDelay <= 0) {
                    need = pickNeed(level);
                    needDelay = Mth.nextInt(level.random, MIN_NEED_DELAY, MAX_NEED_DELAY);
                }
            }
        }
        boolean ready = isReady();
        if (ready) {
            progress = duration();
            need = NEED_NONE;
            level.playSound(null, worldPosition, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 1.0F, 0.8F);
        }
        setChanged();
        if (ready || need != oldNeed || guarded != oldGuarded || noisy != oldNoisy || level.getGameTime() % SYNC_INTERVAL == 0) {
            sync();
        }
    }

    private boolean griffinNearby(ServerLevel level) {
        double range = PlatformHelper.eggCareRange();
        return !level.getEntitiesOfClass(Griffin.class, new AABB(worldPosition).inflate(range), griffin -> griffin.isAlive() && !griffin.isBaby()).isEmpty();
    }

    private boolean enemyNearby(ServerLevel level) {
        return !level.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(NOISE_RANGE), mob -> mob instanceof Enemy && mob.isAlive()).isEmpty();
    }

    private boolean hasNearby(ServerLevel level, boolean heat) {
        for (BlockPos pos : BlockPos.betweenClosed(worldPosition.offset(-CLIMATE_RANGE, -1, -CLIMATE_RANGE), worldPosition.offset(CLIMATE_RANGE, 1, CLIMATE_RANGE))) {
            BlockState state = level.getBlockState(pos);
            if (heat ? isHeat(state) : isChill(state)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHeat(BlockState state) {
        return state.is(BlockTags.FIRE) || state.is(Blocks.LAVA) || state.is(Blocks.MAGMA_BLOCK) || (state.is(BlockTags.CAMPFIRES) && state.getValue(CampfireBlock.LIT));
    }

    private static boolean isChill(BlockState state) {
        return state.is(BlockTags.ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.SNOW) || state.is(Blocks.POWDER_SNOW);
    }

    private boolean solvedByClimate(ServerLevel level, int current) {
        return switch (current) {
            case NEED_COLD -> hasNearby(level, true);
            case NEED_HOT -> hasNearby(level, false);
            default -> false;
        };
    }

    private int pickNeed(ServerLevel level) {
        float temperature = level.getBiome(worldPosition).value().getBaseTemperature();
        boolean heat = hasNearby(level, true);
        boolean chill = hasNearby(level, false);
        List<Integer> options = new ArrayList<>();
        options.add(NEED_TURNING);
        if (temperature < COLD_TEMPERATURE && !heat) {
            options.add(NEED_COLD);
        }
        if ((temperature >= HOT_TEMPERATURE || heat) && !chill) {
            options.add(NEED_HOT);
        }
        if (level.isRainingAt(worldPosition.above())) {
            options.add(NEED_WET);
        }
        return options.get(level.random.nextInt(options.size()));
    }

    public boolean accepts(ItemStack stack) {
        return switch (need) {
            case NEED_COLD -> stack.is(ItemTags.WOOL);
            case NEED_WET -> stack.is(Items.WHEAT);
            case NEED_HOT -> stack.is(Items.SNOWBALL);
            default -> false;
        };
    }

    public void care(ServerPlayer player, ItemStack stack) {
        if (need == NEED_NONE || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        String notice = switch (need) {
            case NEED_COLD -> "covered";
            case NEED_WET -> "dried";
            case NEED_HOT -> "cooled";
            default -> "turned";
        };
        boolean turning = need == NEED_TURNING;
        if (!stack.isEmpty()) {
            stack.consume(1, player);
        }
        need = NEED_NONE;
        serverLevel.playSound(null, worldPosition, turning ? SoundEvents.ARMOR_EQUIP_LEATHER.value() : SoundEvents.WOOL_PLACE, SoundSource.BLOCKS, 0.8F, 1.2F);
        serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.0);
        BlockNotice.send(player, worldPosition, Component.translatable("notice.griffins_and_roosts.egg." + notice));
        setChanged();
        sync();
    }

    public void jumpedOn(ServerPlayer player, float fallDistance) {
        if (!isReady() || fallDistance < MIN_JUMP_FALL || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        jumps++;
        serverLevel.playSound(null, worldPosition, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 1.0F, 0.9F + serverLevel.random.nextFloat() * 0.2F);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, getBlockState()), worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 12, 0.3, 0.1, 0.3, 0.1);
        if (jumps >= HATCH_JUMPS) {
            hatch(serverLevel, player);
            return;
        }
        int cracks = Math.min(2, jumps * 3 / HATCH_JUMPS);
        if (getBlockState().getValue(GriffinEggBlock.CRACKS) != cracks) {
            serverLevel.setBlock(worldPosition, getBlockState().setValue(GriffinEggBlock.CRACKS, cracks), 3);
        }
        setChanged();
        sync();
    }

    private void hatch(ServerLevel level, ServerPlayer player) {
        BlockPos pos = worldPosition;
        boolean alone = !everGuarded;
        level.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.destroyBlock(pos, false);
        Griffin chick = EntityTypeRegistry.GRIFFIN.get().create(level);
        if (chick == null) {
            return;
        }
        chick.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.random.nextFloat() * 360.0F, 0.0F);
        chick.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.TRIGGERED, null);
        if (level.random.nextInt(100) < PlatformHelper.griffinDarkColorChance()) {
            chick.setVariant(Griffin.VARIANT_DARK);
        }
        chick.setAge(-24000);
        chick.tameWithName(player);
        level.addFreshEntity(chick);
        level.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 8, 0.5, 0.3, 0.5, 0.0);
        BlockNotice.send(player, pos, Component.translatable("notice.griffins_and_roosts.egg.hatched"));
        TriggerRegistry.trigger(player, "hatch");
        if (alone) {
            TriggerRegistry.trigger(player, "hatch_alone");
        }
    }

    private void sync() {
        if (level != null) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        progress = tag.getInt("Progress");
        need = tag.getInt("Need");
        needDelay = tag.contains("NeedDelay") ? tag.getInt("NeedDelay") : MIN_NEED_DELAY;
        jumps = tag.getInt("Jumps");
        guarded = tag.getBoolean("Guarded");
        noisy = tag.getBoolean("Noisy");
        everGuarded = tag.getBoolean("EverGuarded");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Progress", progress);
        tag.putInt("Need", need);
        tag.putInt("NeedDelay", needDelay);
        tag.putInt("Jumps", jumps);
        tag.putBoolean("Guarded", guarded);
        tag.putBoolean("Noisy", noisy);
        tag.putBoolean("EverGuarded", everGuarded);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        progress = input.getOrDefault(DataComponentRegistry.EGG_PROGRESS.get(), 0);
        everGuarded = progress > 0;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        builder.set(DataComponentRegistry.EGG_PROGRESS.get(), progress);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove("Progress");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
