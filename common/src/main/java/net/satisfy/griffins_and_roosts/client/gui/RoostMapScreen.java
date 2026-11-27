package net.satisfy.griffins_and_roosts.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.math.Axis;
import dev.architectury.networking.NetworkManager;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.material.MapColor;
import net.satisfy.foundation.overlay.BlockInfoOverlay;
import net.satisfy.griffins_and_roosts.GriffinRoosts;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.network.OpenRoostMapPayload;
import net.satisfy.griffins_and_roosts.core.network.RequestRoostFlightsPayload;
import net.satisfy.griffins_and_roosts.core.network.RoostFlightsPayload;
import net.satisfy.griffins_and_roosts.core.network.SelectRoostPayload;
import net.satisfy.griffins_and_roosts.core.world.RoostData;
import net.satisfy.griffins_and_roosts.core.world.TerrainSampler;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RoostMapScreen extends Screen {
    private static final int FRAME = 3;
    private static final ResourceLocation FRAME_SPRITE = GriffinRoosts.identifier("roost_map/frame");
    private static final ResourceLocation POPUP_SPRITE = GriffinRoosts.identifier("roost_map/popup");
    private static final ResourceLocation PLAYER_ICON = GriffinRoosts.identifier("roost_map/player");
    private static final int PLAYER_WIDTH = 9;
    private static final int PLAYER_HEIGHT = 14;
    private static final ResourceLocation DESTINATION_ICON = GriffinRoosts.identifier("roost_map/roost");
    private static final ResourceLocation ROOST_OUTLINE = GriffinRoosts.identifier("roost_map/roost_outline");
    private static final int ROOST_COLOR = 0xE0A830;
    private static final int ROOST_HOVERED_COLOR = 0xC0392B;
    private static final int ROOST_WIDTH = 10;
    private static final int ROOST_HEIGHT = 13;
    private static final ResourceLocation ARROW_ICON = GriffinRoosts.identifier("roost_map/arrow");
    private static final ResourceLocation TERRAIN = GriffinRoosts.identifier("dynamic/roost_map_terrain");
    private static final int MAX_WIDTH = 380;
    private static final int MAX_HEIGHT = 260;
    private static final int POPUP_BUTTON_WIDTH = 110;
    private static final int POPUP_PADDING = 5;
    private static final ResourceLocation GRIFFIN_ICON = GriffinRoosts.identifier("roost_map/griffin");
    private static final int GRIFFIN_WIDTH = 10;
    private static final int GRIFFIN_HEIGHT = 10;
    private static final int FLIGHT_POLL_TICKS = 10;
    private static final double DRAG_THRESHOLD = 4.0;
    private static final float[] ZOOMS = {1.0F / 16.0F, 1.0F / 8.0F, 1.0F / 4.0F, 1.0F / 2.0F, 1.0F, 2.0F, 3.0F, 4.0F, 6.0F, 8.0F};
    private static final int ICON = 16;
    private static final int ARROW = 12;
    private static final int ARROW_WIDTH = 9;
    private static final int ARROW_HEIGHT = 14;
    private static final int MAX_IMAGE = 2048;
    private static final float ETA_OVERHEAD_SECONDS = 6.0F;
    private static final int ROUTE = 0xFF6B4F2F;
    private static final int ROUTE_HOVERED = 0xFFA8322A;
    private static final int INK = 0xFF3F2A14;

    private final BlockPos origin;
    private final boolean hasGriffin;
    private final boolean canSend;
    private final boolean isOwner;
    private final boolean saddled;
    private final boolean twoSeats;
    private final List<BlockPos> available;
    @Nullable
    private RoostData.Roost selected;
    private final List<RoostData.Roost> roosts;
    private final List<RoostData.TerrainChunk> terrain;
    @Nullable
    private DynamicTexture terrainTexture;
    private int terrainMinX;
    private int terrainMinZ;
    private int terrainWidth;
    private int terrainHeight;
    private int blocksPerPixel = TerrainSampler.STEP;

    private int left;
    private int top;
    private int anchorX;
    private int anchorY;
    private int popupX;
    private int popupY;
    private int popupWidth;
    private int popupHeight;
    private List<Component> popupLines = List.of();
    private int panelWidth;
    private int panelHeight;
    private int innerLeft;
    private int innerTop;
    private int innerRight;
    private int innerBottom;
    private double centerX;
    private double centerZ;
    private float scale = 0.5F;
    private int zoomIndex = 4;
    private int pollTicks;
    private final Map<Integer, FlightView> flights = new LinkedHashMap<>();
    private boolean dragged;
    private double dragDistance;
    @Nullable
    private Arrow hoveredArrow;
    @Nullable
    private RoostData.Roost hoveredRoostCache;
    @Nullable
    private FlightView hoveredFlightCache;
    private boolean viewInitialized;
    private final float flightSpeed;

    private record Arrow(@Nullable RoostData.Roost roost, @Nullable FlightView flight, int x, int y, float angle) {
    }

    private static final class FlightView {
        private RoostFlightsPayload.Flight data;
        private double fromX;
        private double fromZ;
        private int age = FLIGHT_POLL_TICKS;

        private FlightView(RoostFlightsPayload.Flight data) {
            this.data = data;
            this.fromX = data.x();
            this.fromZ = data.z();
        }

        private double x(float partialTick) {
            return Mth.lerp(progress(partialTick), fromX, data.x());
        }

        private double z(float partialTick) {
            return Mth.lerp(progress(partialTick), fromZ, data.z());
        }

        private float progress(float partialTick) {
            return Mth.clamp((age + partialTick) / FLIGHT_POLL_TICKS, 0.0F, 1.0F);
        }

        private void update(RoostFlightsPayload.Flight next) {
            fromX = x(0.0F);
            fromZ = z(0.0F);
            data = next;
            age = 0;
        }
    }

    public RoostMapScreen(BlockPos origin, int flags, List<RoostData.Roost> roosts, List<BlockPos> available, List<RoostData.TerrainChunk> terrain, float flightSpeed) {
        super(Component.translatable("gui.griffins_and_roosts.map.title"));
        this.origin = origin;
        this.hasGriffin = (flags & OpenRoostMapPayload.HAS_GRIFFIN) != 0;
        this.canSend = (flags & OpenRoostMapPayload.CAN_SEND) != 0;
        this.isOwner = (flags & OpenRoostMapPayload.IS_OWNER) != 0;
        this.saddled = (flags & OpenRoostMapPayload.SADDLED) != 0;
        this.twoSeats = (flags & OpenRoostMapPayload.TWO_SEATS) != 0;
        this.available = available;
        this.roosts = roosts;
        this.terrain = terrain;
        this.flightSpeed = flightSpeed;
    }

    public static Component displayName(RoostData.Roost roost) {
        return roost.name().isEmpty() ? Component.translatable("gui.griffins_and_roosts.roost_at", roost.pos().getX(), roost.pos().getZ()) : Component.literal(roost.name());
    }

    @Override
    protected void init() {
        BlockInfoOverlay.clearScreenNotice();
        panelWidth = Math.min(width - 32, MAX_WIDTH) & ~1;
        panelHeight = Math.min(height - 64, MAX_HEIGHT) & ~1;
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2 - 4;
        int inset = FRAME;
        innerLeft = left + inset;
        innerTop = top + inset;
        innerRight = left + panelWidth - inset;
        innerBottom = top + panelHeight - inset;
        if (!viewInitialized) {
            centerX = origin.getX() + 0.5;
            centerZ = origin.getZ() + 0.5;
            buildTerrain();
            fitScale();
            viewInitialized = true;
        }
        rebuildButtons();
    }

    private void rebuildButtons() {
        clearWidgets();
        if (selected == null) {
            return;
        }
        List<Component> labels = new ArrayList<>();
        List<Integer> modes = new ArrayList<>();
        List<Component> blocked = new ArrayList<>();
        if (selected.pos().equals(origin)) {
            if (hasGriffin && isOwner) {
                labels.add(Component.translatable("gui.griffins_and_roosts.map.take_out"));
                modes.add(SelectRoostPayload.TAKE_OUT);
                blocked.add(null);
            }
        } else if (hasGriffin) {
            labels.add(Component.translatable("gui.griffins_and_roosts.map.fly_alone"));
            modes.add(SelectRoostPayload.FLY_ALONE);
            blocked.add(saddled ? null : Component.translatable("gui.griffins_and_roosts.map.needs_saddle"));
            labels.add(Component.translatable("gui.griffins_and_roosts.map.fly_together"));
            modes.add(SelectRoostPayload.FLY_TOGETHER);
            blocked.add(!saddled ? Component.translatable("gui.griffins_and_roosts.map.needs_saddle") : canSend ? Component.translatable("gui.griffins_and_roosts.map.chest_takes_seat") : twoSeats ? null : Component.translatable("gui.griffins_and_roosts.map.needs_double_saddle"));
            labels.add(Component.translatable("gui.griffins_and_roosts.map.send_items"));
            modes.add(SelectRoostPayload.SEND_ITEMS);
            blocked.add(canSend ? null : Component.translatable("gui.griffins_and_roosts.map.needs_chest"));
        } else if (available.contains(selected.pos())) {
            labels.add(Component.translatable("gui.griffins_and_roosts.map.call_griffin"));
            modes.add(SelectRoostPayload.CALL_GRIFFIN);
            blocked.add(null);
        }
        popupLines = popupInfo(selected);
        int textWidth = 0;
        for (Component line : popupLines) {
            textWidth = Math.max(textWidth, font.width(line));
        }
        int lineStep = font.lineHeight + 1;
        popupWidth = Math.max(labels.isEmpty() ? 0 : POPUP_BUTTON_WIDTH, textWidth) + POPUP_PADDING * 2;
        popupHeight = POPUP_PADDING * 2 + popupLines.size() * lineStep - 1 + (labels.isEmpty() ? 0 : 4 + labels.size() * 22 - 2);
        popupX = Mth.clamp(anchorX + 8, 4, width - popupWidth - 4);
        popupY = Mth.clamp(anchorY - 8, 4, height - popupHeight - 4);
        int y = popupY + POPUP_PADDING + popupLines.size() * lineStep - 1 + 4;
        BlockPos target = selected.pos();
        for (int i = 0; i < labels.size(); i++) {
            int mode = modes.get(i);
            Button button = addRenderableWidget(Button.builder(labels.get(i), pressed -> {
                NetworkManager.sendToServer(new SelectRoostPayload(origin, target, mode));
                onClose();
            }).bounds(popupX + POPUP_PADDING, y + i * 22, popupWidth - POPUP_PADDING * 2, 20).build());
            Component reason = blocked.get(i);
            if (reason != null) {
                button.active = false;
                button.setTooltip(Tooltip.create(reason));
            }
        }
    }

    private List<Component> popupInfo(RoostData.Roost roost) {
        List<Component> lines = new ArrayList<>();
        lines.add(displayName(roost));
        if (roost.pos().equals(origin)) {
            lines.add(Component.translatable("gui.griffins_and_roosts.map.you_are_here"));
            lines.add(hasGriffin ? Component.translatable("gui.griffins_and_roosts.map.griffin_home").withStyle(ChatFormatting.GREEN) : Component.translatable(available.isEmpty() ? "gui.griffins_and_roosts.map.no_griffin_here" : "gui.griffins_and_roosts.map.needs_griffin").withStyle(ChatFormatting.GOLD));
            return lines;
        }
        int distance = (int) Math.sqrt(roost.pos().distSqr(origin));
        lines.add(Component.translatable("gui.griffins_and_roosts.map.distance", distance).withStyle(ChatFormatting.GRAY));
        if (flightSpeed > 0.0F) {
            lines.add(Component.translatable("gui.griffins_and_roosts.map.eta", formatEta(distance / (flightSpeed * 20.0F) + ETA_OVERHEAD_SECONDS)).withStyle(ChatFormatting.GRAY));
        }
        if (!hasGriffin && !available.contains(roost.pos())) {
            lines.add(Component.translatable("gui.griffins_and_roosts.map.no_griffin_anywhere").withStyle(ChatFormatting.GOLD));
        }
        return lines;
    }

    private boolean overPopup(double mouseX, double mouseY) {
        return selected != null && mouseX >= popupX && mouseX < popupX + popupWidth && mouseY >= popupY && mouseY < popupY + popupHeight;
    }

    private void closePopup() {
        selected = null;
        rebuildButtons();
    }

    private Component hintLine() {
        MutableComponent hint = Component.empty();
        if (roosts.size() > 1) {
            hint.append(Component.translatable("gui.griffins_and_roosts.map.choose_hint")).append(" · ");
        }
        return hint.append(Component.translatable("gui.griffins_and_roosts.map.move_hint")).append(" · ").append(Component.translatable("gui.griffins_and_roosts.map.zoom_hint")).withStyle(ChatFormatting.GRAY);
    }

    private void fitScale() {
        double nearest = Double.MAX_VALUE;
        for (RoostData.Roost roost : roosts) {
            if (roost.pos().equals(origin)) {
                continue;
            }
            double span = Math.max(Math.abs(roost.pos().getX() - origin.getX()), Math.abs(roost.pos().getZ() - origin.getZ())) * 2.0;
            nearest = Math.min(nearest, span);
        }
        double span = nearest == Double.MAX_VALUE ? 64.0 : Math.max(64.0, nearest);
        float fit = (float) (Math.min(innerRight - innerLeft, innerBottom - innerTop) / (span + 48.0));
        zoomIndex = 0;
        for (int i = 0; i < ZOOMS.length; i++) {
            if (ZOOMS[i] / blocksPerPixel <= fit) {
                zoomIndex = i;
            }
        }
        applyZoom();
    }

    private void applyZoom() {
        scale = ZOOMS[zoomIndex] / blocksPerPixel;
    }

    @Override
    public void tick() {
        super.tick();
        for (FlightView flight : flights.values()) {
            flight.age++;
        }
        if (pollTicks++ % FLIGHT_POLL_TICKS == 0) {
            NetworkManager.sendToServer(RequestRoostFlightsPayload.INSTANCE);
        }
    }

    public void updateFlights(List<RoostFlightsPayload.Flight> update) {
        Set<Integer> seen = new HashSet<>();
        for (RoostFlightsPayload.Flight flight : update) {
            seen.add(flight.id());
            FlightView view = flights.get(flight.id());
            if (view == null) {
                flights.put(flight.id(), new FlightView(flight));
            } else {
                view.update(flight);
            }
        }
        flights.keySet().retainAll(seen);
    }

    private void buildTerrain() {
        if (terrain.isEmpty()) {
            return;
        }
        int minCX = Integer.MAX_VALUE;
        int minCZ = Integer.MAX_VALUE;
        int maxCX = Integer.MIN_VALUE;
        int maxCZ = Integer.MIN_VALUE;
        for (RoostData.TerrainChunk chunk : terrain) {
            int cx = ChunkPos.getX(chunk.pos());
            int cz = ChunkPos.getZ(chunk.pos());
            minCX = Math.min(minCX, cx);
            minCZ = Math.min(minCZ, cz);
            maxCX = Math.max(maxCX, cx);
            maxCZ = Math.max(maxCZ, cz);
        }
        int chunksWide = maxCX - minCX + 1;
        int chunksHigh = maxCZ - minCZ + 1;
        int samplesPerChunk = TerrainSampler.SAMPLES;
        int skip = 1;
        while (Math.max(chunksWide, chunksHigh) * samplesPerChunk / skip > MAX_IMAGE && skip < samplesPerChunk) {
            skip *= 2;
        }
        int pixelsPerChunk = samplesPerChunk / skip;
        blocksPerPixel = TerrainSampler.STEP * skip;
        terrainMinX = minCX * 16;
        terrainMinZ = minCZ * 16;
        terrainWidth = chunksWide * pixelsPerChunk;
        terrainHeight = chunksHigh * pixelsPerChunk;
        NativeImage image = new NativeImage(NativeImage.Format.RGBA, terrainWidth, terrainHeight, true);
        for (RoostData.TerrainChunk chunk : terrain) {
            int baseX = (ChunkPos.getX(chunk.pos()) - minCX) * pixelsPerChunk;
            int baseZ = (ChunkPos.getZ(chunk.pos()) - minCZ) * pixelsPerChunk;
            byte[] colors = chunk.colors();
            for (int i = 0; i < pixelsPerChunk; i++) {
                for (int j = 0; j < pixelsPerChunk; j++) {
                    int index = (j * skip) * samplesPerChunk + i * skip;
                    if (index >= colors.length) {
                        continue;
                    }
                    int packed = colors[index] & 0xFF;
                    if (packed >= 4) {
                        image.setPixelRGBA(baseX + i, baseZ + j, MapColor.getColorFromPackedId(packed));
                    }
                }
            }
        }
        terrainTexture = new DynamicTexture(image);
        Minecraft.getInstance().getTextureManager().register(TERRAIN, terrainTexture);
    }

    @Override
    public void removed() {
        if (terrainTexture != null) {
            Minecraft.getInstance().getTextureManager().release(TERRAIN);
            terrainTexture = null;
        }
        super.removed();
    }

    private int screenX(double worldX) {
        return (int) Math.round((innerLeft + innerRight) / 2.0 + (worldX - centerX) * scale);
    }

    private int screenY(double worldZ) {
        return (int) Math.round((innerTop + innerBottom) / 2.0 + (worldZ - centerZ) * scale);
    }

    private boolean insideView(int x, int y, int margin) {
        return x >= innerLeft + margin && x <= innerRight - margin && y >= innerTop + margin && y <= innerBottom - margin;
    }

    private static void drawBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        graphics.blitSprite(FRAME_SPRITE, x, y, width, height);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(graphics, mouseX, mouseY, partialTick);
        drawBackground(graphics, left, top, panelWidth, panelHeight);
        graphics.drawCenteredString(font, title, width / 2, top - 14, 0xFFFFFF);
        graphics.drawCenteredString(font, hintLine(), width / 2, top + panelHeight + 6, 0xFFFFFF);

        graphics.enableScissor(innerLeft, innerTop, innerRight, innerBottom);
        if (terrainTexture != null) {
            int x0 = screenX(terrainMinX);
            int y0 = screenY(terrainMinZ);
            int w = Math.max(1, Math.round(terrainWidth * ZOOMS[zoomIndex]));
            int h = Math.max(1, Math.round(terrainHeight * ZOOMS[zoomIndex]));
            graphics.blit(TERRAIN, x0, y0, w, h, 0.0F, 0.0F, terrainWidth, terrainHeight, terrainWidth, terrainHeight);
        }

        RoostData.Roost hovered = hoveredRoost(mouseX, mouseY);
        int originX = screenX(origin.getX() + 0.5);
        int originY = screenY(origin.getZ() + 0.5);
        for (RoostData.Roost roost : roosts) {
            if (!roost.pos().equals(origin)) {
                drawRoute(graphics, originX, originY, screenX(roost.pos().getX() + 0.5), screenY(roost.pos().getZ() + 0.5), roost == hovered || roost == selected ? ROUTE_HOVERED : ROUTE);
            }
        }
        for (RoostData.Roost roost : roosts) {
            int x = screenX(roost.pos().getX() + 0.5);
            int y = screenY(roost.pos().getZ() + 0.5);
            if (roost.pos().equals(origin)) {
                graphics.blitSprite(PLAYER_ICON, x - PLAYER_WIDTH / 2, y - PLAYER_HEIGHT + 2, PLAYER_WIDTH, PLAYER_HEIGHT);
                continue;
            }
            boolean active = roost == hovered || roost == selected;
            int color = active ? ROOST_HOVERED_COLOR : ROOST_COLOR;
            graphics.setColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, 1.0F);
            graphics.blitSprite(DESTINATION_ICON, x - ROOST_WIDTH / 2, y - ROOST_HEIGHT / 2, ROOST_WIDTH, ROOST_HEIGHT);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.blitSprite(ROOST_OUTLINE, x - ROOST_WIDTH / 2, y - ROOST_HEIGHT / 2, ROOST_WIDTH, ROOST_HEIGHT);
        }
        FlightView hoveredFlight = hoveredFlight(mouseX, mouseY, partialTick);
        for (FlightView flight : flights.values()) {
            int x = screenX(flight.x(partialTick));
            int y = screenY(flight.z(partialTick));
            drawRoute(graphics, x, y, screenX(flight.data.target().getX() + 0.5), screenY(flight.data.target().getZ() + 0.5), flight == hoveredFlight ? ROUTE_HOVERED : INK);
        }
        for (FlightView flight : flights.values()) {
            graphics.blitSprite(GRIFFIN_ICON, screenX(flight.x(partialTick)) - GRIFFIN_WIDTH / 2, screenY(flight.z(partialTick)) - GRIFFIN_HEIGHT / 2, GRIFFIN_WIDTH, GRIFFIN_HEIGHT);
        }
        graphics.disableScissor();

        if (roosts.size() <= 1) {
            Component empty = Component.translatable("gui.griffins_and_roosts.map.empty");
            graphics.drawString(font, empty, (innerLeft + innerRight - font.width(empty)) / 2, innerBottom - 14, INK, false);
        }

        hoveredArrow = null;
        hoveredRoostCache = hovered;
        hoveredFlightCache = hoveredFlight;
        for (Arrow arrow : arrows(partialTick)) {
            boolean over = !overPopup(mouseX, mouseY) && Math.abs(mouseX - arrow.x()) <= ARROW / 2 + 1 && Math.abs(mouseY - arrow.y()) <= ARROW / 2 + 1;
            if (over) {
                hoveredArrow = arrow;
            }
            if (arrow.flight() != null) {
                graphics.blitSprite(GRIFFIN_ICON, arrow.x() - GRIFFIN_WIDTH / 2, arrow.y() - GRIFFIN_HEIGHT / 2, GRIFFIN_WIDTH, GRIFFIN_HEIGHT);
                continue;
            }
            graphics.pose().pushPose();
            graphics.pose().translate(arrow.x(), arrow.y(), 0.0F);
            graphics.pose().mulPose(Axis.ZP.rotation(arrow.angle()));
            graphics.pose().translate(-(ARROW_WIDTH / 2), -(ARROW_HEIGHT / 2), 0.0F);
            if (over) {
                graphics.setColor((ROOST_HOVERED_COLOR >> 16 & 0xFF) / 255.0F, (ROOST_HOVERED_COLOR >> 8 & 0xFF) / 255.0F, (ROOST_HOVERED_COLOR & 0xFF) / 255.0F, 1.0F);
            }
            graphics.blitSprite(ARROW_ICON, 0, 0, ARROW_WIDTH, ARROW_HEIGHT);
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
            graphics.pose().popPose();
        }

        if (selected != null) {
            graphics.blitSprite(POPUP_SPRITE, popupX, popupY, popupWidth, popupHeight);
            int lineY = popupY + POPUP_PADDING;
            for (Component line : popupLines) {
                graphics.drawString(font, line, popupX + POPUP_PADDING, lineY, 0xFFFFFF);
                lineY += font.lineHeight + 1;
            }
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        RoostData.Roost hovered = hoveredRoostCache;
        FlightView hoveredFlight = hoveredFlightCache;
        FlightView tooltipFlight = hoveredArrow != null ? hoveredArrow.flight() : hoveredFlight;
        if (tooltipFlight != null) {
            graphics.renderComponentTooltip(font, flightTooltip(tooltipFlight, partialTick, hoveredArrow != null), mouseX, mouseY);
            return;
        }
        RoostData.Roost tooltipRoost = hoveredArrow != null ? hoveredArrow.roost() : hovered;
        if (tooltipRoost != null && tooltipRoost != selected) {
            List<Component> lines = new ArrayList<>();
            lines.add(displayName(tooltipRoost));
            if (tooltipRoost.pos().equals(origin)) {
                lines.add(Component.translatable("gui.griffins_and_roosts.map.you_are_here"));
            } else {
                int distance = (int) Math.sqrt(tooltipRoost.pos().distSqr(origin));
                lines.add(Component.translatable("gui.griffins_and_roosts.map.distance", distance).withStyle(ChatFormatting.GRAY));
                if (flightSpeed > 0.0F) {
                    lines.add(Component.translatable("gui.griffins_and_roosts.map.eta", formatEta(distance / (flightSpeed * 20.0F) + ETA_OVERHEAD_SECONDS)).withStyle(ChatFormatting.GRAY));
                }
                if (hoveredArrow != null) {
                    lines.add(Component.translatable("gui.griffins_and_roosts.map.arrow_hint"));
                } else {
                    lines.add(Component.translatable("gui.griffins_and_roosts.map.hint"));
                }
            }
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    private static Component formatEta(float seconds) {
        int rounded = Math.max(5, Math.round(seconds / 5.0F) * 5);
        return Component.translatable("gui.griffins_and_roosts.map.eta_time", rounded / 60, String.format("%02d", rounded % 60));
    }

    private List<Component> flightTooltip(FlightView flight, float partialTick, boolean arrow) {
        List<Component> lines = new ArrayList<>();
        lines.add(flight.data.name().isEmpty() ? Component.translatable("gui.griffins_and_roosts.map.griffin") : Component.literal(flight.data.name()));
        BlockPos target = flight.data.target();
        Component targetName = roosts.stream().filter(roost -> roost.pos().equals(target)).findFirst().map(RoostMapScreen::displayName)
                .orElse(Component.translatable("gui.griffins_and_roosts.roost_at", target.getX(), target.getZ()));
        lines.add(switch (flight.data.state()) {
            case Griffin.DELIVERING -> Component.translatable("gui.griffins_and_roosts.map.flight.delivering", targetName);
            case Griffin.FETCHING -> Component.translatable("gui.griffins_and_roosts.map.flight.fetching");
            case Griffin.RETURNING -> Component.translatable("gui.griffins_and_roosts.map.flight.returning");
            default -> Component.translatable("gui.griffins_and_roosts.map.flight.carrying", targetName);
        });
        double dx = target.getX() + 0.5 - flight.x(partialTick);
        double dz = target.getZ() + 0.5 - flight.z(partialTick);
        int distance = (int) Math.sqrt(dx * dx + dz * dz);
        lines.add(Component.translatable("gui.griffins_and_roosts.map.flight.distance", distance).withStyle(ChatFormatting.GRAY));
        if (flightSpeed > 0.0F) {
            lines.add(Component.translatable("gui.griffins_and_roosts.map.eta", formatEta(distance / (flightSpeed * 20.0F))).withStyle(ChatFormatting.GRAY));
        }
        if (arrow) {
            lines.add(Component.translatable("gui.griffins_and_roosts.map.arrow_hint"));
        }
        return lines;
    }

    private List<Arrow> arrows(float partialTick) {
        List<Arrow> arrows = new ArrayList<>();
        for (RoostData.Roost roost : roosts) {
            addArrow(arrows, roost, null, screenX(roost.pos().getX() + 0.5), screenY(roost.pos().getZ() + 0.5));
        }
        for (FlightView flight : flights.values()) {
            addArrow(arrows, null, flight, screenX(flight.x(partialTick)), screenY(flight.z(partialTick)));
        }
        return arrows;
    }

    private void addArrow(List<Arrow> arrows, @Nullable RoostData.Roost roost, @Nullable FlightView flight, int x, int y) {
        if (insideView(x, y, ICON / 2)) {
            return;
        }
        double cx = (innerLeft + innerRight) / 2.0;
        double cy = (innerTop + innerBottom) / 2.0;
        double halfW = (innerRight - innerLeft) / 2.0 - ARROW;
        double halfH = (innerBottom - innerTop) / 2.0 - ARROW;
        double dx = x - cx;
        double dy = y - cy;
        double factor = Math.min(halfW / Math.max(Math.abs(dx), 1.0E-4), halfH / Math.max(Math.abs(dy), 1.0E-4));
        float angle = flight != null ? 0.0F : (float) Math.atan2(dx, -dy);
        arrows.add(new Arrow(roost, flight, (int) Math.round(cx + dx * factor), (int) Math.round(cy + dy * factor), angle));
    }

    private @Nullable FlightView hoveredFlight(double mouseX, double mouseY, float partialTick) {
        if (!insideView((int) mouseX, (int) mouseY, 0) || overPopup(mouseX, mouseY)) {
            return null;
        }
        for (FlightView flight : flights.values()) {
            if (Math.abs(mouseX - screenX(flight.x(partialTick))) <= GRIFFIN_WIDTH / 2.0 + 1 && Math.abs(mouseY - screenY(flight.z(partialTick))) <= GRIFFIN_HEIGHT / 2.0 + 1) {
                return flight;
            }
        }
        return null;
    }

    private void drawRoute(GuiGraphics graphics, int fromX, int fromY, int toX, int toY, int color) {
        double dx = toX - fromX;
        double dy = toY - fromY;
        double length = Math.sqrt(dx * dx + dy * dy);
        for (double step = ICON / 2.0; step < length - ICON / 2.0; step += 5.0) {
            int x = fromX + (int) Math.round(dx * step / length);
            int y = fromY + (int) Math.round(dy * step / length);
            graphics.fill(x - 1, y - 1, x + 1, y + 1, color);
        }
    }

    private @Nullable RoostData.Roost hoveredRoost(double mouseX, double mouseY) {
        if (!insideView((int) mouseX, (int) mouseY, 0) || overPopup(mouseX, mouseY)) {
            return null;
        }
        for (RoostData.Roost roost : roosts) {
            int x = screenX(roost.pos().getX() + 0.5);
            int y = screenY(roost.pos().getZ() + 0.5);
            if (Math.abs(mouseX - x) <= ICON / 2.0 && Math.abs(mouseY - y) <= ICON / 2.0) {
                return roost;
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        dragged = false;
        dragDistance = 0.0;
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        if (overPopup(mouseX, mouseY)) {
            return true;
        }
        if (selected != null) {
            closePopup();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0) {
            dragDistance += Math.abs(dragX) + Math.abs(dragY);
            if (dragDistance > DRAG_THRESHOLD) {
                dragged = true;
            }
            centerX -= dragX / scale;
            centerZ -= dragY / scale;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if ((button == 0 || button == 1) && !dragged && !overPopup(mouseX, mouseY)) {
            for (Arrow arrow : arrows(0.0F)) {
                if (Math.abs(mouseX - arrow.x()) <= ARROW / 2.0 + 1 && Math.abs(mouseY - arrow.y()) <= ARROW / 2.0 + 1) {
                    if (arrow.flight() != null) {
                        centerX = arrow.flight().x(0.0F);
                        centerZ = arrow.flight().z(0.0F);
                    } else if (arrow.roost() != null) {
                        centerX = arrow.roost().pos().getX() + 0.5;
                        centerZ = arrow.roost().pos().getZ() + 0.5;
                    }
                    return true;
                }
            }
            RoostData.Roost roost = hoveredRoost(mouseX, mouseY);
            if (roost != null) {
                selected = roost;
                anchorX = (int) mouseX;
                anchorY = (int) mouseY;
                rebuildButtons();
                return true;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (scrollY == 0.0) {
            return false;
        }
        double worldX = centerX + (mouseX - (innerLeft + innerRight) / 2.0) / scale;
        double worldZ = centerZ + (mouseY - (innerTop + innerBottom) / 2.0) / scale;
        zoomIndex = Mth.clamp(zoomIndex + (scrollY > 0.0 ? 1 : -1), 0, ZOOMS.length - 1);
        applyZoom();
        centerX = worldX - (mouseX - (innerLeft + innerRight) / 2.0) / scale;
        centerZ = worldZ - (mouseY - (innerTop + innerBottom) / 2.0) / scale;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && selected != null) {
            closePopup();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
