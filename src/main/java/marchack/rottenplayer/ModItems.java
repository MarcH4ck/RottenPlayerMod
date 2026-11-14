package marchack.rottenplayer;

import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModItems {

    public static final Item REBOUND_STEW = Registry.register(Registries.ITEM, new Identifier(Rottenplayer.MOD_ID,"rebound_stew"),
            new StewItem(new FabricItemSettings().food(FoodComponents.SUSPICIOUS_STEW).maxCount(1)));
    public static final Item ROTTEN_STEW = Registry.register(Registries.ITEM, new Identifier(Rottenplayer.MOD_ID,"rotten_stew"),
            new StewItem(new FabricItemSettings().food(FoodComponents.SUSPICIOUS_STEW).maxCount(1)));

    public static void registerItems() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(fabricItemGroupEntries -> {
            fabricItemGroupEntries.add(REBOUND_STEW);
            fabricItemGroupEntries.add(ROTTEN_STEW);
        });
    }
}
