package net.satisfy.griffins_and_roosts.core.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum RoostPart implements StringRepresentable {
    MAIN("main", 0, 0),
    RIGHT("right", 1, 0),
    TOP("top", 0, 1),
    TOP_RIGHT("top_right", 1, 1);

    private final String name;
    private final int side;
    private final int up;

    RoostPart(String name, int side, int up) {
        this.name = name;
        this.side = side;
        this.up = up;
    }

    public static Direction right(Direction facing) {
        return facing.getClockWise();
    }

    public BlockPos fromMain(BlockPos main, Direction facing) {
        return main.relative(right(facing), side).above(up);
    }

    public BlockPos toMain(BlockPos pos, Direction facing) {
        return pos.relative(right(facing), -side).below(up);
    }

    public boolean isTop() {
        return up == 1;
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
