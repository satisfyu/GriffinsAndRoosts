package net.satisfy.griffins_and_roosts.core.registry;

import dev.architectury.registry.CreativeTabRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.core.item.ArchitecturySpawnEggItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.satisfy.griffins_and_roosts.core.item.DoubleSaddleItem;
import net.satisfy.griffins_and_roosts.core.item.FlareGunItem;
import net.satisfy.griffins_and_roosts.core.item.FlightGogglesItem;
import net.satisfy.griffins_and_roosts.core.item.GriffinRiderArmorItem;
import net.minecraft.Util;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import java.util.EnumMap;
import java.util.List;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.satisfy.griffins_and_roosts.core.block.GriffinRoostBlock;
import net.satisfy.griffins_and_roosts.core.block.GriffinEggBlock;
import net.satisfy.griffins_and_roosts.GriffinRoosts;

public class ObjectRegistry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.BLOCK);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.ITEM);
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS = DeferredRegister.create(GriffinRoosts.MOD_ID, Registries.ARMOR_MATERIAL);

    public static final RegistrySupplier<ArmorMaterial> GRIFFIN_RIDER_MATERIAL = ARMOR_MATERIALS.register("griffin_rider", () -> new ArmorMaterial(
            Util.make(new EnumMap<>(ArmorItem.Type.class), map -> {
                map.put(ArmorItem.Type.HELMET, 1);
                map.put(ArmorItem.Type.CHESTPLATE, 3);
                map.put(ArmorItem.Type.LEGGINGS, 2);
                map.put(ArmorItem.Type.BOOTS, 1);
                map.put(ArmorItem.Type.BODY, 3);
            }),
            15, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Items.LEATHER),
            List.of(new ArmorMaterial.Layer(GriffinRoosts.identifier("griffin_rider"), "", true), new ArmorMaterial.Layer(GriffinRoosts.identifier("griffin_rider"), "_overlay", false)),
            0.0F, 0.0F));

    public static final RegistrySupplier<Block> GRIFFIN_ROOST = BLOCKS.register("griffin_roost", () -> new GriffinRoostBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(1.5F).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistrySupplier<Item> GRIFFIN_ROOST_ITEM = ITEMS.register("griffin_roost", () -> new BlockItem(GRIFFIN_ROOST.get(), new Item.Properties()));
    public static final RegistrySupplier<Block> GRIFFIN_EGG = BLOCKS.register("griffin_egg", () -> new GriffinEggBlock(BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_WHITE).strength(0.5F).sound(SoundType.METAL).noOcclusion()));
    public static final RegistrySupplier<Item> GRIFFIN_EGG_ITEM = ITEMS.register("griffin_egg", () -> new BlockItem(GRIFFIN_EGG.get(), new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> GRIFFIN_FEATHER = ITEMS.register("griffin_feather", () -> new Item(new Item.Properties()));
    public static final RegistrySupplier<Item> GRIFFIN_FEED = ITEMS.register("griffin_feed", () -> new Item(new Item.Properties()));
    public static final RegistrySupplier<Item> FLIGHT_GOGGLES = ITEMS.register("flight_goggles", () -> new FlightGogglesItem(new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> FLARE_GUN = ITEMS.register("flare_gun", () -> new FlareGunItem(new Item.Properties().durability(8)));
    public static final RegistrySupplier<Item> DOUBLE_SADDLE = ITEMS.register("double_saddle", () -> new DoubleSaddleItem(new Item.Properties().stacksTo(1)));
    public static final RegistrySupplier<Item> GRIFFIN_BRIDLE = ITEMS.register("griffin_bridle", () -> gear("griffin_bridle", 0.15));
    public static final RegistrySupplier<Item> GRIFFIN_RIDER_CAP = ITEMS.register("griffin_rider_cap", () -> riderArmor(ArmorItem.Type.HELMET));
    public static final RegistrySupplier<Item> GRIFFIN_RIDER_JACKET = ITEMS.register("griffin_rider_jacket", () -> riderArmor(ArmorItem.Type.CHESTPLATE));
    public static final RegistrySupplier<Item> GRIFFIN_RIDER_TROUSERS = ITEMS.register("griffin_rider_trousers", () -> riderArmor(ArmorItem.Type.LEGGINGS));
    public static final RegistrySupplier<Item> GRIFFIN_RIDER_BOOTS = ITEMS.register("griffin_rider_boots", () -> riderArmor(ArmorItem.Type.BOOTS));
    public static final TagKey<Item> GRIFFIN_FAVORITES = TagKey.create(Registries.ITEM, GriffinRoosts.identifier("griffin_favorites"));
    public static final RegistrySupplier<Item> GRIFFIN_SPAWN_EGG = ITEMS.register("griffin_spawn_egg", () -> new ArchitecturySpawnEggItem(EntityTypeRegistry.GRIFFIN, 0x8A5A2E, 0xF2E6C8, new Item.Properties()));

    private static Item riderArmor(ArmorItem.Type type) {
        return new GriffinRiderArmorItem(GRIFFIN_RIDER_MATERIAL, type, new Item.Properties().durability(type.getDurability(10)));
    }

    private static Item gear(String name, double speed) {
        ResourceLocation id = GriffinRoosts.identifier(name);
        ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder();
        modifiers.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(id, speed, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.BODY);
        return new Item(new Item.Properties().stacksTo(1).attributes(modifiers.build()));
    }

    public static void init() {
        ARMOR_MATERIALS.register();
        BLOCKS.register();
        ITEMS.register();
        CreativeTabRegistry.append(CreativeModeTabs.SPAWN_EGGS, GRIFFIN_SPAWN_EGG);
    }
}
