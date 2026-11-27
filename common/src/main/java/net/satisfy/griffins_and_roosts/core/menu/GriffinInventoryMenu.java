package net.satisfy.griffins_and_roosts.core.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.satisfy.griffins_and_roosts.core.entity.Griffin;
import net.satisfy.griffins_and_roosts.core.registry.MenuTypeRegistry;
import net.satisfy.griffins_and_roosts.core.registry.ObjectRegistry;

public class GriffinInventoryMenu extends HorseInventoryMenu {
    public static final int GEAR_X = 8;
    public static final int GEAR_Y = 36;
    public static final int UTILITY_Y = 54;
    private static final int SADDLE_SLOT = 0;
    private static final int GEAR_SLOT = 1;
    private static final int CARGO_START = 2;
    private static final int PLAYER_SLOTS = 36;
    private final Griffin griffin;
    private final int columns;
    private final int cargoEnd;
    private final int utilitySlot;

    public GriffinInventoryMenu(int containerId, Inventory playerInventory, Container container, Griffin griffin, int columns) {
        super(containerId, playerInventory, container, griffin, columns);
        this.griffin = griffin;
        this.columns = columns;
        Slot saddle = new Slot(container, 0, 8, 18) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return (stack.is(Items.SADDLE) || stack.is(ObjectRegistry.DOUBLE_SADDLE.get())) && !hasItem() && griffin.isSaddleable();
            }

            @Override
            public boolean isActive() {
                return griffin.isSaddleable();
            }
        };
        replace(SADDLE_SLOT, saddle);
        Slot gear = new Slot(griffin.getBodyArmorAccess(), 0, GEAR_X, GEAR_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return griffin.isGearItem(stack) && !hasItem();
            }

            @Override
            public boolean mayPickup(Player player) {
                return griffin.canRemoveGear();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean isActive() {
                return griffin.canUseSlot(net.minecraft.world.entity.EquipmentSlot.BODY);
            }
        };
        replace(GEAR_SLOT, gear);
        this.cargoEnd = CARGO_START + columns * 3;
        this.utilitySlot = slots.size();
        addSlot(new Slot(griffin.getUtilityAccess(), 0, GEAR_X, UTILITY_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return griffin.isUtilityItem(stack) && !hasItem();
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean isActive() {
                return griffin.canUseSlot(net.minecraft.world.entity.EquipmentSlot.BODY);
            }
        });
    }

    public static GriffinInventoryMenu fromNetwork(int containerId, Inventory playerInventory, FriendlyByteBuf buf) {
        int entityId = buf.readVarInt();
        int columns = buf.readVarInt();
        Griffin griffin = (Griffin) playerInventory.player.level().getEntity(entityId);
        return new GriffinInventoryMenu(containerId, playerInventory, new SimpleContainer(AbstractHorse.getInventorySize(columns)), griffin, columns);
    }

    private void replace(int index, Slot slot) {
        slot.index = index;
        slots.set(index, slot);
    }

    public Griffin griffin() {
        return griffin;
    }

    public int columns() {
        return columns;
    }

    @Override
    public MenuType<?> getType() {
        return MenuTypeRegistry.GRIFFIN_INVENTORY.get();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        int playerStart = cargoEnd;
        int playerEnd = playerStart + PLAYER_SLOTS;
        if (index == utilitySlot) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < playerStart) {
            if (!moveItemStackTo(stack, playerStart, playerEnd, true)) {
                return ItemStack.EMPTY;
            }
        } else if (slots.get(GEAR_SLOT).mayPlace(stack)) {
            if (!moveItemStackTo(stack, GEAR_SLOT, GEAR_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slots.get(utilitySlot).mayPlace(stack)) {
            if (!moveItemStackTo(stack, utilitySlot, utilitySlot + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (slots.get(SADDLE_SLOT).mayPlace(stack)) {
            if (!moveItemStackTo(stack, SADDLE_SLOT, SADDLE_SLOT + 1, false)) {
                return ItemStack.EMPTY;
            }
        } else if (cargoEnd > CARGO_START && moveItemStackTo(stack, CARGO_START, cargoEnd, false)) {
            slot.setChanged();
        } else {
            int hotbar = playerEnd - 9;
            if (index < hotbar ? !moveItemStackTo(stack, hotbar, playerEnd, false) : !moveItemStackTo(stack, playerStart, hotbar, false)) {
                return ItemStack.EMPTY;
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }
}
