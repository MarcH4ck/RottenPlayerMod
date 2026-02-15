package marchack.rottenplayer;

import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.component.type.FoodComponents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {

    public static final Item REBOUND_STEW = Registry.register(Registries.ITEM, Identifier.of(Rottenplayer.MOD_ID,"rebound_stew"),
            new Item(new Item.Settings().food(FoodComponents.SUSPICIOUS_STEW)));

    public static void registerItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(REBOUND_STEW);
        });
    }
}
