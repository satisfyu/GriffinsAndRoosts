package net.satisfy.griffins_and_roosts.client.overlay;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.satisfy.griffins_and_roosts.core.item.FlightGogglesItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.satisfy.foundation.overlay.EntityInfoProvider;
import net.satisfy.foundation.overlay.EntityInfoSync;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.GriffinRoostsNetworking;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;
import net.satisfy.griffins_and_roosts.platform.PlatformHelper;

import java.util.ArrayList;
import java.util.List;

public class GriffinInfoProvider implements EntityInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, Entity entity, EntityHitResult hit) {
        if (!PlatformHelper.showGriffinInfo() || !(entity instanceof Griffin griffin) || Minecraft.getInstance().player == null || !FlightGogglesItem.isWearing(Minecraft.getInstance().player) || Minecraft.getInstance().player.getVehicle() == griffin) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!griffin.isTamed()) {
            if (!griffin.isBaby()) {
                CompoundTag wild = EntityInfoSync.poll(griffin);
                List<Component> scout = new ArrayList<>();
                scout.addAll(favoriteLine(wild));
                if (wild.contains(GriffinRoostsNetworking.KEY_TAME_CHANCE)) {
                    scout.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.tame_chance", wild.getInt(GriffinRoostsNetworking.KEY_TAME_CHANCE)).withStyle(ChatFormatting.GRAY));
                }
                sections.add(InfoSection.title(Component.translatable("hud.griffins_and_roosts.griffin.untamed").withStyle(ChatFormatting.GOLD)).withLines(scout));
            } else {
                sections.add(title("untamed", ChatFormatting.GOLD));
            }
            if (!griffin.isBaby()) {
                sections.add(title("tame_hint", ChatFormatting.GRAY));
            }
            return sections;
        }
        int state = griffin.getState();
        if (state != Griffin.FREE) {
            sections.add(title("state_" + state, ChatFormatting.YELLOW));
            if (state == Griffin.BOARDING && griffin.getPassengers().size() < griffin.seats(true)) {
                sections.add(title("board_hint", ChatFormatting.GRAY));
            }
            return sections;
        }
        CompoundTag data = EntityInfoSync.poll(griffin);
        int bond = data.getInt(GriffinRoostsNetworking.KEY_BOND);
        boolean owner = data.getBoolean(GriffinRoostsNetworking.KEY_OWNER);
        boolean doubleSaddle = data.getBoolean(GriffinRoostsNetworking.KEY_DOUBLE_SADDLE);
        List<Component> bondLines = new ArrayList<>();
        bondLines.add(Griffin.bondHearts(bond));
        if (owner) {
            bondLines.addAll(gogglesLines(griffin, bond, data));
        }
        sections.add(InfoSection.title(Griffin.bondName(bond)).withLines(bondLines));
        if (griffin.isMissingOwner()) {
            sections.add(title("misses_you", ChatFormatting.GOLD));
        }
        List<ItemStack> gear = new ArrayList<>();
        if (griffin.isSaddled()) {
            gear.add(new ItemStack(doubleSaddle ? ObjectRegistry.DOUBLE_SADDLE.get() : Items.SADDLE));
        }
        if (!griffin.getGear().isEmpty()) {
            gear.add(griffin.getGear());
        }
        if (!griffin.getDecoration().isEmpty()) {
            gear.add(griffin.getDecoration());
        }
        if (!gear.isEmpty()) {
            sections.add(InfoSection.icons(Component.translatable("hud.griffins_and_roosts.griffin.on_griffin"), gear, InfoSection.ROW_COLUMNS).withDecorations());
        }
        if (griffin.isBaby()) {
            sections.add(title("feed_hint", ChatFormatting.GRAY));
            return sections;
        }
        ItemStack held = Minecraft.getInstance().player.getMainHandItem();
        if (griffin.isFood(held)) {
            sections.add(title("feed_hint", ChatFormatting.GRAY));
        } else if (owner && held.is(ItemTags.BANNERS) && griffin.getDecoration().isEmpty()) {
            sections.add(title("banner_hint", ChatFormatting.GRAY));
        } else if (owner && held.is(Items.SHEARS) && !griffin.getDecoration().isEmpty()) {
            sections.add(title("remove_banner_hint", ChatFormatting.GRAY));
        } else if (!griffin.isSaddled()) {
            sections.add(title("saddle_hint", ChatFormatting.GRAY));
        } else if (held.isEmpty() && griffin.getPassengers().size() < griffin.seats(doubleSaddle)) {
            sections.add(title(griffin.isVehicle() ? "join_hint" : "ride_hint", ChatFormatting.GRAY));
        } else if (owner) {
            sections.add(title("inventory_hint", ChatFormatting.GRAY));
        }
        return sections;
    }

    private static List<Component> gogglesLines(Griffin griffin, int bond, CompoundTag data) {
        List<Component> lines = new ArrayList<>();
        int tier = Griffin.bondTier(bond);
        if (tier < Griffin.BOND_TIERS.length - 1) {
            int next = Griffin.BOND_TIERS[tier + 1];
            lines.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.next", Griffin.bondName(next), next - bond).withStyle(ChatFormatting.GRAY));
        } else {
            lines.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.max").withStyle(ChatFormatting.GREEN));
        }
        lines.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.health", Mth.ceil(griffin.getHealth()), Mth.ceil(griffin.getMaxHealth())).withStyle(ChatFormatting.GRAY));
        lines.addAll(favoriteLine(data));
        List<Component> unlocked = new ArrayList<>();
        for (int i = 1; i <= tier; i++) {
            unlocked.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.ability_" + i));
        }
        if (!unlocked.isEmpty()) {
            lines.add(Component.translatable("hud.griffins_and_roosts.griffin.goggles.abilities", ComponentUtils.formatList(unlocked, Component.literal(" \u00b7 "))).withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    private static List<Component> favoriteLine(CompoundTag data) {
        String favorite = data.getString(GriffinRoostsNetworking.KEY_FAVORITE);
        ResourceLocation favoriteId = favorite.isEmpty() ? null : ResourceLocation.tryParse(favorite);
        if (favoriteId != null) {
            return List.of(Component.translatable("hud.griffins_and_roosts.griffin.goggles.favorite", BuiltInRegistries.ITEM.get(favoriteId).getDescription()).withStyle(ChatFormatting.GRAY));
        }
        String hint = data.getString(GriffinRoostsNetworking.KEY_FAVORITE_HINT);
        if (!hint.isEmpty()) {
            return List.of(Component.translatable("hud.griffins_and_roosts.griffin.goggles.favorite_hint." + hint).withStyle(ChatFormatting.GRAY));
        }
        return List.of();
    }

    private static InfoSection title(String key, ChatFormatting color) {
        return InfoSection.title(Component.translatable("hud.griffins_and_roosts.griffin." + key).withStyle(color));
    }
}
