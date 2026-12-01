package enigma.swordworks;

import enigma.swordworks.material.AlloyBillet;
import enigma.swordworks.material.AlloyRegistry;
import enigma.swordworks.material.Material;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.GenerationStep;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.core.Registry;

public class SwordWorks implements ModInitializer {
	public static final String MOD_ID = "swordworks";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		Item carbon = item("carbon");
		Item rawTin = item("raw_tin");
		Item rawZinc = item("raw_zinc");
		Item tinIngot = item("tin_ingot");
		Item zincIngot = item("zinc_ingot");

		Block tinOre = ore("tin_ore");
		Block zincOre = ore("zinc_ore");

		AlloyBillet billet = AlloyBillet.ITEM;

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register(tab -> {
			tab.accept(carbon);
			tab.accept(rawTin);
			tab.accept(rawZinc);
			tab.accept(tinIngot);
			tab.accept(zincIngot);
			tab.accept(billet.cast(new Material(AlloyRegistry.BRONZE.composition(), 0.80, 10.0, "Bronze")));
		});

		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.NATURAL_BLOCKS).register(tab -> {
			tab.accept(tinOre);
			tab.accept(zincOre);
		});

		addOreGeneration("tin_ore");
		addOreGeneration("zinc_ore");
		LOGGER.info("SwordWorks has been Successfully initialized");
	}

	private static Item item(String name){
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(new Item.Properties().setId(key)));
	}

	private static Block ore(String name){
		ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, blockKey, new Block(BlockBehaviour.Properties.of().strength(3.0F, 3.0F).requiresCorrectToolForDrops().setId(blockKey)));

		ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(name));
		Registry.register(BuiltInRegistries.ITEM, itemKey, new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey)));

		return block;
	}

	private static void addOreGeneration(String name){
		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_ORES,
				ResourceKey.create(Registries.PLACED_FEATURE, id(name))
		);
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
