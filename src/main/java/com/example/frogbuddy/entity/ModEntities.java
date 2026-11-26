package com.example.frogbuddy.entity;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModEntities {
    public static EntityType<FrogBuddyEntity> FROG_BUDDY;

    public static void register() {
        FROG_BUDDY = Registry.register(Registries.ENTITY_TYPE,
                new Identifier("frogbuddy", "frog_buddy"),
                FabricEntityTypeBuilder.<FrogBuddyEntity>createMob()
                        .spawnGroup(SpawnGroup.CREATURE)
                        .entityFactory(FrogBuddyEntity::new)
                        .dimensions(EntityDimensions.fixed(0.5f, 0.5f))
                        .build());
    }
}
