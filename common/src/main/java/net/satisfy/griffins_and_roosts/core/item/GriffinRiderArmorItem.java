package net.satisfy.griffins_and_roosts.core.item;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.satisfy.foundation.armor.DyeableArmorItem;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

public class GriffinRiderArmorItem extends DyeableArmorItem {
    public static final int DEFAULT_COLOR = 0x7A3A35;
    private static final ResourceLocation TEXTURE = GriffinRoosts.identifier("models/armor/griffin_rider");
    private static final ResourceLocation OVERLAY = GriffinRoosts.identifier("models/armor/griffin_rider_overlay");
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public GriffinRiderArmorItem(Holder<ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, DEFAULT_COLOR, properties, TEXTURE, OVERLAY);
    }

    public static boolean wearsFullSet(LivingEntity entity) {
        for (EquipmentSlot slot : SLOTS) {
            if (!(entity.getItemBySlot(slot).getItem() instanceof GriffinRiderArmorItem)) {
                return false;
            }
        }
        return true;
    }

    public ResourceLocation getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean innerModel) {
        return layer.dyeable() ? getTexture() : getOverlayTexture();
    }
}
