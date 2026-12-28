package it.piccone;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class PicconeMod implements ModInitializer {
	private static final TagKey<Item> RIPARA = TagKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath("piccone", "ripara"));

	// Livello netherite, 5000 utilizzi, velocità 9
	private static final ToolMaterial MATERIALE = new ToolMaterial(
			ToolMaterial.NETHERITE.incorrectBlocksForDrops(), 5000, 9.0F, 3.0F, 15, RIPARA);

	private static final ResourceKey<Item> CHIAVE = ResourceKey.create(Registries.ITEM,
			Identifier.fromNamespaceAndPath("piccone", "piccone_vena"));

	public static final Item PICCONE = new PicconeItem(new Item.Properties()
			.pickaxe(MATERIALE, 1.0F, -2.8F)
			.setId(CHIAVE));

	@Override
	public void onInitialize() {
		Registry.register(BuiltInRegistries.ITEM, CHIAVE, PICCONE);
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
				.register(tab -> tab.accept(PICCONE));
		PlayerBlockBreakEvents.AFTER.register(Scavo::cubo);
	}
}
