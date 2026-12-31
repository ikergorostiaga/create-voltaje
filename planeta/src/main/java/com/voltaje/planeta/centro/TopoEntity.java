package com.voltaje.planeta.centro;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * El topo minero: vive en el bosque luminoso, no se mete con nadie y le gustan las flores farol. Domesticado se pone un casco con su
 * linterna, sigue a su dueño y de vez en cuando se mete en el suelo y vuelve con algo.
 */
public class TopoEntity extends TamableAnimal {

    public static final TagKey<Item> COMIDA = TagKey.create(Registries.ITEM, VoltajePlaneta.rl("comida_topo"));
    private static final ResourceKey<LootTable> TESORO = ResourceKey.create(Registries.LOOT_TABLE, VoltajePlaneta.rl("gameplay/topo"));
    /** Lo que tarda en bajar, lo que está abajo y lo que tarda en salir. */
    public static final int CAVA = 30, ABAJO = 70, SUBE = 100;
    private static final EntityDataAccessor<Boolean> CAVANDO = SynchedEntityData.defineId(TopoEntity.class, EntityDataSerializers.BOOLEAN);

    private int cavando = 0, espera = 400;

    public TopoEntity(EntityType<? extends TopoEntity> type, Level level) {
        super(type, level);
        setTame(false, false);
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 16).add(Attributes.MOVEMENT_SPEED, 0.26).add(Attributes.ARMOR, 2);
    }

    public static boolean puedeSalir(EntityType<? extends Mob> tipo, ServerLevelAccessor l, MobSpawnType por, BlockPos pos, RandomSource r) {
        return l.getBlockState(pos).getCollisionShape(l, pos).isEmpty() && l.getFluidState(pos.below()).isEmpty();
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TamableAnimalPanicGoal(1.5));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new BreedGoal(this, 1));
        goalSelector.addGoal(4, new TemptGoal(this, 1.15, s -> s.is(COMIDA), false));
        goalSelector.addGoal(5, new FollowOwnerGoal(this, 1.2, 8, 3));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.9));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CAVANDO, false);
    }

    /** Lo hundido que está: 0 fuera, 1 debajo del suelo. */
    public float hundido(float pt) {
        if (!entityData.get(CAVANDO))
            return 0;
        float t = cavando + pt;
        return t < ABAJO ? Mth.clamp(t / CAVA, 0, 1) : 1 - Mth.clamp((t - ABAJO) / 14, 0, 1);
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 v) {
        super.travel(entityData.get(CAVANDO) ? net.minecraft.world.phys.Vec3.ZERO : v);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean c = entityData.get(CAVANDO);
        cavando = c ? cavando + 1 : 0;
        BlockState st = getBlockStateOn();
        if (c && level().isClientSide && (cavando < CAVA || cavando > ABAJO - 6 && cavando < ABAJO + 10) && !st.isAir())
            for (int i = 0; i < 4; i++)
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), getX() + random.nextGaussian() * 0.35, getY() + 0.1, getZ() + random.nextGaussian() * 0.35, random.nextGaussian() * 0.08, 0.25, random.nextGaussian() * 0.08);
        if (!(level() instanceof ServerLevel l) || isNoAi())
            return;
        if (!c) {
            if (isTame() && !isInSittingPose() && !isBaby() && onGround() && --espera <= 0) {
                espera = 100;
                if (sePuedeCavar(st))
                    cavar();
            }
            return;
        }
        getNavigation().stop();
        if (cavando < CAVA && cavando % 5 == 0)
            playSound(st.getSoundType().getHitSound(), 0.8f, 0.7f);
        if (cavando == ABAJO + 6)
            traer(l);
        if (cavando >= SUBE) {
            entityData.set(CAVANDO, false);
            espera = 1200 + random.nextInt(1600);
        }
    }

    public void cavar() {
        entityData.set(CAVANDO, true);
        cavando = 0;
        getNavigation().stop();
    }

    private static boolean sePuedeCavar(BlockState st) {
        return st.is(BlockTags.DIRT) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.SAND) || st.is(net.neoforged.neoforge.common.Tags.Blocks.GRAVELS) || st.is(SUELO);
    }

    public static final TagKey<net.minecraft.world.level.block.Block> SUELO = TagKey.create(Registries.BLOCK, VoltajePlaneta.rl("suelo_centro"));

    private void traer(ServerLevel l) {
        List<ItemStack> hay = l.getServer().reloadableRegistries().getLootTable(TESORO)
                .getRandomItems(new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN, position()).withParameter(LootContextParams.THIS_ENTITY, this).create(LootContextParamSets.GIFT));
        for (ItemStack s : hay)
            spawnAtLocation(s, 0.4f);
        playSound(SoundEvents.CHICKEN_EGG, 0.8f, 0.8f);
        if (getOwner() instanceof ServerPlayer p)
            LogrosPlaneta.dar(p, "topo");
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean come = isFood(s);
        if (isTame()) {
            if (come && getHealth() < getMaxHealth()) {
                if (!level().isClientSide) {
                    heal(6);
                    s.consume(1, p);
                    playSound(SoundEvents.FOX_EAT, 1, 1.2f);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            InteractionResult r = super.mobInteract(p, mano);
            if (!r.consumesAction() && isOwnedBy(p) && mano == InteractionHand.MAIN_HAND) {
                if (!level().isClientSide) {
                    setOrderedToSit(!isOrderedToSit());
                    getNavigation().stop();
                    p.displayClientMessage(Component.literal(isOrderedToSit() ? "El topo espera aquí" : "El topo te sigue").withStyle(ChatFormatting.YELLOW), true);
                }
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            return r;
        }
        if (come) {
            if (!level().isClientSide) {
                s.consume(1, p);
                playSound(SoundEvents.FOX_EAT, 1, 1.2f);
                if (random.nextInt(3) == 0 && !net.neoforged.neoforge.event.EventHooks.onAnimalTame(this, p)) {
                    tame(p);
                    espera = 200;
                    level().broadcastEntityEvent(this, (byte) 7);
                } else
                    level().broadcastEntityEvent(this, (byte) 6);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        return super.mobInteract(p, mano);
    }

    @Override
    public boolean isFood(ItemStack s) {
        return s.is(COMIDA);
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob otro) {
        TopoEntity t = PlanetaRegistro.TOPO.get().create(l);
        if (t != null && isTame()) {
            t.setOwnerUUID(getOwnerUUID());
            t.setTame(true, true);
        }
        return t;
    }

    @Override
    public boolean hurt(DamageSource s, float n) {
        // bajo tierra no le llega nada
        return !(entityData.get(CAVANDO) && hundido(0) > 0.8f && s.getEntity() != null) && super.hurt(s, n);
    }

    @Override
    public boolean checkSpawnRules(net.minecraft.world.level.LevelAccessor l, MobSpawnType por) {
        return true;
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) {
        return 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.RABBIT_AMBIENT;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * 0.6f;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource s) {
        return SoundEvents.RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.RABBIT_DEATH;
    }
}
