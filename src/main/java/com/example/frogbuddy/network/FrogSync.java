package com.example.frogbuddy.network;

import com.example.frogbuddy.entity.FrogBuddyEntity;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

public class FrogSync {
    public static final Identifier OPEN_SCREEN = new Identifier("frogbuddy", "open_screen");
    public static final Identifier UPDATE = new Identifier("frogbuddy", "update");

    public static void registerCommon() {
        ServerPlayNetworking.registerGlobalReceiver(UPDATE, (server, player, handler, buf, sender) -> {
            int entityId = buf.readInt();
            int mode = buf.readInt();
            int hat = buf.readInt();
            int color = buf.readInt();
            String pattern = buf.readString();
            int skillCombat = buf.readInt();
            int skillMiner = buf.readInt();
            int skillAgility = buf.readInt();
            server.execute(() -> {
                var e = player.getWorld().getEntityById(entityId);
                if (e instanceof FrogBuddyEntity frog && player.getUuid().equals(frog.getOwnerUuid())) {
                    frog.setMode(mode);
                    frog.setHeadHat(hat);
                    frog.setBodyColor(color);
                    frog.setCustomPattern(pattern);
                    frog.setSkillCombat(skillCombat);
                    frog.setSkillMiner(skillMiner);
                    frog.setSkillAgility(skillAgility);
                }
            });
        });
    }

    public static void openScreen(ServerPlayerEntity p, FrogBuddyEntity frog) {
        if (!ServerPlayNetworking.canSend(p, OPEN_SCREEN)) return;
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeInt(frog.getId());
        buf.writeInt(frog.getMode());
        buf.writeInt(frog.getHeadHat());
        buf.writeInt(frog.getBodyColor());
        buf.writeString(frog.getCustomPattern());
        buf.writeInt(frog.getSkillCombat());
        buf.writeInt(frog.getSkillMiner());
        buf.writeInt(frog.getSkillAgility());
        ServerPlayNetworking.send(p, OPEN_SCREEN, buf);
    }
}
