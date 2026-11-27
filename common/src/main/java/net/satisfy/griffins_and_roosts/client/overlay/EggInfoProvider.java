package net.satisfy.griffins_and_roosts.client.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.foundation.tooltip.TooltipBorder;
import net.satisfy.griffins_and_roosts.core.block.GriffinEggBlockEntity;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EggInfoProvider implements BlockInfoProvider {
    private static final String KEY = "hud.griffins_and_roosts.egg.";
    private static final ResourceLocation JUMP_ICON = ResourceLocation.withDefaultNamespace("textures/mob_effect/jump_boost.png");
    private static final int JUMP_SIZE = 20;
    private static final int JUMP_START_COLOR = 0xFFFFD700;
    private static final int JUMP_END_COLOR = 0xFFE0301E;

    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showEggInfo() || !(level.getBlockEntity(pos) instanceof GriffinEggBlockEntity egg)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (egg.isReady()) {
            float progress = (float) egg.getJumps() / GriffinEggBlockEntity.HATCH_JUMPS;
            int color = FastColor.ARGB32.lerp(progress, JUMP_START_COLOR, JUMP_END_COLOR) & 0xFFFFFF;
            sections.add(InfoSection.image(Component.translatable(KEY + "jump").withStyle(Style.EMPTY.withBold(true).withColor(TextColor.fromRgb(color))), JUMP_ICON, JUMP_SIZE));
            if (egg.getJumps() > 0) {
                sections.add(title("cracked", ChatFormatting.GRAY, egg.getJumps(), GriffinEggBlockEntity.HATCH_JUMPS));
            }
            sections.add(title("jump_hint", ChatFormatting.GRAY));
            return sections;
        }
        if (egg.isGuarded()) {
            sections.add(title("hatching", ChatFormatting.YELLOW, egg.percent()));
            sections.add(title("guarded", ChatFormatting.GREEN));
            return sections;
        }
        if (egg.isNoisy()) {
            sections.add(title("too_noisy", ChatFormatting.GOLD));
            sections.add(title("hatching", ChatFormatting.GRAY, egg.percent()));
            return sections;
        }
        String need = needName(egg.getNeed());
        if (need == null) {
            sections.add(title("hatching", ChatFormatting.YELLOW, egg.percent()));
            return sections;
        }
        sections.add(title(need, ChatFormatting.GOLD));
        sections.add(title("hatching", ChatFormatting.GRAY, egg.percent()));
        sections.add(title(need + "_hint", ChatFormatting.GRAY));
        return sections;
    }

    @Override
    public void beforeBackground(Level level, BlockPos pos, BlockState state) {
        if (!(level.getBlockEntity(pos) instanceof GriffinEggBlockEntity egg)) {
            return;
        }
        if (egg.isReady()) {
            TooltipBorder.mark(0xF0FFD700, 0xF0B8860B);
        } else if (!egg.isGuarded() && !egg.isNoisy() && egg.getNeed() == GriffinEggBlockEntity.NEED_HOT) {
            TooltipBorder.markHot();
        }
    }

    private static @Nullable String needName(int need) {
        return switch (need) {
            case GriffinEggBlockEntity.NEED_COLD -> "too_cold";
            case GriffinEggBlockEntity.NEED_WET -> "too_wet";
            case GriffinEggBlockEntity.NEED_HOT -> "too_hot";
            case GriffinEggBlockEntity.NEED_TURNING -> "needs_turning";
            default -> null;
        };
    }

    private static InfoSection title(String key, ChatFormatting color, Object... args) {
        return InfoSection.title(Component.translatable(KEY + key, args).withStyle(color));
    }
}
