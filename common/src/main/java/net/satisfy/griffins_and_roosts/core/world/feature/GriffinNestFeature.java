package net.satisfy.griffins_and_roosts.core.world.feature;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;

public class GriffinNestFeature extends Feature<NoneFeatureConfiguration> {
    private static final int MIN_HEIGHT = 80;
    private static final int RADIUS = 2;

    public GriffinNestFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        if (origin.getY() < MIN_HEIGHT) {
            return false;
        }
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                BlockPos ground = origin.offset(x, -1, z);
                if (!level.getBlockState(ground).isSolidRender(level, ground) || !level.getBlockState(ground.above()).canBeReplaced() || !level.getBlockState(ground.above(2)).canBeReplaced()) {
                    return false;
                }
            }
        }
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                double distance = Math.sqrt(x * x + z * z);
                if (distance > RADIUS + 0.5) {
                    continue;
                }
                BlockPos pos = origin.offset(x, 0, z);
                setBlock(level, pos.below(), random.nextBoolean() ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.PODZOL.defaultBlockState());
                if (distance >= RADIUS - 0.5) {
                    setBlock(level, pos, rim(random, x, z));
                } else {
                    setBlock(level, pos, Blocks.AIR.defaultBlockState());
                }
            }
        }
        setBlock(level, origin, ObjectRegistry.GRIFFIN_EGG.get().defaultBlockState());
        if (random.nextInt(3) == 0) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            setBlock(level, origin.relative(side), Blocks.BONE_BLOCK.defaultBlockState().setValue(RotatedPillarBlock.AXIS, side.getAxis()));
        }
        return true;
    }

    private static BlockState rim(RandomSource random, int x, int z) {
        int pick = random.nextInt(4);
        if (pick == 0) {
            return Blocks.HAY_BLOCK.defaultBlockState();
        }
        Direction.Axis axis = Math.abs(x) > Math.abs(z) ? Direction.Axis.Z : Direction.Axis.X;
        return (pick == 1 ? Blocks.STRIPPED_SPRUCE_LOG : Blocks.SPRUCE_LOG).defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
    }
}
