package brineflare;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.loot.v2.LootTableEvents;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.loot.LootPool;
import net.minecraft.loot.LootTables;
import net.minecraft.loot.condition.RandomChanceLootCondition;
import net.minecraft.loot.entry.ItemEntry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.Map;

public final class Brineflare implements ModInitializer {
    private final Map<Power, Item> fruits = new EnumMap<>(Power.class);

    @Override
    public void onInitialize() {
        Item seal = register("flare_seal", new FlareSeal());
        for (Power power : Power.values()) {
            fruits.put(power, register(power.id + "_fruit", new PowerFruit(power)));
        }

        ItemGroup group = FabricItemGroup.builder()
                .displayName(Text.translatable("itemGroup.brineflare"))
                .icon(() -> new ItemStack(fruits.get(Power.STORM)))
                .entries((context, entries) -> {
                    fruits.values().forEach(entries::add);
                    entries.add(seal);
                })
                .build();
        Registry.register(Registries.ITEM_GROUP, new Identifier("brineflare", "brineflare"), group);
        AbilityControls.register(seal);
        Logia.register();

        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK)
                .register(entries -> fruits.values().forEach(entries::add));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> entries.add(seal));

        LootTableEvents.MODIFY.register((resources, manager, id, table, source) -> {
            if (!source.isBuiltin()) {
                return;
            }
            LootPool.Builder fruitPool = LootPool.builder();
            if (LootTables.SHIPWRECK_TREASURE_CHEST.equals(id)) {
                fruitPool.conditionally(RandomChanceLootCondition.builder(0.35f));
            } else if (!LootTables.BURIED_TREASURE_CHEST.equals(id)) {
                return;
            }
            fruits.values().forEach(fruit -> fruitPool.with(ItemEntry.builder(fruit)));
            table.pool(fruitPool);
        });
    }

    private static Item register(String path, Item item) {
        return Registry.register(Registries.ITEM, new Identifier("brineflare", path), item);
    }
}
