package com.example.frogbuddy.item;

import com.example.frogbuddy.entity.FrogBuddyEntity;
import com.example.frogbuddy.entity.ModEntities;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FrogWhistleItem extends Item {
    public FrogWhistleItem(Settings s) { super(s); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if (!world.isClient && user instanceof ServerPlayerEntity sp && world instanceof ServerWorld sw) {
            FrogBuddyEntity existing = null;
            for (var e : sw.getEntitiesByClass(FrogBuddyEntity.class, sp.getBoundingBox().expand(64), e -> true)) {
                if (e.getOwnerUuid() != null && e.getOwnerUuid().equals(sp.getUuid())) {
                    existing = e;
                    break;
                }
            }
            if (existing != null) {
                existing.requestTeleport(sp.getX(), sp.getY(), sp.getZ());
                sp.sendMessage(net.minecraft.text.Text.literal("§aКва! Я тут!"), true);
            } else {
                FrogBuddyEntity frog = ModEntities.FROG_BUDDY.create(sw);
                if (frog != null) {
                    frog.refreshPositionAndAngles(sp.getX(), sp.getY(), sp.getZ(), 0, 0);
                    frog.setOwner(sp);
                    sw.spawnEntity(frog);
                    sp.sendMessage(net.minecraft.text.Text.literal("§aКва! Твой новый друг!"), true);
                }
            }
            sw.playSound(null, sp.getBlockPos(), SoundEvents.ENTITY_FROG_AMBIENT, SoundCategory.NEUTRAL, 1.0f, 1.2f);
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
