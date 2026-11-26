package com.example.frogbuddy.client;

import com.example.frogbuddy.entity.ModEntities;
import com.example.frogbuddy.network.FrogSync;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class FrogBuddyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.FROG_BUDDY, FrogBuddyRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(FrogSync.OPEN_SCREEN, (client, handler, buf, sender) -> {
            int id = buf.readInt();
            int mode = buf.readInt();
            int hat = buf.readInt();
            int color = buf.readInt();
            String pattern = buf.readString();
            int combat = buf.readInt();
            int miner = buf.readInt();
            int agility = buf.readInt();
            client.execute(() -> client.setScreen(new FrogCompanionScreen(id, mode, hat, color, pattern, combat, miner, agility)));
        });
    }
}
