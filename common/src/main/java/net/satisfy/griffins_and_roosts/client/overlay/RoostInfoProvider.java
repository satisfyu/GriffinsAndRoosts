package net.satisfy.griffins_and_roosts.client.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.satisfy.griffins_and_roosts.client.gui.RoostMapScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.BlockInfoSync;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.griffins_and_roosts.client.gui.RoostMapScreen;
import net.satisfy.griffins_and_roosts.core.block.GriffinRoostBlock;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.item.FlightGogglesItem;
import net.satisfy.griffins_and_roosts.core.network.GriffinRoostsNetworking;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class RoostInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showRoostInfo() || Minecraft.getInstance().screen instanceof RoostMapScreen || Minecraft.getInstance().player == null || !FlightGogglesItem.isWearing(Minecraft.getInstance().player) || !(state.getBlock() instanceof GriffinRoostBlock)) {
            return List.of();
        }
        pos = GriffinRoostBlock.mainPos(state, pos);
        CompoundTag data = BlockInfoSync.poll(level, pos);
        List<InfoSection> sections = new ArrayList<>();
        if (!data.getBoolean(GriffinRoostsNetworking.KEY_DISCOVERED)) {
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.not_discovered").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.discover_hint").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.title(RoostMapScreen.displayName(new RoostData.Roost(pos, data.getString(GriffinRoostsNetworking.KEY_NAME)))));
        int griffin = data.getInt(GriffinRoostsNetworking.KEY_GRIFFIN_STATE);
        if (griffin == RoostData.GRIFFIN_HOME) {
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.griffin_home").withStyle(ChatFormatting.GREEN)));
            int bond = data.getInt(GriffinRoostsNetworking.KEY_BOND);
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.bond", Griffin.bondName(bond), Griffin.bondHearts(bond)).withStyle(ChatFormatting.GRAY)));
        } else if (griffin == RoostData.GRIFFIN_AWAY) {
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.griffin_away").withStyle(ChatFormatting.YELLOW)));
        } else {
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.needs_griffin").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.station_hint").withStyle(ChatFormatting.GRAY)));
        }
        int destinations = data.getInt(GriffinRoostsNetworking.KEY_DESTINATIONS);
        if (destinations == 0) {
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.no_destinations").withStyle(ChatFormatting.GOLD)));
            sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.rename_hint").withStyle(ChatFormatting.GRAY)));
            return sections;
        }
        sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.destinations", destinations).withStyle(ChatFormatting.GRAY)));
        sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.roost.hint").withStyle(ChatFormatting.GRAY)));
        return sections;
    }
}
