package com.example.frogbuddy.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ModItems {
    public static Item FROG_WHISTLE;
    public static ItemGroup TAB;

    public static void register() {
        FROG_WHISTLE = Registry.register(Registries.ITEM,
                new Identifier("frogbuddy", "frog_whistle"),
                new FrogWhistleItem(new Item.Settings().maxCount(1)));
        TAB = Registry.register(Registries.ITEM_GROUP,
                new Identifier("frogbuddy", "frogbuddy_tab"),
                FabricItemGroup.builder()
                        .displayName(Text.translatable("itemGroup.frogbuddy.frogbuddy_tab"))
                        .icon(() -> new ItemStack(FROG_WHISTLE))
                        .entries((ctx, entries) -> entries.add(FROG_WHISTLE))
                        .build());
    }
}
