package com.voltaje.robot;

import java.util.EnumSet;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.VoltajeItems;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Robot ayudante: te sigue, recoge los objetos del suelo y pelea con los monstruos (menos los creepers).
 * Funciona con energía: se carga solo encima o al lado de algo con FE (una batería, un cargador...) o
 * haciéndole clic derecho con algo cargado en la mano (batería portátil...).
 * Clic derecho: seguir / quedarse quieto. Agachado + clic derecho: te da lo que ha recogido.
 * Agachado + golpe (su dueño): lo recoges como objeto.
 */
public class RobotEntity extends PathfinderMob {

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> QUIETO = SynchedEntityData.defineId(RobotEntity.class, EntityDataSerializers.BOOLEAN);

    private final SimpleContainer inventario = new SimpleContainer(18);
    @Nullable
    private UUID dueno;

    public RobotEntity(EntityType<? extends RobotEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6)
                .add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.ARMOR, 6)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
                .add(Attributes.STEP_HEIGHT, 1.0);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(ENERGIA, 0);
        builder.define(QUIETO, false);
    }

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Math.max(0, Math.min(VoltajeConfig.get(VoltajeConfig.ROBOT_CAPACIDAD), fe)));
    }

    public boolean encendido() {
        return getEnergia() > 0;
    }

    public boolean quieto() {
        return entityData.get(QUIETO);
    }

    public void setDueno(@Nullable UUID d) {
        dueno = d;
    }

    @Nullable
    public Player getDueno() {
        return dueno == null ? null : level().getPlayerByUUID(dueno);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new SinEnergiaGoal());
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(3, new RecogerGoal());
        goalSelector.addGoal(4, new SeguirGoal());
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8f));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Player.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 5, true, false,
                e -> !(e instanceof Creeper) && encendido()));
    }

    // ------------------------------------------------------------------ comportamiento

    /** Sin energía se queda parado (bloquea el resto de cosas que hace). */
    class SinEnergiaGoal extends Goal {
        SinEnergiaGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
        }

        @Override
        public boolean canUse() {
            return !encendido();
        }

        @Override
        public void start() {
            getNavigation().stop();
            setTarget(null);
        }
    }

    /** Va a por los objetos que hay en el suelo cerca. */
    class RecogerGoal extends Goal {
        private ItemEntity objetivo;

        RecogerGoal() {
            setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            if (!encendido() || getTarget() != null || tickCount % 10 != 0)
                return false;
            List<ItemEntity> l = level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(8, 3, 8),
                    i -> i.isAlive() && !i.hasPickUpDelay() && inventario.canAddItem(i.getItem()));
            objetivo = l.isEmpty() ? null : l.get(0);
            return objetivo != null;
        }

        @Override
        public boolean canContinueToUse() {
            return objetivo != null && objetivo.isAlive() && encendido() && getTarget() == null && distanceToSqr(objetivo) < 144;
        }

        @Override
        public void tick() {
            getNavigation().moveTo(objetivo, 1.1);
        }

        @Override
        public void stop() {
            objetivo = null;
        }
    }

    /** Sigue a su dueño (si no está en modo quieto). Si se queda muy lejos, se teletransporta a su lado. */
    class SeguirGoal extends Goal {
        SeguirGoal() {
            setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            Player d = getDueno();
            return encendido() && !quieto() && d != null && !d.isSpectator() && distanceToSqr(d) > 25;
        }

        @Override
        public boolean canContinueToUse() {
            Player d = getDueno();
            return encendido() && !quieto() && d != null && distanceToSqr(d) > 6;
        }

        @Override
        public void tick() {
            Player d = getDueno();
            if (d == null)
                return;
            getLookControl().setLookAt(d, 10f, getMaxHeadXRot());
            if (distanceToSqr(d) > 400 && d.onGround())
                teleportTo(d.getX(), d.getY(), d.getZ());
            else
                getNavigation().moveTo(d, 1.2);
        }

        @Override
        public void stop() {
            getNavigation().stop();
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (!encendido() && tickCount % 20 == 0)
                level().addParticle(ParticleTypes.SMOKE, getX(), getY() + 1.9, getZ(), 0, 0.03, 0);
            return;
        }
        if (encendido() && !quieto())
            setEnergia(getEnergia() - VoltajeConfig.get(VoltajeConfig.ROBOT_FE_POR_TICK));
        // Recoge lo que tenga al lado
        if (encendido() && tickCount % 5 == 0)
            for (ItemEntity i : level().getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(1.2, 0.5, 1.2))) {
                if (!i.isAlive() || i.hasPickUpDelay())
                    continue;
                ItemStack resto = inventario.addItem(i.getItem().copy());
                if (resto.getCount() != i.getItem().getCount()) {
                    take(i, i.getItem().getCount() - resto.getCount());
                    if (resto.isEmpty())
                        i.discard();
                    else
                        i.setItem(resto);
                }
            }
        // Se carga solo con lo que tenga debajo o al lado
        if (tickCount % 20 == 0 && getEnergia() < VoltajeConfig.get(VoltajeConfig.ROBOT_CAPACIDAD))
            cargarDeBloques();
    }

    private void cargarDeBloques() {
        BlockPos base = blockPosition();
        for (BlockPos p : new BlockPos[] { base.below(), base.north(), base.south(), base.east(), base.west() }) {
            IEnergyStorage e = level().getCapability(Capabilities.EnergyStorage.BLOCK, p, null);
            if (e == null || !e.canExtract())
                continue;
            int falta = VoltajeConfig.get(VoltajeConfig.ROBOT_CAPACIDAD) - getEnergia();
            int saca = e.extractEnergy(Math.min(falta, 20_000), false);
            if (saca > 0) {
                setEnergia(getEnergia() + saca);
                if (level() instanceof ServerLevel sl && tickCount % 60 == 0)
                    sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 1, getZ(), 6, 0.3, 0.5, 0.3, 0.05);
            }
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        if (!encendido())
            return false;
        setEnergia(getEnergia() - VoltajeConfig.get(VoltajeConfig.ROBOT_FE_POR_GOLPE));
        boolean ok = target.hurt(damageSources().mobAttack(this), (float) VoltajeConfig.get(VoltajeConfig.ROBOT_DANO));
        if (ok && level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() / 2, target.getZ(),
                    8, 0.2, 0.2, 0.2, 0.1);
        return ok;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        // Nunca ataca a su dueño
        if (target instanceof Player p && p.getUUID().equals(dueno))
            return;
        super.setTarget(target);
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (level().isClientSide)
            return InteractionResult.SUCCESS;
        ItemStack mano = player.getItemInHand(hand);
        IEnergyStorage pila = mano.getCapability(Capabilities.EnergyStorage.ITEM);
        if (pila != null && pila.canExtract() && pila.getEnergyStored() > 0) {
            int falta = VoltajeConfig.get(VoltajeConfig.ROBOT_CAPACIDAD) - getEnergia();
            int saca = pila.extractEnergy(falta, false);
            setEnergia(getEnergia() + saca);
            player.displayClientMessage(Component.literal("Robot cargado: " + getEnergia() + " FE").withStyle(ChatFormatting.GREEN), true);
            return InteractionResult.CONSUME;
        }
        if (dueno == null)
            dueno = player.getUUID();
        if (player.isSecondaryUseActive()) {
            int n = 0;
            for (int i = 0; i < inventario.getContainerSize(); i++) {
                ItemStack s = inventario.removeItemNoUpdate(i);
                if (!s.isEmpty()) {
                    n += s.getCount();
                    if (!player.getInventory().add(s))
                        player.drop(s, false);
                }
            }
            player.displayClientMessage(Component.literal(n > 0 ? "El robot te da " + n + " objetos" : "El robot no lleva nada")
                    .withStyle(ChatFormatting.YELLOW), true);
            return InteractionResult.CONSUME;
        }
        entityData.set(QUIETO, !quieto());
        getNavigation().stop();
        player.displayClientMessage(Component.literal(quieto() ? "El robot se queda aquí" : "El robot te sigue")
                .withStyle(ChatFormatting.AQUA), true);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.getEntity() instanceof Player p && p.getUUID().equals(dueno)) {
            if (p.isShiftKeyDown() && !level().isClientSide)
                recoger(p);
            return false;
        }
        return super.hurt(source, amount);
    }

    /** Lo convierte otra vez en objeto (con su energía) y suelta lo que lleve. */
    private void recoger(Player player) {
        soltarInventario();
        ItemStack s = new ItemStack(VoltajeItems.ROBOT.get());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        if (!player.getInventory().add(s))
            spawnAtLocation(s);
        discard();
    }

    private void soltarInventario() {
        for (int i = 0; i < inventario.getContainerSize(); i++) {
            ItemStack s = inventario.removeItemNoUpdate(i);
            if (!s.isEmpty())
                spawnAtLocation(s);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
        super.dropCustomDeathLoot(level, source, recentlyHit);
        soltarInventario();
        spawnAtLocation(new ItemStack(VoltajeItems.ROBOT.get()));
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.IRON_GOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.IRON_GOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        playSound(SoundEvents.IRON_GOLEM_STEP, 0.3f, 1.6f);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Energia", getEnergia());
        tag.putBoolean("Quieto", quieto());
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        tag.put("Inventario", inventario.createTag(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setEnergia(tag.getInt("Energia"));
        entityData.set(QUIETO, tag.getBoolean("Quieto"));
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        inventario.fromTag(tag.getList("Inventario", 10), registryAccess());
    }
}
