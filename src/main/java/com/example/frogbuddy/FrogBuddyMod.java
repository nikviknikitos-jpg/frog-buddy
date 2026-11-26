package com.example.frogbuddy;

import com.example.frogbuddy.entity.ModEntities;
import com.example.frogbuddy.item.ModItems;
import com.example.frogbuddy.network.FrogSync;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FrogBuddyMod implements ModInitializer {
    public static final String MODID = "frogbuddy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    @Override
    public void onInitialize() {
        ModItems.register();
        ModEntities.register();
        FabricDefaultAttributeRegistry.register(ModEntities.FROG_BUDDY,
                com.example.frogbuddy.entity.FrogBuddyEntity.createAttributes());
        FrogSync.registerCommon();
        CommandRegistrationCallback.EVENT.register((d, ra, e) ->
                d.register(net.minecraft.server.command.CommandManager.literal("frogbuddy").executes(ctx -> {
                    var p = ctx.getSource().getPlayer();
                    if (p != null) {
                        p.getInventory().insertStack(new net.minecraft.item.ItemStack(ModItems.FROG_WHISTLE));
                        ctx.getSource().sendFeedback(() -> net.minecraft.text.Text.literal("Frog whistle given"), false);
                        return 1;
                    }
                    return 0;
                })));
        LOGGER.info("FrogBuddyMod initialized");
    }
}
