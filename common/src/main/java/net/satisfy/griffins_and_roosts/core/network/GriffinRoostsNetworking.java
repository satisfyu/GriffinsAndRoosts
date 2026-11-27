package net.satisfy.griffins_and_roosts.core.network;

import net.satisfy.griffins_and_roosts.core.item.FlightGogglesItem;

import dev.architectury.networking.NetworkManager;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.satisfy.foundation.overlay.BlockInfoSync;
import net.satisfy.foundation.overlay.EntityInfoSync;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import org.joml.Quaternionf;

public class GriffinRoostsNetworking {
    private static final double MAX_ORIGIN_DISTANCE_SQR = 64.0;
    public static final String KEY_DISCOVERED = "griffins_and_roosts.discovered";
    public static final String KEY_NAME = "griffins_and_roosts.name";
    public static final String KEY_DESTINATIONS = "griffins_and_roosts.destinations";
    public static final String KEY_GRIFFIN_STATE = "griffins_and_roosts.griffin_state";
    public static final String KEY_BOND = "griffins_and_roosts.bond";
    public static final String KEY_FAVORITE = "griffins_and_roosts.favorite";
    public static final String KEY_FAVORITE_HINT = "griffins_and_roosts.favorite_hint";
    public static final String KEY_TAME_CHANCE = "griffins_and_roosts.tame_chance";
    public static final String KEY_OWNER = "griffins_and_roosts.owner";
    public static final String KEY_DOUBLE_SADDLE = "griffins_and_roosts.double_saddle";


    private static void handleOrientation(ServerPlayer player, Quaternionf orientation) {
        if (!orientation.isFinite() || !(player.getVehicle() instanceof Griffin griffin) || griffin.getControllingPassenger() != player || !griffin.canManeuver()) {
            return;
        }
        float length = orientation.lengthSquared();
        if (length > 0.5F && length < 1.5F) {
            griffin.setOrientation(new Quaternionf(orientation).normalize());
        } else if (length == 0.0F) {
            griffin.setOrientation(new Quaternionf(orientation));
        }
    }

    public static void init() {
        if (Platform.getEnvironment() != Env.CLIENT) {
            NetworkManager.registerS2CPayloadType(OpenRoostMapPayload.TYPE, OpenRoostMapPayload.CODEC);
            NetworkManager.registerS2CPayloadType(OpenRoostRenamePayload.TYPE, OpenRoostRenamePayload.CODEC);
            NetworkManager.registerS2CPayloadType(ScreenNoticePayload.TYPE, ScreenNoticePayload.CODEC);
            NetworkManager.registerS2CPayloadType(RoostFlightsPayload.TYPE, RoostFlightsPayload.CODEC);
        }
        NetworkManager.registerReceiver(NetworkManager.c2s(), RenameRoostPayload.TYPE, RenameRoostPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                handleRename(player, payload.pos(), payload.name());
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), RequestRoostFlightsPayload.TYPE, RequestRoostFlightsPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                NetworkManager.sendToPlayer(player, new RoostFlightsPayload(Griffin.flightsFor(player)));
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), SelectRoostPayload.TYPE, SelectRoostPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                handleSelect(player, payload.origin(), payload.target(), payload.mode());
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), GriffinOrientationPayload.TYPE, GriffinOrientationPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                handleOrientation(player, payload.orientation());
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), GriffinManeuverPayload.TYPE, GriffinManeuverPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player && player.getVehicle() instanceof Griffin griffin && griffin.getControllingPassenger() == player) {
                griffin.performManeuver(payload.maneuver());
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), GriffinGadgetPayload.TYPE, GriffinGadgetPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player && player.getVehicle() instanceof Griffin griffin && griffin.getControllingPassenger() == player) {
                griffin.useGadget(player);
            }
        }));
        EntityInfoSync.registerHandler((level, entity, player, tag) -> {
            if (entity instanceof Griffin griffin) {
                tag.putInt(KEY_BOND, griffin.getBond());
                tag.putBoolean(KEY_OWNER, griffin.isOwnedBy(player));
                boolean scouting = !griffin.isTamed() && FlightGogglesItem.isWearing(player);
                if (scouting) {
                    tag.putInt(KEY_TAME_CHANCE, griffin.tameChance());
                }
                if (scouting || griffin.isOwnedBy(player)) {
                    if (griffin.isFavoriteKnown()) {
                        tag.putString(KEY_FAVORITE, BuiltInRegistries.ITEM.getKey(griffin.favorite()).toString());
                    } else {
                        tag.putString(KEY_FAVORITE_HINT, griffin.favoriteHint());
                    }
                }
                tag.putBoolean(KEY_DOUBLE_SADDLE, griffin.hasDoubleSaddle());
            }
        });
        BlockInfoSync.registerHandler((level, pos, player, tag) -> {
            RoostData data = RoostData.get(level.getServer());
            GlobalPos global = GlobalPos.of(level.dimension(), pos);
            if (!data.isRoost(global)) {
                return;
            }
            tag.putBoolean(KEY_DISCOVERED, data.hasDiscovered(player.getUUID(), global));
            tag.putString(KEY_NAME, data.name(global));
            tag.putInt(KEY_GRIFFIN_STATE, data.griffinState(global));
            CompoundTag griffin = data.griffinTag(global);
            if (griffin != null) {
                tag.putInt(KEY_BOND, griffin.getInt(Griffin.BOND_KEY));
            }
            tag.putInt(KEY_DESTINATIONS, Math.max(0, data.discoveredIn(player.getUUID(), level.dimension()).size() - 1));
        });
    }

    public static void screenNotice(ServerPlayer player, Component title) {
        NetworkManager.sendToPlayer(player, new ScreenNoticePayload(title));
    }

    private static void handleRename(ServerPlayer player, BlockPos pos, String name) {
        RoostData data = RoostData.get(player.server);
        GlobalPos global = GlobalPos.of(player.level().dimension(), pos);
        if (player.blockPosition().distSqr(pos) > MAX_ORIGIN_DISTANCE_SQR || !data.isRoost(global) || !data.hasDiscovered(player.getUUID(), global)) {
            return;
        }
        String cleaned = StringUtil.filterText(name).trim();
        if (cleaned.length() > RenameRoostPayload.MAX_LENGTH) {
            cleaned = cleaned.substring(0, RenameRoostPayload.MAX_LENGTH);
        }
        data.add(global, cleaned);
        BlockNotice.send(player, pos, Component.translatable("notice.griffins_and_roosts.roost.renamed"));
    }

    private static void handleSelect(ServerPlayer player, BlockPos origin, BlockPos target, int mode) {
        RoostData data = RoostData.get(player.server);
        ServerLevel level = player.serverLevel();
        GlobalPos from = GlobalPos.of(level.dimension(), origin);
        GlobalPos to = GlobalPos.of(level.dimension(), target);
        if (player.blockPosition().distSqr(origin) > MAX_ORIGIN_DISTANCE_SQR || !data.isRoost(from)) {
            return;
        }
        if (mode == SelectRoostPayload.TAKE_OUT) {
            CompoundTag tag = data.griffinTag(from);
            if (tag != null && tag.hasUUID("Owner") && tag.getUUID("Owner").equals(player.getUUID())) {
                Griffin griffin = RoostData.spawnGriffin(level, origin);
                if (griffin != null) {
                    griffin.release(level);
                    BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.taken_out"));
                }
            }
            return;
        }
        if (origin.equals(target) || !data.hasDiscovered(player.getUUID(), to)) {
            return;
        }
        if (mode == SelectRoostPayload.CALL_GRIFFIN) {
            if (data.griffinState(to) != RoostData.GRIFFIN_HOME) {
                BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.no_griffin_there"));
                return;
            }
            CompoundTag called = data.griffinTag(to);
            if (called == null || !Griffin.isSaddled(called)) {
                BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.called_needs_saddle"));
                return;
            }
            Griffin griffin = RoostData.spawnGriffin(level, target);
            if (griffin == null) {
                return;
            }
            griffin.fetch(level, origin, player.getUUID());
            BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.griffin_called"));
            return;
        }
        if (data.griffinState(from) != RoostData.GRIFFIN_HOME) {
            BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.needs_griffin"));
            return;
        }
        CompoundTag stored = data.griffinTag(from);
        if (stored == null) {
            return;
        }
        if (mode != SelectRoostPayload.SEND_ITEMS && !Griffin.isSaddled(stored)) {
            BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.needs_saddle"));
            return;
        }
        if (mode == SelectRoostPayload.FLY_TOGETHER && !Griffin.hasTwoSeats(stored)) {
            BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.needs_two_seats"));
            return;
        }
        if (mode == SelectRoostPayload.SEND_ITEMS) {
            CompoundTag tag = stored;
            if (!tag.getBoolean(Griffin.CHEST_KEY)) {
                BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.needs_chest"));
                return;
            }
            Container chest = Griffin.findChest(level, origin);
            if (chest == null || chest.isEmpty()) {
                BlockNotice.send(player, origin, Component.translatable(chest == null ? "notice.griffins_and_roosts.roost.no_chest_nearby" : "notice.griffins_and_roosts.roost.chest_empty"));
                return;
            }
        }
        Griffin griffin = RoostData.spawnGriffin(level, origin);
        if (griffin == null) {
            return;
        }
        if (mode == SelectRoostPayload.SEND_ITEMS) {
            int moved = griffin.deliver(level, origin, target);
            if (moved <= 0) {
                griffin.storeInRoost(level, origin);
                BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.chest_empty"));
                return;
            }
            BlockNotice.send(player, origin, Component.translatable("notice.griffins_and_roosts.roost.sent"));
            return;
        }
        griffin.startFlight(player, target, mode == SelectRoostPayload.FLY_TOGETHER);
    }

}
