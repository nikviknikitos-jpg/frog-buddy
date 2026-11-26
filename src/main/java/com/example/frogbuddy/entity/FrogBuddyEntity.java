package com.example.frogbuddy.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

public class FrogBuddyEntity extends net.minecraft.entity.passive.FrogEntity {
    private static final TrackedData<Integer> BODY_COLOR = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> HEAD_HAT = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<String> CUSTOM_PATTERN = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Integer> LEVEL = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> XP = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> SKILL_COMBAT = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> SKILL_MINER = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> SKILL_AGILITY = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> MODE = DataTracker.registerData(FrogBuddyEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private UUID ownerUuid;
    private int talkCooldown = 100;
    private int mineCooldown = 240;

    public FrogBuddyEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
        this.setPersistent();
    }

    public static DefaultAttributeContainer.Builder createAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.35)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(BODY_COLOR, 0xFFFFFF);
        this.dataTracker.startTracking(HEAD_HAT, 0);
        this.dataTracker.startTracking(CUSTOM_PATTERN, "00000000".repeat(8));
        this.dataTracker.startTracking(LEVEL, 1);
        this.dataTracker.startTracking(XP, 0);
        this.dataTracker.startTracking(SKILL_COMBAT, 0);
        this.dataTracker.startTracking(SKILL_MINER, 0);
        this.dataTracker.startTracking(SKILL_AGILITY, 0);
        this.dataTracker.startTracking(MODE, 0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.add(1, new SwimGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.add(3, new FollowOwnerFrogGoal(this));
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 8));
        this.goalSelector.add(8, new LookAroundGoal(this));
        this.targetSelector.add(1, new ActiveTargetGoal<>(this, MobEntity.class, true,
                e -> getSkillCombat() > 0 && !((Object) e instanceof FrogBuddyEntity)));
    }

    public void setOwner(PlayerEntity p) {
        this.ownerUuid = p.getUuid();
    }
    public UUID getOwnerUuid() { return ownerUuid; }

    public int getBodyColor() { return dataTracker.get(BODY_COLOR); }
    public void setBodyColor(int c) { dataTracker.set(BODY_COLOR, c); }
    public int getHeadHat() { return dataTracker.get(HEAD_HAT); }
    public void setHeadHat(int h) { dataTracker.set(HEAD_HAT, h); }
    public String getCustomPattern() { return dataTracker.get(CUSTOM_PATTERN); }
    public void setCustomPattern(String p) { dataTracker.set(CUSTOM_PATTERN, p); }
    public int getLevel() { return dataTracker.get(LEVEL); }
    public int getXp() { return dataTracker.get(XP); }
    public void setXp(int v) { dataTracker.set(XP, v); }
    public int getSkillCombat() { return dataTracker.get(SKILL_COMBAT); }
    public int getSkillMiner() { return dataTracker.get(SKILL_MINER); }
    public int getSkillAgility() { return dataTracker.get(SKILL_AGILITY); }
    public void setSkillCombat(int v) { dataTracker.set(SKILL_COMBAT, v); }
    public void setSkillMiner(int v) { dataTracker.set(SKILL_MINER, v); }
    public void setSkillAgility(int v) { dataTracker.set(SKILL_AGILITY, v); }
    public int getMode() { return dataTracker.get(MODE); }
    public void setMode(int m) { dataTracker.set(MODE, m); }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient) {
            if (age % 20 == 0) {
                getWorld().addParticle(ParticleTypes.NOTE,
                        getX() + (random.nextDouble() - 0.5), getY() + 1, getZ() + (random.nextDouble() - 0.5), 0, 0, 0);
            }
            return;
        }
        talkCooldown--;
        if (talkCooldown <= 0 && ownerUuid != null) {
            PlayerEntity owner = getWorld().getPlayerByUuid(ownerUuid);
            if (owner instanceof ServerPlayerEntity sp) {
                String line = pickLine(sp);
                if (line != null) sp.sendMessage(net.minecraft.text.Text.literal("§a🐸 " + line), true);
                getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_FROG_AMBIENT, SoundCategory.NEUTRAL, 1.0f, 1.2f);
            }
            talkCooldown = 200 + random.nextInt(100);
        }
        if (getMode() == 2) {
            mineCooldown--;
            if (mineCooldown <= 0) {
                mineCooldown = 240;
                if (ownerUuid != null && getWorld() instanceof ServerWorld sw) {
                    PlayerEntity owner = sw.getPlayerByUuid(ownerUuid);
                    if (owner != null) {
                        int roll = random.nextInt(10);
                        ItemStack reward;
                        if (getSkillMiner() >= 2 && roll < 3) reward = new ItemStack(Items.DIAMOND);
                        else if (roll < 5) reward = new ItemStack(Items.GOLD_INGOT);
                        else if (roll < 8) reward = new ItemStack(Items.IRON_INGOT);
                        else reward = new ItemStack(Items.COAL);
                        owner.getInventory().insertStack(reward);
                        owner.sendMessage(net.minecraft.text.Text.literal("§a🐸 Ква! Смотри, что выкопал: " + reward.getName().getString()), true);
                    }
                }
            }
        }
    }

    private String pickLine(ServerPlayerEntity owner) {
        if (getWorld().isRaining()) return "Ква! Обожаю такую сырость, кожа блестит!";
        if (!getWorld().isDay()) return "Ква-а... Темнота, монстры лезут, держись рядом!";
        Box box = getBoundingBox().expand(8);
        if (!getWorld().getEntitiesByClass(net.minecraft.entity.mob.CreeperEntity.class, box, e -> true).isEmpty()) {
            return "КВААА! Сейчас рванёт, бежим!";
        }
        if (owner.getHealth() < owner.getMaxHealth() / 2) return "Ква... Дай сгусток слизи, животик урчит!";
        return null;
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (!getWorld().isClient && player instanceof ServerPlayerEntity sp) {
            ItemStack held = sp.getStackInHand(hand);
            if (held.isOf(Items.SLIME_BALL) || held.isOf(Items.COD) || held.isOf(Items.SALMON)) {
                held.decrement(1);
                this.heal(4.0f);
                getWorld().playSound(null, getBlockPos(), SoundEvents.ENTITY_FROG_EAT, SoundCategory.NEUTRAL, 1f, 1f);
                sp.sendMessage(net.minecraft.text.Text.literal("§a🐸 Ква! Спасибо!"), true);
                return ActionResult.SUCCESS;
            }
            if (ownerUuid != null && ownerUuid.equals(sp.getUuid())) {
                com.example.frogbuddy.network.FrogSync.openScreen(sp, this);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("BodyColor", getBodyColor());
        nbt.putInt("HeadHat", getHeadHat());
        nbt.putString("Pattern", getCustomPattern());
        nbt.putInt("Level", getLevel());
        nbt.putInt("Xp", getXp());
        nbt.putInt("SkillCombat", getSkillCombat());
        nbt.putInt("SkillMiner", getSkillMiner());
        nbt.putInt("SkillAgility", getSkillAgility());
        nbt.putInt("Mode", getMode());
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        setBodyColor(nbt.getInt("BodyColor"));
        setHeadHat(nbt.getInt("HeadHat"));
        setCustomPattern(nbt.getString("Pattern"));
        setXp(nbt.getInt("Xp"));
        setSkillCombat(nbt.getInt("SkillCombat"));
        setSkillMiner(nbt.getInt("SkillMiner"));
        setSkillAgility(nbt.getInt("SkillAgility"));
        setMode(nbt.getInt("Mode"));
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
    }

    public static class FollowOwnerFrogGoal extends Goal {
        private final FrogBuddyEntity frog;
        public FollowOwnerFrogGoal(FrogBuddyEntity f) { this.frog = f; this.setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK)); }
        @Override public boolean canStart() {
            if (frog.getMode() != 0) return false;
            return frog.distanceTo(frog.getWorld().getClosestPlayer(frog, 16.0)) > 3;
        }
        @Override public void tick() {
            var target = frog.getWorld().getClosestPlayer(frog, 16.0);
            if (target != null) frog.getNavigation().startMovingTo(target, 1.0);
        }
    }
}
