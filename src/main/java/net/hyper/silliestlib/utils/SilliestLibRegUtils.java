package net.hyper.silliestlib.utils;

import com.google.common.collect.ImmutableSet;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.hyper.silliestlib.SilliestLib;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.StatFormatter;
import net.minecraft.stats.StatType;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.decoration.painting.PaintingVariant;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.equipment.*;
import net.minecraft.world.item.trading.TradeSet;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BannerPattern;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.*;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

public interface SilliestLibRegUtils {
    // Misc
    static <T> ResourceKey<T> createResourceKey(ResourceKey<? extends Registry<T>> registry, String id) {
        return ResourceKey.create(registry, SilliestLib.cid(id));
    }
    static void addSupportedBlocks(BlockEntityType<?> type, Block... blocks) {
        for(Block block : blocks) type.addValidBlock(block);
    }
    static void addFlammableBlockFromExistingBlock(Block instance, Block block, Block baseBlock) {
        int igniteOdds = FlammableBlockRegistry.getInstance(instance).get(baseBlock).getIgniteOdds();
        int burnOdds = FlammableBlockRegistry.getInstance(instance).get(baseBlock).getBurnOdds();
        FlammableBlockRegistry.getInstance(instance).add(block, igniteOdds, burnOdds);
        SilliestLib.LOGGER.debug("igniteOdds({}) and burnOdds({}) for {} successfully copied from {}", igniteOdds, burnOdds, getBlockKey(baseBlock), getBlockKey(block));
    }
    static void addFlammableBlockFromExistingBlock(Block block, Block baseBlock) {
        addFlammableBlockFromExistingBlock(Blocks.FIRE, block, baseBlock);
    }

    // Armor Material
    static ArmorMaterial createArmorMaterial(ResourceKey<EquipmentAsset> equipmentAsset, TagKey<Item> repairable, Holder<SoundEvent> equipSound, int durability, int bootsDefense, int legsDefense, int chestplateDefense, int helmetDefense, int bodyDefense, int enchantmentValue, int toughness, int knockbackResistance) {
        return new ArmorMaterial(durability, ArmorMaterials.makeDefense(bootsDefense, legsDefense, chestplateDefense, helmetDefense, bodyDefense), enchantmentValue, equipSound, toughness, knockbackResistance, repairable, equipmentAsset);
    }

    // Banner Pattern
    static void regBannerPattern(BootstrapContext<BannerPattern> context, ResourceKey<BannerPattern> key) {
        context.register(key, new BannerPattern(key.identifier(), "block.minecraft.banner." + key.identifier().toShortLanguageKey()));
    }
    static ResourceKey<BannerPattern> createBannerPatternKey(String id) {
        return createResourceKey(Registries.BANNER_PATTERN, id);
    }

    // Biome
    static void regBiome(BootstrapContext<Biome> context, ResourceKey<Biome> key, Biome biome) {
        context.register(key, biome);
    }
    static ResourceKey<Biome> createBiomeKey(String id) {
        return createResourceKey(Registries.BIOME, id);
    }

    // Block
    static Block regBlock(BlockItemId id, Function<BlockBehaviour.Properties, Block> func, BlockBehaviour.Properties properties) {
        return Registry.register(BuiltInRegistries.BLOCK, id.block(), func.apply(properties.setId(id.block())));
    }
    static Block regBlock(BlockItemId id, BlockBehaviour.Properties properties) {
        return regBlock(id, Block::new, properties);
    }
    static Block regBlock(BlockItemId id, Block baseBlock) {
        return regBlock(id, baseBlock.properties());
    }
    static ResourceKey<Block> createBlockKey(String id) {
        return createResourceKey(Registries.BLOCK, id);
    }
    static Identifier getBlockKey(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }
    static String getBlockName(Block block) {
        return getBlockKey(block).getPath();
    }

    static BlockItemId createBlockItemId(String blockName, String itemName) {
        return BlockItemId.create(SilliestLib.cid(blockName), SilliestLib.cid(itemName));
    }
    static BlockItemId createBlockItemId(String name) {
        return createBlockItemId(name, name);
    }

    static Block regStairBlock(BlockItemId id, Block baseBlock, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new StairBlock(baseBlock.defaultBlockState(), p), baseProperties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE));
    }
    static Block regStairBlock(BlockItemId id, Block baseBlock) {
        return regStairBlock(id, baseBlock, baseBlock.properties());
    }
    static Block regSlabBlock(BlockItemId id, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, SlabBlock::new, baseProperties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE));
    }
    static Block regSlabBlock(BlockItemId id, Block baseBlock) {
        return regSlabBlock(id, baseBlock.properties());
    }
    static Block regSlabBlock(BlockItemId id, BlockBehaviour.Properties baseProperties, float destroyTime) {
        return regSlabBlock(id, baseProperties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE).destroyTime(destroyTime));
    }
    static Block regSlabBlock(BlockItemId id, Block baseBlock, float destroyTime) {
        return regSlabBlock(id, baseBlock.properties(), destroyTime);
    }
    static Block regSlabBlock(BlockItemId id, BlockBehaviour.Properties baseProperties, float destroyTime, float explosionResistance) {
        return regSlabBlock(id, baseProperties.isViewBlocking(Blocks.NEAR_PLANE_INTERSECTS_OUTLINE).strength(destroyTime, explosionResistance));
    }
    static Block regSlabBlock(BlockItemId id, Block baseBlock, float destroyTime, float explosionResistance) {
        return regSlabBlock(id, baseBlock.properties(), destroyTime, explosionResistance);
    }
    static Block regWallBlock(BlockItemId id, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, WallBlock::new, baseProperties.forceSolidOn());
    }
    static Block regWallBlock(BlockItemId id, Block baseBlock) {
        return regWallBlock(id, baseBlock.properties());
    }
    static Block regRotatedPillarBlock(BlockItemId id, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, RotatedPillarBlock::new, baseProperties.forceSolidOn());
    }
    static Block regRotatedPillarBlock(BlockItemId id, Block baseBlock) {
        return regRotatedPillarBlock(id, baseBlock.properties());
    }
    static Block regFenceBlock(BlockItemId id, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, FenceBlock::new, baseProperties.forceSolidOn());
    }
    static Block regFenceBlock(BlockItemId id, Block baseBlock) {
        return regFenceBlock(id, baseBlock.properties());
    }
    static Block regFenceGateBlock(BlockItemId id, WoodType woodType, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new FenceGateBlock(woodType, p), baseProperties.forceSolidOn());
    }
    static Block regFenceGateBlock(BlockItemId id, WoodType woodType, Block baseBlock) {
        return regFenceGateBlock(id, woodType, baseBlock.properties());
    }
    static Block regDoorBlock(BlockItemId id, BlockSetType blockSetType, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new DoorBlock(blockSetType, p), baseProperties.forceSolidOn());
    }
    static Block regDoorBlock(BlockItemId id, BlockSetType blockSetType, Block baseBlock) {
        return regDoorBlock(id, blockSetType, baseBlock.properties());
    }
    static Block regTrapdoorBlock(BlockItemId id, BlockSetType blockSetType, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new TrapDoorBlock(blockSetType, p), baseProperties.forceSolidOn());
    }
    static Block regTrapdoorBlock(BlockItemId id, BlockSetType blockSetType, Block baseBlock) {
        return regTrapdoorBlock(id, blockSetType, baseBlock.properties());
    }
    static Block regPressurePlateBlock(BlockItemId id, BlockSetType blockSetType, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new PressurePlateBlock(blockSetType, p), baseProperties.forceSolidOn());
    }
    static Block regPressurePlateBlock(BlockItemId id, BlockSetType blockSetType, Block baseBlock) {
        return regPressurePlateBlock(id, blockSetType, baseBlock.properties());
    }
    static Block regButtonBlock(BlockItemId id, BlockSetType blockSetType, int ticksToStayPressed, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, p -> new ButtonBlock(blockSetType, ticksToStayPressed, p), baseProperties.forceSolidOn());
    }
    static Block regButtonBlock(BlockItemId id, BlockSetType blockSetType, int ticksToStayPressed, Block baseBlock) {
        return regButtonBlock(id, blockSetType, ticksToStayPressed, baseBlock.properties());
    }
    static Block regShelfBlock(BlockItemId id, BlockBehaviour.Properties baseProperties) {
        return regBlock(id, ShelfBlock::new, baseProperties.forceSolidOn());
    }
    static Block regShelfBlock(BlockItemId id, Block baseBlock) {
        return regShelfBlock(id, baseBlock.properties());
    }

    // Creative Mode Tab
    static CreativeModeTab regCreativeModeTab(ResourceKey<CreativeModeTab> id, CreativeModeTab creativeModeTab) {
        return Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, creativeModeTab);
    }
    static ResourceKey<CreativeModeTab> createCreativeModeTabKey(String id) {
        return createResourceKey(Registries.CREATIVE_MODE_TAB, id);
    }
    static Identifier getCreativeModeTabKey(CreativeModeTab creativeModeTab) {
        return BuiltInRegistries.CREATIVE_MODE_TAB.getKey(creativeModeTab);
    }
    static String getCreativeModeTabName(CreativeModeTab creativeModeTab) {
        return getCreativeModeTabKey(creativeModeTab).getPath();
    }

    // Damage Type
    static void regDamageType(BootstrapContext<DamageType> context, ResourceKey<DamageType> key, DamageType damageType) {
        context.register(key, damageType);
    }
    static DamageSource createDamageSource(Level level, ResourceKey<DamageType> key) {
        return new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(key));
    }
    static ResourceKey<DamageType> createDamageTypeKey(String id) {
        return createResourceKey(Registries.DAMAGE_TYPE, id);
    }

    // Data Component Type
    static <T> DataComponentType<T> regDataComponentType(String id, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, SilliestLib.cid(id), builder.apply(DataComponentType.builder()).build());
    }
    static ResourceKey<DataComponentType<?>> createDataComponentTypeKey(String id) {
        return createResourceKey(Registries.DATA_COMPONENT_TYPE, id);
    }
    static Identifier getDataComponentTypeKey(DataComponentType<?> dataComponentType) {
        return BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(dataComponentType);
    }
    static String getDataComponentTypeName(DataComponentType<?> dataComponentType) {
        return getDataComponentTypeKey(dataComponentType).getPath();
    }

    // Equipment Asset
    static ResourceKey<EquipmentAsset> createEquipmentAssetKey(String id) {
        return createResourceKey(EquipmentAssets.ROOT_ID, id);
    }

    // Enchantment
    static void regEnchantment(BootstrapContext<Enchantment> context, ResourceKey<Enchantment> key, Enchantment.Builder builder) {
        context.register(key, builder.build(key.identifier()));
    }
    static ResourceKey<Enchantment> createEnchantmentKey(String id) {
        return createResourceKey(Registries.ENCHANTMENT, id);
    }

    // Entity
    static <T extends Entity> EntityType<T> regEntityType(ResourceKey<EntityType<?>> id, EntityType.Builder<T> builder) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id.identifier(), builder.build(id));
    }
    static <T extends LivingEntity> EntityType<T> regEntityType(ResourceKey<EntityType<?>> id, EntityType.Builder<T> builder, AttributeSupplier.Builder attributeBuilder) {
        EntityType<T> type = regEntityType(id, builder);
        FabricDefaultAttributeRegistry.register(type, attributeBuilder);
        return type;
    }
    static ResourceKey<EntityType<?>> createEntityTypeKey(String id) {
        return createResourceKey(Registries.ENTITY_TYPE, id);
    }
    static Identifier getEntityTypeKey(EntityType<?> entityType) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(entityType);
    }
    static String getEntityTypeName(EntityType<?> entityType) {
        return getEntityTypeKey(entityType).getPath();
    }

    // Block Entity
    static <T extends BlockEntityType<?>> T regBlockEntityType(ResourceKey<BlockEntityType<?>> id, T blockEntityType) {
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id.identifier(), blockEntityType);
    }
    static ResourceKey<BlockEntityType<?>> createBlockEntityTypeKey(String id) {
        return createResourceKey(Registries.BLOCK_ENTITY_TYPE, id);
    }
    static Identifier getBlockEntityTypeKey(BlockEntityType<?> entityType) {
        return BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entityType);
    }
    static String getBlockEntityTypeName(BlockEntityType<?> blockEntityType) {
        return getBlockEntityTypeKey(blockEntityType).getPath();
    }

    // Feature
    static ResourceKey<Feature> createFeatureKey(String id) {
        return createResourceKey(Registries.FEATURE, id);
    }

    // Fluid
    static <T extends Fluid> T regFluid(ResourceKey<Fluid> id, T fluid) {
        return Registry.register(BuiltInRegistries.FLUID, id, fluid);
    }
    static ResourceKey<Fluid> createFluidKey(String id) {
        return createResourceKey(Registries.FLUID, id);
    }
    static Identifier getFluidKey(Fluid fluid) {
        return BuiltInRegistries.FLUID.getKey(fluid);
    }
    static String getFluidName(Fluid fluid) {
        return getFluidKey(fluid).getPath();
    }

    // Game Event
    static Holder.Reference<GameEvent> regGameEvent(final String id, final int notificationRadius) {
        return Registry.registerForHolder(BuiltInRegistries.GAME_EVENT, SilliestLib.cid(id), new GameEvent(notificationRadius));
    }
    static Holder.Reference<GameEvent> regGameEvent(final String id) {
        return regGameEvent(id, 16);
    }
    static ResourceKey<GameEvent> createGameEventKey(String id) {
        return createResourceKey(Registries.GAME_EVENT, id);
    }
    static Identifier getGameEventKey(GameEvent gameEvent) {
        return BuiltInRegistries.GAME_EVENT.getKey(gameEvent);
    }
    static String getGameEventName(GameEvent gameEvent) {
        return getGameEventKey(gameEvent).getPath();
    }
    
    // Game Rule
    static <T> GameRule<T> regGameRule(final String id, final GameRuleCategory category, final GameRuleType typeHint, final SerializableArgument.ContextFree<T> argumentType, final Codec<T> codec, final T defaultValue, final FeatureFlagSet requiredFeatures, final GameRules.VisitorCaller<T> visitorCaller, final ToIntFunction<T> commandResultFunction) {
        return Registry.register(BuiltInRegistries.GAME_RULE, id, new GameRule<>(category, typeHint, argumentType, visitorCaller, codec, commandResultFunction, defaultValue, requiredFeatures));
    }
    static GameRule<Boolean> regBooleanGameRule(final String id, final GameRuleCategory category, final boolean defaultValue) {
        return regGameRule(id, category, GameRuleType.BOOL, BooleanArgument.INSTANCE, Codec.BOOL, defaultValue, FeatureFlagSet.of(), GameRuleTypeVisitor::visitBoolean, (b) -> b ? 1 : 0);
    }
    static GameRule<Integer> regIntegerGameRule(final String id, final GameRuleCategory category, final int defaultValue, final MinMaxBounds.Bounds<Integer> bounds, final FeatureFlagSet requiredFeatures) {
        return regGameRule(id, category, GameRuleType.INT, new IntegerArgument(bounds), ExtraCodecs.inRange(Codec.INT, bounds.asRange()), defaultValue, requiredFeatures, GameRuleTypeVisitor::visitInteger, (i) -> i);
    }
    static GameRule<Integer> regIntegerGameRule(final String id, final GameRuleCategory category, final int defaultValue, final int min, final int max, final FeatureFlagSet requiredFeatures) {
        return regIntegerGameRule(id, category, defaultValue, MinMaxBounds.Bounds.between(min, max), requiredFeatures);
    }
    static GameRule<Integer> regIntegerGameRule(final String id, final GameRuleCategory category, final int defaultValue, final int min, final int max) {
        return regIntegerGameRule(id, category, defaultValue, min, max, FeatureFlagSet.of());
    }
    static GameRule<Integer> regIntegerGameRule(final String id, final GameRuleCategory category, final int defaultValue, final int min) {
        return regIntegerGameRule(id, category, defaultValue, MinMaxBounds.Bounds.atLeast(min), FeatureFlagSet.of());
    }
    static ResourceKey<GameRule<?>> createGameRuleKey(String id) {
        return createResourceKey(Registries.GAME_RULE, id);
    }
    static Identifier getGameRuleKey(GameRule<?> gameRule) {
        return BuiltInRegistries.GAME_RULE.getKey(gameRule);
    }
    static String getGameRuleName(GameRule<?> gameRule) {
        return getGameRuleKey(gameRule).getPath();
    }

    // Item
    static Item regItem(ResourceKey<Item> id, Function<Item.Properties, Item> func, Item.Properties properties) {
        return Registry.register(BuiltInRegistries.ITEM, id, func.apply(properties.setId(id)));
    }
    static Item regItem(ResourceKey<Item> id, Function<Item.Properties, Item> func) {
        return regItem(id, func, new Item.Properties());
    }
    static Item regItem(ResourceKey<Item> id, Item.Properties properties) {
        return regItem(id, Item::new, properties);
    }
    static Item regItem(ResourceKey<Item> id) {
        return regItem(id, new Item.Properties());
    }
    static ResourceKey<Item> createItemKey(String id) {
        return createResourceKey(Registries.ITEM, id);
    }
    static Identifier getItemKey(ItemLike itemLike) {
        return BuiltInRegistries.ITEM.getKey(itemLike.asItem());
    }
    static String getItemName(ItemLike itemLike) {
        return getItemKey(itemLike).getPath();
    }

    static Item regBlockItem(BlockItemId id, Function<Item.Properties, Item> func, Item.Properties properties) {
        return regItem(id.item(), func, properties.useBlockDescriptionPrefix());
    }
    static Item regBlockItem(BlockItemId id, Block block, Item.Properties properties) {
        return regBlockItem(id, p -> new BlockItem(block, p), properties);
    }
    static Item regBlockItem(BlockItemId id, Block block) {
        return regBlockItem(id, block, new Item.Properties());
    }
    static Item regDoubleHighBlockItem(BlockItemId id, Block block, Item.Properties properties) {
        return regBlockItem(id, p -> new DoubleHighBlockItem(block, p), properties);
    }
    static Item regDoubleHighBlockItem(BlockItemId id, Block block) {
        return regDoubleHighBlockItem(id, block, new Item.Properties());
    }
    static Item regBoatItem(ResourceKey<Item> id, EntityType<? extends AbstractBoat> boatEntity, Item.Properties properties) {
        return regItem(id, BoatItem::new, properties.cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).stacksTo(1).spawns(boatEntity).dispensed(DispenseBehaviorIds.BOAT));
    }
    static Item regBoatItem(ResourceKey<Item> id, EntityType<? extends AbstractBoat> boatEntity) {
        return regBoatItem(id, boatEntity, new Item.Properties());
    }
    static Item regMinecartItem(ResourceKey<Item> id, EntityType<? extends AbstractMinecart> minecartEntity, Item.Properties properties) {
        return regItem(id, MinecartItem::new, properties.stacksTo(1).spawns(minecartEntity).dispensed(DispenseBehaviorIds.MINECART));
    }
    static Item regMinecartItem(ResourceKey<Item> id, EntityType<? extends AbstractMinecart> minecartEntity) {
        return regMinecartItem(id, minecartEntity, new Item.Properties());
    }
    static Item regSpawnEggItem(ResourceKey<Item> id, EntityType<?> entity, Item.Properties properties) {
        return regItem(id, SpawnEggItem::new, properties.spawns(entity).dispensed(DispenseBehaviorIds.SPAWN_EGG));
    }
    static Item regSpawnEggItem(ResourceKey<Item> id, EntityType<?> entity) {
        return regSpawnEggItem(id, entity, new Item.Properties());
    }
    static Item regSwordItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDamageBaseline, float attackSpeedBaseline) {
        return regItem(id, new Item.Properties().sword(toolMaterial, attackDamageBaseline, attackSpeedBaseline));
    }
    static Item regAxeItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDamageBaseline, float attackSpeedBaseline) {
        return regItem(id, new Item.Properties().axe(toolMaterial, attackDamageBaseline, attackSpeedBaseline));
    }
    static Item regPickaxeItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDamageBaseline, float attackSpeedBaseline) {
        return regItem(id, new Item.Properties().pickaxe(toolMaterial, attackDamageBaseline, attackSpeedBaseline));
    }
    static Item regShovelItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDamageBaseline, float attackSpeedBaseline) {
        return regItem(id, new Item.Properties().shovel(toolMaterial, attackDamageBaseline, attackSpeedBaseline));
    }
    static Item regHoeItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDamageBaseline, float attackSpeedBaseline) {
        return regItem(id, new Item.Properties().hoe(toolMaterial, attackDamageBaseline, attackSpeedBaseline));
    }
    static Item regSpearItem(ResourceKey<Item> id, ToolMaterial toolMaterial, float attackDuration, float damageMultiplier, float delay, float dismountTime, float dismountThreshold, float knockbackTime, float knockbackThreshold, float damageTime, float damageThreshold) {
        return regItem(id, new Item.Properties().spear(toolMaterial, attackDuration, damageMultiplier, delay, dismountTime, dismountThreshold, knockbackTime, knockbackThreshold, damageTime, damageThreshold));
    }
    static Item regHumanoidArmorItem(ResourceKey<Item> id, ArmorMaterial armorMaterial, ArmorType armorType) {
        return regItem(id, new Item.Properties().humanoidArmor(armorMaterial, armorType));
    }
    static Item regHelmetItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regHumanoidArmorItem(id, armorMaterial, ArmorType.HELMET);
    }
    static Item regChestplateItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regHumanoidArmorItem(id, armorMaterial, ArmorType.CHESTPLATE);
    }
    static Item regLeggingsItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regHumanoidArmorItem(id, armorMaterial, ArmorType.LEGGINGS);
    }
    static Item regBootsItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regHumanoidArmorItem(id, armorMaterial, ArmorType.BOOTS);
    }
    static Item regHorseArmorItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regItem(id, new Item.Properties().horseArmor(armorMaterial));
    }
    static Item regNautilusArmorItem(ResourceKey<Item> id, ArmorMaterial armorMaterial) {
        return regItem(id, new Item.Properties().nautilusArmor(armorMaterial));
    }

    // Keymapping/Keymapping Category
    static KeyMapping regKeyMapping(String id, InputConstants.Type type, int key, KeyMapping.Category category, KeyMappingContext context) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key."+SilliestLib.CURRENT_MOD_ID+"."+id, type, key, category), context);
    }
    static KeyMapping regKeyMapping(String id, InputConstants.Type type, int key, KeyMapping.Category category) {
        return regKeyMapping(id, type, key, category, null);
    }
    static KeyMapping.Category regKeyMappingCategory(String id) {
        return KeyMapping.Category.register(SilliestLib.cid(id));
    }

    // Mob Effect
    static Holder<MobEffect> regMobEffect(ResourceKey<MobEffect> id, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, id, effect);
    }
    static ResourceKey<MobEffect> createMobEffectKey(String id) {
        return createResourceKey(Registries.MOB_EFFECT, id);
    }
    static Identifier getMobEffectKey(MobEffect mobEffect) {
        return BuiltInRegistries.MOB_EFFECT.getKey(mobEffect);
    }
    static String getMobEffectName(MobEffect mobEffect) {
        return getMobEffectKey(mobEffect).getPath();
    }

    // Model Template
    static ModelTemplate createModelTemplate(final TextureSlot... slots) {
        return new ModelTemplate(Optional.empty(), Optional.empty(), slots);
    }
    static ModelTemplate createBlockModelTemplate(final String id, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(SilliestLib.cid("block/" + id)), Optional.empty(), slots);
    }
    static ModelTemplate createBlockModelTemplate(final String id, final String suffix, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(SilliestLib.cid("block/" + id)), Optional.of(suffix), slots);
    }
    static ModelTemplate createItemModelTemplate(final String id, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(SilliestLib.cid("item/" + id)), Optional.empty(), slots);
    }
    static ModelTemplate createItemModelTemplate(final String id, final String suffix, final TextureSlot... slots) {
        return new ModelTemplate(Optional.of(SilliestLib.cid("item/" + id)), Optional.of(suffix), slots);
    }

    // Painting Variant
    static void regPaintingVariant(final BootstrapContext<PaintingVariant> context, final ResourceKey<PaintingVariant> key, final int width, final int height, final boolean hasAuthor) {
        context.register(key, new PaintingVariant(width, height, key.identifier(), Optional.of(Component.translatable(key.identifier().toLanguageKey("painting", "title")).withStyle(ChatFormatting.YELLOW)), hasAuthor ? Optional.of(Component.translatable(key.identifier().toLanguageKey("painting", "author")).withStyle(ChatFormatting.GRAY)) : Optional.empty()));
    }
    static ResourceKey<PaintingVariant> createPaintingVariantKey(String id) {
        return createResourceKey(Registries.PAINTING_VARIANT, id);
    }

    // Particle
    static SimpleParticleType regParticleType(final String name, final boolean overrideLimiter) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, name, new SimpleParticleType(overrideLimiter));
    }
    static <T extends ParticleOptions> ParticleType<T> regParticleType(final String name, final boolean overrideLimiter, final Function<ParticleType<T>, MapCodec<T>> codec, final Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodec) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, name, new ParticleType<T>(overrideLimiter) {
            @Override
            public @NonNull MapCodec<T> codec() {
                return codec.apply(this);
            }

            @Override
            public @NonNull StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodec.apply(this);
            }
        });
    }
    static ResourceKey<ParticleType<?>> createParticleTypeKey(String id) {
        return createResourceKey(Registries.PARTICLE_TYPE, id);
    }
    static Identifier getParticleTypeKey(ParticleType<?> particleType) {
        return BuiltInRegistries.PARTICLE_TYPE.getKey(particleType);
    }
    static String getParticleTypeName(ParticleType<?> particleType) {
        return getParticleTypeKey(particleType).getPath();
    }

    // Placed Feature
    static void regPlacedFeature(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<Feature> configuration, List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
    static void regPlacedFeature(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<Feature> configuration, PlacementModifier... modifiers) {
        regPlacedFeature(context, key, configuration, List.of(modifiers));
    }
    static ResourceKey<PlacedFeature> createPlacedFeatureKey(String id) {
        return createResourceKey(Registries.PLACED_FEATURE, id);
    }

    // Poi Type
    static Holder<PoiType> regPoiType(final ResourceKey<PoiType> key, final Set<BlockState> matchingStates, final int maxTickets, final int validRange) {
        Holder.Reference<PoiType> value = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE, key, new PoiType(matchingStates, maxTickets, validRange));
        PoiTypes.registerBlockStates(value, matchingStates);
        return value;
    }
    static ResourceKey<PoiType> createPoiTypeKey(String id) {
        return createResourceKey(Registries.POINT_OF_INTEREST_TYPE, id);
    }
    static Identifier getPoiTypeKey(PoiType poiType) {
        return BuiltInRegistries.POINT_OF_INTEREST_TYPE.getKey(poiType);
    }
    static String getPoiTypeName(PoiType poiType) {
        return getPoiTypeKey(poiType).getPath();
    }

    // Potion
    static Holder<Potion> regPotion(final ResourceKey<Potion> key, final Potion potion) {
        return Registry.registerForHolder(BuiltInRegistries.POTION, key, potion);
    }
    static ResourceKey<Potion> createPotionKey(String id) {
        return createResourceKey(Registries.POTION, id);
    }
    static Identifier getPotionKey(Potion potion) {
        return BuiltInRegistries.POTION.getKey(potion);
    }
    static String getPoiTypeName(Potion potion) {
        return getPotionKey(potion).getPath();
    }

    // Recipe Serializer
    static <T extends Recipe<?>> RecipeSerializer<T> regRecipeSerializer(String id, RecipeSerializer<T> recipeSerializer) {
        return Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, SilliestLib.cid(id), recipeSerializer);
    }
    static ResourceKey<RecipeSerializer<?>> createRecipeSerializerKey(String id) {
        return createResourceKey(Registries.RECIPE_SERIALIZER, id);
    }
    static Identifier getRecipeSerializerKey(RecipeSerializer<?> recipeSerializer) {
        return BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipeSerializer);
    }
    static String getRecipeSerializerName(RecipeSerializer<?> recipeSerializer) {
        return getRecipeSerializerKey(recipeSerializer).getPath();
    }

    // Sounds
    static SoundEvent regSoundEvent(String id, String soundId) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, SilliestLib.cid(id), SoundEvent.createVariableRangeEvent(SilliestLib.cid(soundId)));
    }
    static SoundEvent regSoundEvent(String id) {
        return regSoundEvent(id, id);
    }
    static SoundEvent regSoundEvent(String id, String soundId, float range) {
        return Registry.register(BuiltInRegistries.SOUND_EVENT, SilliestLib.cid(id), SoundEvent.createFixedRangeEvent(SilliestLib.cid(soundId), range));
    }
    static SoundEvent regSoundEvent(String id, float range) {
        return regSoundEvent(id, id, range);
    }
    static Holder<SoundEvent> regSoundEventForHolder(String id, String soundId) {
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, SilliestLib.cid(id), SoundEvent.createVariableRangeEvent(SilliestLib.cid(soundId)));
    }
    static Holder<SoundEvent> regSoundEventForHolder(String id) {
        return regSoundEventForHolder(id, id);
    }
    static Holder<SoundEvent> regSoundEventForHolder(String id, String soundId, float range) {
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, SilliestLib.cid(id), SoundEvent.createFixedRangeEvent(SilliestLib.cid(soundId), range));
    }
    static Holder<SoundEvent> regSoundEventForHolder(String id, float range) {
        return regSoundEventForHolder(id, id, range);
    }
    static ResourceKey<SoundEvent> createSoundEventKey(String id) {
        return createResourceKey(Registries.SOUND_EVENT, id);
    }
    static Identifier getSoundEventKey(SoundEvent soundEvent) {
        return BuiltInRegistries.SOUND_EVENT.getKey(soundEvent);
    }
    static String getSoundEventName(SoundEvent soundEvent) {
        return getSoundEventKey(soundEvent).getPath();
    }

    // Stat
    static Identifier regStat(String id, StatFormatter formatter) {
        Identifier location = SilliestLib.cid(id);
        Registry.register(BuiltInRegistries.CUSTOM_STAT, id, location);
        Stats.CUSTOM.get(location, formatter);
        return location;
    }
    static Identifier regStat(String id) {
        return regStat(id, StatFormatter.DEFAULT);
    }
    static ResourceKey<Identifier> createCustomStatKey(String id) {
        return createResourceKey(Registries.CUSTOM_STAT, id);
    }
    static Identifier getCustomStatKey(Identifier customStat) {
        return BuiltInRegistries.CUSTOM_STAT.getKey(customStat);
    }
    static String getCustomStatName(Identifier customStat) {
        return getCustomStatKey(customStat).getPath();
    }
    static <T> StatType<T> regStat(String id, Registry<T> registry) {
        return Registry.register(BuiltInRegistries.STAT_TYPE, id, new StatType<>(registry, Component.translatable("stat_type." + SilliestLib.CURRENT_MOD_ID + "." + id)));
    }
    static ResourceKey<StatType<?>> createStatTypeKey(String id) {
        return createResourceKey(Registries.STAT_TYPE, id);
    }
    static Identifier getStatTypeKey(StatType<?> statType) {
        return BuiltInRegistries.STAT_TYPE.getKey(statType);
    }
    static String getStatTypeName(StatType<?> statType) {
        return getStatTypeKey(statType).getPath();
    }

    // Structure
    static void regStructure(BootstrapContext<Structure> context, ResourceKey<Structure> key, Structure structure) {
        context.register(key, structure);
    }
    static ResourceKey<Structure> createStructureKey(String id) {
        return createResourceKey(Registries.STRUCTURE, id);
    }

    // Trade Set
    static Holder.Reference<TradeSet> regTradeSet(BootstrapContext<TradeSet> context, ResourceKey<TradeSet> resourceKey, TagKey<VillagerTrade> tradeTag, Holder<ContextIntProvider> amount) {
        return context.register(resourceKey, new TradeSet(context.lookup(Registries.VILLAGER_TRADE).getOrThrow(tradeTag), amount, false, Optional.of(resourceKey.identifier().withPrefix("trade_set/"))));
    }
    static Holder.Reference<TradeSet> regTradeSet(BootstrapContext<TradeSet> context, ResourceKey<TradeSet> resourceKey, TagKey<VillagerTrade> tradeTag) {
        return regTradeSet(context, resourceKey, tradeTag, ContextIntProviders.exactly(2));
    }
    static ResourceKey<TradeSet> createTradeSetKey(String id) {
        return createResourceKey(Registries.TRADE_SET, id);
    }

    // Villager Profession
    static void register(WritableRegistry<VillagerProfession> registry, ResourceKey<VillagerProfession> name, Predicate<Holder<PoiType>> heldJobSite, Predicate<Holder<PoiType>> acquirableJobSite, ImmutableSet<Item> requestedItems, ImmutableSet<Block> secondaryPoi, @Nullable SoundEvent workSound, Int2ObjectMap<ResourceKey<TradeSet>> trades) {
        Registry.register(registry, name, new VillagerProfession(Component.translatable("entity." + name.identifier().getNamespace() + ".villager." + name.identifier().getPath()), heldJobSite, acquirableJobSite, requestedItems, secondaryPoi, workSound, trades));
    }
    static void register(WritableRegistry<VillagerProfession> registry, ResourceKey<VillagerProfession> name, Predicate<Holder<PoiType>> heldJobSite, Predicate<Holder<PoiType>> acquirableJobSite, @Nullable SoundEvent workSound, Int2ObjectMap<ResourceKey<TradeSet>> trades) {
        register(registry, name, heldJobSite, acquirableJobSite, ImmutableSet.of(), ImmutableSet.of(), workSound, trades);
    }
    static void register(WritableRegistry<VillagerProfession> registry, ResourceKey<VillagerProfession> name, Predicate<Holder<PoiType>> heldJobSite, Predicate<Holder<PoiType>> acquirableJobSite, @Nullable SoundEvent workSound) {
        register(registry, name, heldJobSite, acquirableJobSite, ImmutableSet.of(), ImmutableSet.of(), workSound, Int2ObjectMap.ofEntries());
    }
    static void register(WritableRegistry<VillagerProfession> registry, ResourceKey<VillagerProfession> name, ResourceKey<PoiType> jobSite, ImmutableSet<Item> requestedItems, ImmutableSet<Block> secondaryPoi, @Nullable SoundEvent workSound, Int2ObjectMap<ResourceKey<TradeSet>> trades) {
        register(registry, name, poiType -> poiType.is(jobSite), poiType -> poiType.is(jobSite), requestedItems, secondaryPoi, workSound, trades);
    }
    static void register(WritableRegistry<VillagerProfession> registry, ResourceKey<VillagerProfession> name, ResourceKey<PoiType> jobSite, @Nullable SoundEvent workSound, Int2ObjectMap<ResourceKey<TradeSet>> trades) {
        register(registry, name, poiType -> poiType.is(jobSite), poiType -> poiType.is(jobSite), workSound, trades);
    }
    static ResourceKey<VillagerProfession> createVillagerProfessionKey(String id) {
        return createResourceKey(Registries.VILLAGER_PROFESSION, id);
    }

    // Villager Trade
    static Holder.Reference<VillagerTrade> regVillagerTrade(BootstrapContext<VillagerTrade> context, ResourceKey<VillagerTrade> resourceKey, VillagerTrade villagerTrade) {
        return context.register(resourceKey, villagerTrade);
    }
    static ResourceKey<VillagerTrade> createVillagerTradeKey(String id) {
        return createResourceKey(Registries.VILLAGER_TRADE, id);
    }
}
