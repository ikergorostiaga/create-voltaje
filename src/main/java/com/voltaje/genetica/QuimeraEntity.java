package com.voltaje.genetica;

import java.util.List;
import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundMoveVehiclePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * El resultado de mezclar dos bichos en el laboratorio: tiene el cuerpo del primero, y del segundo los colores y el gen con su
 * poder. Es de quien la hizo: le sigue, pelea por él y, si es grande, lo lleva encima.
 */
public class QuimeraEntity extends TamableAnimal implements PlayerRideableJumping, AtiendeSilbato {

    private static final EntityDataAccessor<String> CUERPO = SynchedEntityData.defineId(QuimeraEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<String> GEN = SynchedEntityData.defineId(QuimeraEntity.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Boolean> MONTURA = SynchedEntityData.defineId(QuimeraEntity.class, EntityDataSerializers.BOOLEAN);
    /** A qué hora del mundo vuelve a tener listo el poder. */
    private static final EntityDataAccessor<Long> LISTO = SynchedEntityData.defineId(QuimeraEntity.class, EntityDataSerializers.LONG);
    /** Cada cuánto deja algo la que lleva el gen de granja. */
    private static final int COSECHA = 3600;

    private final SimpleContainer bodega = new SimpleContainer(27);
    /** Los genes de cada mitad, para no buscarlos a cada momento. */
    @Nullable
    private Gen genA, genB;
    private float salto = 0;
    private int cosecha = COSECHA, embiste = 0;
    /** En el juego de quien la monta: si tiene pulsada la tecla de saltar. */
    public boolean subir = false;
    /** Lo abiertas que lleva las alas, para dibujarlas. */
    public float alas = 0, alasAntes = 0;
    /** Lo que guarda quien la dibuja (el bicho de mentira que le presta el cuerpo). */
    @Nullable
    public Object dibujo;

    public QuimeraEntity(EntityType<? extends QuimeraEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 4).add(Attributes.FOLLOW_RANGE, 24)
                .add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).add(Attributes.ARMOR, 2);
    }

    // ------------------------------------------------------------------ de qué está hecha

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CUERPO, "minecraft:pig");
        b.define(GEN, "minecraft:pig");
        b.define(MONTURA, false);
        b.define(LISTO, 0L);
    }

    public void mezclar(EntityType<?> cuerpo, EntityType<?> gen, boolean montura) {
        entityData.set(CUERPO, Adn.id(cuerpo));
        entityData.set(GEN, Adn.id(gen));
        entityData.set(MONTURA, montura);
        olvidar();
        refreshDimensions();
        Cuerpo c = cuerpo();
        float k = montura ? 1.3f : 1;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(c.vida() * k * (tiene(Gen.FUERZA) ? 2 : 1));
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(c.dano() * k * (tiene(Gen.FUERZA) ? 2 : 1));
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(c.velocidad());
        setHealth(getMaxHealth());
    }

    public EntityType<?> tipoCuerpo() {
        return Adn.tipo(entityData.get(CUERPO));
    }

    public EntityType<?> tipoGen() {
        return Adn.tipo(entityData.get(GEN));
    }

    public Cuerpo cuerpo() {
        return Cuerpo.de(tipoCuerpo());
    }

    public boolean montura() {
        return entityData.get(MONTURA);
    }

    public float escala() {
        return cuerpo().escala(montura());
    }

    /** El gen principal: el del segundo bicho. De él salen el poder y las piezas que le crecen. */
    public Gen gen() {
        if (genB == null)
            genB = Gen.de(tipoGen());
        return genB;
    }

    /** Lo que hace siempre lo tiene por los dos lados. */
    public boolean tiene(Gen g) {
        if (genA == null)
            genA = Gen.de(tipoCuerpo());
        return genA == g || gen() == g;
    }

    @Override
    public Component getTypeName() {
        return Component.literal(Adn.nombre(tipoCuerpo(), tipoGen()));
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (CUERPO.equals(dato) || GEN.equals(dato) || MONTURA.equals(dato)) {
            olvidar();
            refreshDimensions();
        }
    }

    private void olvidar() {
        genA = genB = null;
        dibujo = null;
    }

    @Override
    protected EntityDimensions getDefaultDimensions(Pose pose) {
        Cuerpo c = cuerpo();
        float e = c.escala(montura());
        return EntityDimensions.scalable(Math.min(2.4f, c.ancho() * e), Math.max(0.3f, c.alto() * e)).withEyeHeight(c.alto() * e * 0.85f);
    }

    // ------------------------------------------------------------------ cuando va por su cuenta

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new FloatGoal(this));
        goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.25, true));
        goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.2, 8, 3));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        targetSelector.addGoal(3, new HurtByTargetGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        boolean vuela = tiene(Gen.ALAS) && !onGround() && !isInWater();
        alasAntes = alas;
        alas = Mth.approach(alas, vuela ? 1 : 0, 0.12f);
        if (vuela && !isVehicle() && getDeltaMovement().y < -0.12)
            setDeltaMovement(getDeltaMovement().multiply(1, 0.6, 1));
        if (level().isClientSide) {
            adornos();
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        if (tickCount % 20 == 0)
            cuidar(sl);
        if (embiste > 0) {
            embiste--;
            for (LivingEntity e : cerca(getBoundingBox().inflate(0.8)))
                if (e.hurt(damageSources().mobAttack(this), fuerza(1.5f)))
                    e.knockback(1.6, getX() - e.getX(), getZ() - e.getZ());
        }
        if (tiene(Gen.HIELO))
            helar(sl);
        LivingEntity malo = getTarget();
        if (malo != null && malo.isAlive() && !isVehicle() && gen().ataca && listo() && distanceTo(malo) < 11 && hasLineOfSight(malo) && !isOrderedToSit())
            usarPoder(malo.getEyePosition().subtract(getEyePosition()).normalize());
        if (tiene(Gen.GRANJA) && --cosecha <= 0) {
            cosecha = COSECHA;
            dejar(sl);
        }
    }

    /** Lo que hace por quien la monta y por los de alrededor, una vez por segundo. */
    private void cuidar(ServerLevel sl) {
        for (Entity e : getPassengers())
            if (e instanceof LivingEntity p) {
                if (tiene(Gen.FUEGO)) {
                    p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, true));
                    p.clearFire();
                }
                if (tiene(Gen.ACUATICO))
                    p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60, 0, true, false, true));
                if (tiene(Gen.VENENO))
                    p.removeEffect(MobEffects.POISON);
            }
        if (tiene(Gen.ACUATICO))
            setAirSupply(getMaxAirSupply());
        if (tiene(Gen.SONICO) && tickCount % 40 == 0 && getOwner() != null && distanceTo(getOwner()) < 24)
            for (LivingEntity m : sl.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(18), m -> m instanceof Enemy && m.isAlive()))
                m.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
        if (tickCount % 100 == 0 && getHealth() < getMaxHealth() && getTarget() == null)
            heal(1);
    }

    /** Pisa el agua y se hiela, como con las botas de paso helado. */
    private void helar(ServerLevel sl) {
        if (!onGround() && getDeltaMovement().y > 0.2)
            return;
        int r = Mth.ceil(getBbWidth() / 2) + 1;
        BlockPos base = blockPosition().below();
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-r, 0, -r), base.offset(r, 0, r)))
            if (sl.getBlockState(p).is(Blocks.WATER) && sl.getFluidState(p).isSource() && sl.getBlockState(p.above()).isAir()
                    && sl.isUnobstructed(Blocks.FROSTED_ICE.defaultBlockState(), p, net.minecraft.world.phys.shapes.CollisionContext.empty())) {
                sl.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                sl.scheduleTick(p.immutable(), Blocks.FROSTED_ICE, Mth.nextInt(random, 60, 120));
            }
    }

    /** Lo que da ese bicho en una granja. */
    private void dejar(ServerLevel sl) {
        EntityType<?> t = gen() == Gen.GRANJA ? tipoGen() : tipoCuerpo();
        List<ItemStack> l = new java.util.ArrayList<>(sl.getServer().reloadableRegistries().getLootTable(t.getDefaultLootTable())
                .getRandomItems(new LootParams.Builder(sl).withParameter(LootContextParams.THIS_ENTITY, this).withParameter(LootContextParams.ORIGIN, position())
                        .withParameter(LootContextParams.DAMAGE_SOURCE, damageSources().generic()).create(LootContextParamSets.ENTITY)));
        if (t == EntityType.SHEEP)
            l.add(new ItemStack(Items.WHITE_WOOL, 2));
        if (t == EntityType.CHICKEN)
            l.add(new ItemStack(Items.EGG, 2));
        for (ItemStack s : l) {
            ItemStack resto = tiene(Gen.BODEGA) ? bodega.addItem(s) : s;
            if (!resto.isEmpty())
                spawnAtLocation(resto);
        }
        playSound(SoundEvents.CHICKEN_EGG, 1, 0.8f);
    }

    /** Chispas, llamas, copos... según el gen. */
    private void adornos() {
        if (random.nextInt(4) != 0)
            return;
        ParticleOptions p = switch (gen()) {
            case FUEGO -> ParticleTypes.FLAME;
            case HIELO -> ParticleTypes.SNOWFLAKE;
            case TELETRANSPORTE -> ParticleTypes.PORTAL;
            case VENENO -> random.nextInt(4) == 0 ? ParticleTypes.ITEM_SLIME : null;
            case ACUATICO -> isInWater() ? ParticleTypes.BUBBLE : random.nextInt(3) == 0 ? ParticleTypes.FALLING_WATER : null;
            case GRANJA -> random.nextInt(8) == 0 ? ParticleTypes.HAPPY_VILLAGER : null;
            case SONICO -> random.nextInt(4) == 0 ? ParticleTypes.SCULK_CHARGE_POP : null;
            default -> null;
        };
        if (p != null)
            level().addParticle(p, getRandomX(0.6), getY() + getBbHeight() * (0.4 + random.nextFloat() * 0.6), getRandomZ(0.6), 0, 0.01, 0);
    }

    // ------------------------------------------------------------------ montarla

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (!isOwnedBy(p))
            return InteractionResult.PASS;
        boolean cliente = level().isClientSide;
        if (isFood(s) && getHealth() < getMaxHealth()) {
            if (!cliente) {
                heal(2f * s.get(DataComponents.FOOD).nutrition());
                playSound(SoundEvents.GENERIC_EAT, 1, 0.9f);
                ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY() + getBbHeight(), getZ(), 4, 0.4, 0.3, 0.4, 0);
                s.consume(1, p);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (s.getItem() instanceof com.voltaje.clonadora.JaulaItem || s.getItem() instanceof JeringuillaItem || s.is(Items.NAME_TAG) || s.is(Items.LEAD))
            return InteractionResult.PASS;
        if (p.isSecondaryUseActive() || !montura()) {
            if (!cliente) {
                if (p.isSecondaryUseActive() && tiene(Gen.BODEGA))
                    p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.threeRows(id, inv, bodega), getDisplayName()));
                else {
                    setOrderedToSit(!isOrderedToSit());
                    getNavigation().stop();
                    setTarget(null);
                    p.displayClientMessage(Component.empty().append(getDisplayName()).append(isOrderedToSit() ? " se queda aquí" : " te sigue").withStyle(ChatFormatting.AQUA), true);
                }
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!cliente && !isVehicle()) {
            setOrderedToSit(false);
            p.setYRot(getYRot());
            p.startRiding(this);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean isFood(ItemStack s) {
        return s.has(DataComponents.FOOD);
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p && isOwnedBy(p) ? p : null;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float parte) {
        Cuerpo c = cuerpo();
        float k = escala();
        return new Vec3(0, c.espalda() * k + 0.06, (c.hombros() - 0.35) * k * 0.6).yRot(-yBodyRot * Mth.DEG_TO_RAD);
    }

    @Override
    protected void tickRidden(Player p, Vec3 entrada) {
        super.tickRidden(p, entrada);
        setRot(p.getYRot(), p.getXRot() * 0.5f);
        yRotO = yBodyRot = yHeadRot = getYRot();
        if (!isControlledByLocalInstance())
            return;
        if (salto > 0 && onGround()) {
            Vec3 v = getDeltaMovement();
            double alto = (tiene(Gen.SALTO) ? 1.25 : 0.62) * salto + getJumpBoostPower();
            Vec3 empuje = entrada.z > 0 ? new Vec3(0, 0, 0.4 * salto).yRot(-getYRot() * Mth.DEG_TO_RAD) : Vec3.ZERO;
            setDeltaMovement(v.x + empuje.x, alto, v.z + empuje.z);
            hasImpulse = true;
        }
        salto = 0;
    }

    @Override
    protected Vec3 getRiddenInput(Player p, Vec3 entrada) {
        return new Vec3(p.xxa * 0.5f, 0, p.zza < 0 ? p.zza * 0.3f : p.zza);
    }

    @Override
    protected float getRiddenSpeed(Player p) {
        return (float) getAttributeValue(Attributes.MOVEMENT_SPEED) * (tiene(Gen.VELOCIDAD) ? 1.5f : 0.85f);
    }

    @Override
    public void travel(Vec3 entrada) {
        LivingEntity p = getControllingPassenger();
        boolean agua = isInWater() && tiene(Gen.ACUATICO), aire = tiene(Gen.ALAS) && (subir || !onGround()) && !isInWater();
        if (p == null || !agua && !aire) {
            super.travel(entrada);
            return;
        }
        Vec3 mira = p.getLookAngle(), lado = new Vec3(mira.z, 0, -mira.x);
        double rapido = agua ? 0.62 : 0.85;
        Vec3 quiero = mira.scale(entrada.z > 0 ? rapido : entrada.z < 0 ? -0.15 : 0).add(lado.scale(entrada.x * 0.5 * rapido));
        // en el aire sin mandarle nada, planea y va bajando
        quiero = new Vec3(quiero.x, (agua || entrada.z > 0 ? quiero.y : 0) + (subir ? 0.42 : agua ? 0 : -0.07), quiero.z);
        setDeltaMovement(getDeltaMovement().lerp(quiero, agua ? 0.16 : 0.1));
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(false);
    }

    @Override
    public boolean isNoGravity() {
        // para que el servidor no eche a quien va volando encima
        return super.isNoGravity() || !level().isClientSide && isVehicle() && tiene(Gen.ALAS);
    }

    @Override
    public boolean canBeRiddenUnderFluidType(net.neoforged.neoforge.fluids.FluidType type, Entity quien) {
        return true;
    }

    @Override
    public void onPlayerJump(int fuerza) {
        salto = fuerza >= 90 ? 1 : 0.4f + 0.4f * Math.max(0, fuerza) / 90f;
    }

    @Override
    public boolean canJump() {
        return !tiene(Gen.ALAS);
    }

    @Override
    public void handleStartJump(int fuerza) {
        playSound(SoundEvents.HORSE_JUMP, 0.4f, 1);
    }

    @Override
    public void handleStopJump() {
    }

    // ------------------------------------------------------------------ lo que aguanta

    @Override
    public boolean causeFallDamage(float alto, float mult, DamageSource f) {
        return !tiene(Gen.SALTO) && !tiene(Gen.ALAS) && super.causeFallDamage(alto * 0.6f, mult, f);
    }

    @Override
    public boolean onClimbable() {
        return tiene(Gen.TREPAR) && horizontalCollision || super.onClimbable();
    }

    @Override
    public boolean fireImmune() {
        return super.fireImmune() || tiene(Gen.FUEGO);
    }

    @Override
    public boolean canStandOnFluid(FluidState f) {
        return tiene(Gen.FUEGO) && f.is(FluidTags.LAVA);
    }

    @Override
    public boolean canDrownInFluidType(FluidType liquido) {
        return !tiene(Gen.ACUATICO) && super.canDrownInFluidType(liquido);
    }

    @Override
    public boolean isPushedByFluid() {
        return !tiene(Gen.ACUATICO) && super.isPushedByFluid();
    }

    @Override
    public boolean canFreeze() {
        return !tiene(Gen.HIELO) && super.canFreeze();
    }

    @Override
    public boolean canBeAffected(MobEffectInstance e) {
        return !(tiene(Gen.VENENO) && e.is(MobEffects.POISON)) && super.canBeAffected(e);
    }

    @Override
    public boolean isInvulnerableTo(DamageSource f) {
        return super.isInvulnerableTo(f) || f.is(DamageTypeTags.IS_EXPLOSION) && tiene(Gen.EXPLOSIVO) || f.is(DamageTypeTags.IS_PROJECTILE) && tiene(Gen.TELETRANSPORTE)
                || f.getEntity() != null && hasPassenger(f.getEntity());
    }

    @Override
    public boolean hurt(DamageSource f, float n) {
        // un golpe sin querer de su dueño no le hace nada; agachado sí
        if (f.getEntity() instanceof Player p && isOwnedBy(p) && !p.isShiftKeyDown() && !f.isCreativePlayer())
            return false;
        return super.hurt(f, n);
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        boolean ok = super.doHurtTarget(e);
        if (ok && e instanceof LivingEntity v) {
            if (tiene(Gen.VENENO))
                v.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1), this);
            if (tiene(Gen.FUEGO))
                v.igniteForSeconds(4);
            if (tiene(Gen.HIELO))
                v.setTicksFrozen(Math.max(v.getTicksFrozen(), 200));
        }
        return ok;
    }

    @Override
    public boolean wantsToAttack(LivingEntity malo, LivingEntity dueno) {
        return enemigo(malo);
    }

    // ------------------------------------------------------------------ el poder

    public boolean listo() {
        return level().getGameTime() >= entityData.get(LISTO);
    }

    /** Lo que le queda para tenerlo listo, de 0 a 1. */
    public float recarga(float parte) {
        return Mth.clamp((entityData.get(LISTO) - level().getGameTime() - parte) / gen().espera, 0, 1);
    }

    private float fuerza(float k) {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * k;
    }

    /** A quién puede hacer daño: nunca a su dueño, a quien lleva encima ni a los demás bichos de su dueño. */
    private boolean enemigo(LivingEntity e) {
        if (e == this || !e.isAlive() || e.isSpectator() || e.getUUID().equals(getOwnerUUID()) || hasPassenger(e))
            return false;
        if (e instanceof net.minecraft.world.entity.OwnableEntity o && getOwnerUUID() != null && getOwnerUUID().equals(o.getOwnerUUID()))
            return false;
        return !(e instanceof Player p) || getOwner() instanceof Player d && d.canHarmPlayer(p);
    }

    private List<LivingEntity> cerca(AABB caja) {
        return level().getEntitiesOfClass(LivingEntity.class, caja, this::enemigo);
    }

    private Vec3 ojos() {
        LivingEntity p = getControllingPassenger();
        return p != null ? p.getEyePosition() : getEyePosition();
    }

    /** La boca, de donde sale lo que echa. */
    private Vec3 boca(Vec3 dir) {
        return position().add(0, getBbHeight() * 0.75, 0).add(dir.scale(getBbWidth() * 0.6));
    }

    private HitResult apuntar(Vec3 dir, double lejos) {
        Vec3 a = ojos(), b = a.add(dir.scale(lejos));
        BlockHitResult h = level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        EntityHitResult e = ProjectileUtil.getEntityHitResult(level(), this, a, h.getLocation(), new AABB(a, h.getLocation()).inflate(1), q -> q instanceof LivingEntity v && enemigo(v), 0.4f);
        return e != null ? e : h;
    }

    /** Los que tiene delante, en abanico. */
    private void abanico(Vec3 dir, double lejos, Consumer<LivingEntity> que) {
        Vec3 a = boca(dir);
        for (LivingEntity e : cerca(getBoundingBox().inflate(lejos))) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(a);
            if (d.length() < lejos && (d.length() < 2 || d.normalize().dot(dir) > 0.72) && hasLineOfSight(e))
                que.accept(e);
        }
    }

    private void soplo(ServerLevel sl, Vec3 dir, ParticleOptions p, int n, double v, double abre) {
        Vec3 a = boca(dir);
        for (int i = 0; i < n; i++)
            sl.sendParticles(p, a.x, a.y, a.z, 0, dir.x + random.nextGaussian() * abre, dir.y + random.nextGaussian() * abre, dir.z + random.nextGaussian() * abre, v * (0.6 + random.nextFloat() * 0.6));
    }

    /** La parte que se nota al momento en el juego de quien la monta. */
    public void impulso(Vec3 dir) {
        if (gen() == Gen.SALTO) {
            setDeltaMovement(dir.x * 1.5, Math.max(0.9, dir.y * 1.5 + 0.5), dir.z * 1.5);
            hasImpulse = true;
        } else if (gen() == Gen.VELOCIDAD) {
            Vec3 h = new Vec3(dir.x, 0, dir.z).normalize().scale(2.4);
            setDeltaMovement(h.x, getDeltaMovement().y + 0.1, h.z);
            hasImpulse = true;
        }
    }

    public boolean usarPoder(Vec3 dir) {
        if (!(level() instanceof ServerLevel sl) || !listo() || !isAlive())
            return false;
        DamageSource dano = damageSources().mobAttack(this);
        switch (gen()) {
            case ALAS -> {
                soplo(sl, dir, ParticleTypes.CLOUD, 50, 1.1, 0.22);
                sl.sendParticles(ParticleTypes.GUST, boca(dir).x, boca(dir).y, boca(dir).z, 2, 0.4, 0.4, 0.4, 0);
                abanico(dir, 10, e -> {
                    e.hurt(dano, fuerza(0.5f));
                    e.setDeltaMovement(e.getDeltaMovement().add(dir.x * 1.8, 0.7, dir.z * 1.8));
                    e.hurtMarked = true;
                });
                playSound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 1.5f, 0.8f);
            }
            case TELETRANSPORTE -> {
                Vec3 a = sitio(dir);
                if (a == null)
                    return false;
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(0.5), getZ(), 60, 0.5, 0.8, 0.5, 0.1);
                playSound(SoundEvents.ENDERMAN_TELEPORT, 1, 1);
                irA(a);
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY(0.5), getZ(), 60, 0.5, 0.8, 0.5, 0.1);
                playSound(SoundEvents.ENDERMAN_TELEPORT, 1, 1.2f);
            }
            case EXPLOSIVO -> {
                sl.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY(0.5), getZ(), 1, 0, 0, 0, 0);
                playSound(SoundEvents.GENERIC_EXPLODE.value(), 3, 0.9f);
                onda(6, dano, 3, 1.4, 0.6);
            }
            case FUEGO -> {
                soplo(sl, dir, ParticleTypes.FLAME, 90, 0.6, 0.16);
                soplo(sl, dir, ParticleTypes.LAVA, 8, 0.5, 0.2);
                abanico(dir, 9, e -> {
                    e.igniteForSeconds(6);
                    e.hurt(dano, fuerza(1.5f));
                });
                playSound(SoundEvents.BLAZE_SHOOT, 1.5f, 0.7f);
            }
            case HIELO -> {
                soplo(sl, dir, ParticleTypes.SNOWFLAKE, 110, 0.7, 0.18);
                abanico(dir, 10, e -> {
                    e.setTicksFrozen(e.getTicksRequiredToFreeze() + 160);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3), this);
                    e.hurt(dano, fuerza(1.2f));
                });
                playSound(SoundEvents.PLAYER_HURT_FREEZE, 1.5f, 0.7f);
            }
            case SONICO -> {
                Vec3 a = boca(dir);
                for (int i = 1; i < 18; i++)
                    sl.sendParticles(ParticleTypes.SONIC_BOOM, a.x + dir.x * i, a.y + dir.y * i, a.z + dir.z * i, 1, 0, 0, 0, 0);
                for (LivingEntity e : cerca(new AABB(a, a.add(dir.scale(18))).inflate(1.5)))
                    if (e.getBoundingBox().inflate(1).clip(a, a.add(dir.scale(18))).isPresent()) {
                        e.hurt(damageSources().sonicBoom(this), fuerza(2));
                        e.push(dir.x * 1.5, 0.4, dir.z * 1.5);
                        e.hurtMarked = true;
                    }
                playSound(SoundEvents.WARDEN_SONIC_BOOM, 2, 1);
            }
            case VENENO -> {
                Vec3 h = apuntar(dir, 16).getLocation();
                AreaEffectCloud n = new AreaEffectCloud(sl, h.x, h.y, h.z);
                n.setOwner(this);
                n.setRadius(3);
                n.setDuration(120);
                n.setWaitTime(5);
                n.addEffect(new MobEffectInstance(MobEffects.POISON, 140, 1));
                sl.addFreshEntity(n);
                rastro(sl, h, ParticleTypes.ITEM_SLIME);
                playSound(SoundEvents.LLAMA_SPIT, 1.5f, 0.7f);
            }
            case TIRADOR -> {
                Vec3 a = boca(dir);
                for (int i = -2; i <= 2; i++) {
                    Arrow f = new Arrow(sl, this, new ItemStack(Items.ARROW), null);
                    f.setPos(a.x, a.y, a.z);
                    Vec3 d = dir.yRot(i * 0.09f);
                    f.shoot(d.x, d.y + 0.04, d.z, 2.6f, 1);
                    f.setBaseDamage(Math.max(2, fuerza(0.5f)));
                    f.pickup = AbstractArrow.Pickup.DISALLOWED;
                    sl.addFreshEntity(f);
                }
                playSound(SoundEvents.CROSSBOW_SHOOT, 1.5f, 0.9f);
            }
            case TREPAR -> {
                HitResult h = apuntar(dir, 20);
                rastro(sl, h.getLocation(), new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COBWEB.defaultBlockState()));
                if (h instanceof EntityHitResult q && q.getEntity() instanceof LivingEntity e) {
                    e.hurt(dano, fuerza(0.8f));
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 140, 6), this);
                    e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 140, 1), this);
                }
                playSound(SoundEvents.SPIDER_AMBIENT, 1.5f, 1.5f);
            }
            case ACUATICO -> {
                soplo(sl, dir, ParticleTypes.SPLASH, 60, 1, 0.1);
                soplo(sl, dir, ParticleTypes.FISHING, 60, 0.6, 0.06);
                clearFire();
                getPassengers().forEach(Entity::clearFire);
                abanico(dir, 12, e -> {
                    e.hurt(dano, fuerza(e.fireImmune() ? 2 : 0.8f));
                    e.push(dir.x * 1.3, 0.35, dir.z * 1.3);
                    e.hurtMarked = true;
                });
                Vec3 a = boca(dir);
                for (int i = 1; i < 10; i++)
                    for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(a.add(dir.scale(i))).offset(-1, -1, -1), BlockPos.containing(a.add(dir.scale(i))).offset(1, 1, 1)))
                        if (sl.getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE))
                            sl.removeBlock(p, false);
                playSound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.5f, 1.2f);
            }
            case SALTO -> {
                sl.sendParticles(ParticleTypes.CLOUD, getX(), getY(), getZ(), 30, 0.6, 0.1, 0.6, 0.1);
                playSound(SoundEvents.GOAT_LONG_JUMP, 1.5f, 0.9f);
            }
            case BODEGA -> {
                int n = 0;
                for (ItemEntity i : sl.getEntitiesOfClass(ItemEntity.class, getBoundingBox().inflate(12), ItemEntity::isAlive)) {
                    ItemStack resto = bodega.addItem(i.getItem().copy());
                    n += i.getItem().getCount() - resto.getCount();
                    if (resto.isEmpty())
                        i.discard();
                    else
                        i.setItem(resto);
                }
                if (getControllingPassenger() instanceof Player p)
                    p.displayClientMessage(Component.literal(n > 0 ? "Guarda " + n + " objetos en la bodega" : "No hay nada que recoger").withStyle(ChatFormatting.YELLOW), true);
                playSound(SoundEvents.ITEM_PICKUP, 1, 0.7f);
            }
            case FUERZA -> {
                BlockState suelo = sl.getBlockState(getOnPos());
                if (!suelo.isAir())
                    sl.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, suelo), getX(), getY() + 0.1, getZ(), 160, 2.4, 0.2, 2.4, 0.3);
                sl.sendParticles(ParticleTypes.SWEEP_ATTACK, getX(), getY() + 0.5, getZ(), 12, 2, 0.2, 2, 0);
                playSound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 2, 0.8f);
                onda(5.5, dano, 1.4f, 0.8, 0.9);
            }
            case VELOCIDAD -> {
                embiste = 12;
                sl.sendParticles(ParticleTypes.CRIT, getX(), getY(0.4), getZ(), 40, 0.6, 0.4, 0.6, 0.4);
                playSound(SoundEvents.RAVAGER_ROAR, 0.8f, 1.6f);
            }
            case GRANJA -> {
                int n = 0;
                BlockPos c = blockPosition();
                for (BlockPos p : BlockPos.betweenClosed(c.offset(-5, -2, -5), c.offset(5, 2, 5)))
                    if (sl.getBlockState(p).getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock && !sl.getBlockState(p).is(Blocks.GRASS_BLOCK)
                            && BoneMealItem.growCrop(new ItemStack(Items.BONE_MEAL), sl, p.immutable())) {
                        n++;
                        sl.levelEvent(net.minecraft.world.level.block.LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, p, 8);
                    }
                playSound(n > 0 ? SoundEvents.BONE_MEAL_USE : SoundEvents.GRASS_STEP, 1, 1);
            }
        }
        swing(InteractionHand.MAIN_HAND, true);
        entityData.set(LISTO, sl.getGameTime() + gen().espera);
        return true;
    }

    /** Golpea a todos los de alrededor, más cuanto más cerca. */
    private void onda(double radio, DamageSource dano, float k, double empuja, double sube) {
        for (LivingEntity e : cerca(getBoundingBox().inflate(radio))) {
            double d = Math.max(0, e.distanceTo(this) - getBbWidth() / 2);
            if (d > radio)
                continue;
            float f = (float) (1 - d / radio * 0.6);
            e.hurt(dano, fuerza(k) * f);
            Vec3 h = e.position().subtract(position()).multiply(1, 0, 1).normalize();
            e.setDeltaMovement(e.getDeltaMovement().add(h.x * empuja * f, sube * f, h.z * empuja * f));
            e.hurtMarked = true;
        }
    }

    private void rastro(ServerLevel sl, Vec3 a, ParticleOptions p) {
        Vec3 b = position().add(0, getBbHeight() * 0.75, 0);
        int n = (int) (b.distanceTo(a) * 4);
        for (int i = 1; i <= n; i++) {
            Vec3 q = b.lerp(a, i / (double) n);
            sl.sendParticles(p, q.x, q.y, q.z, 1, 0.05, 0.05, 0.05, 0);
        }
        sl.sendParticles(p, a.x, a.y, a.z, 24, 0.5, 0.3, 0.5, 0.05);
    }

    /** Dónde cabe, en la dirección en que se mira. */
    @Nullable
    private Vec3 sitio(Vec3 dir) {
        Vec3 a = ojos(), fin = apuntar(dir, 24).getLocation();
        double d = a.distanceTo(fin);
        for (double q = d; q > 2; q -= 0.75) {
            Vec3 p = a.add(dir.scale(q));
            for (double sube = 0; sube <= 2.5; sube += 0.5) {
                Vec3 s = new Vec3(p.x, p.y - (q < d - 1 || sube > 0 ? 0 : 0.01) + sube, p.z);
                AABB caja = getDimensions(getPose()).makeBoundingBox(s);
                if (level().noCollision(this, caja) && level().getWorldBorder().isWithinBounds(caja))
                    return s;
            }
        }
        return null;
    }

    private void irA(Vec3 a) {
        fallDistance = 0;
        LivingEntity p = getControllingPassenger();
        if (p instanceof ServerPlayer sp) {
            // la mueve el juego de quien la monta: hay que decírselo a él
            absMoveTo(a.x, a.y, a.z, getYRot(), getXRot());
            sp.connection.send(new ClientboundMoveVehiclePacket(this));
            sp.fallDistance = 0;
        } else
            teleportTo(a.x, a.y, a.z);
    }

    // ------------------------------------------------------------------ lo demás

    @Nullable
    private static SoundEvent voz(EntityType<?> t, String que) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(t);
        return BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "entity." + id.getPath() + "." + que));
    }

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        SoundEvent a = voz(random.nextBoolean() ? tipoCuerpo() : tipoGen(), "ambient");
        return a != null ? a : voz(tipoCuerpo(), "ambient");
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource f) {
        SoundEvent a = voz(tipoCuerpo(), "hurt");
        return a != null ? a : super.getHurtSound(f);
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        SoundEvent a = voz(tipoCuerpo(), "death");
        return a != null ? a : super.getDeathSound();
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (montura() ? 0.8f : 1.15f);
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel sl, AgeableMob otro) {
        return null;
    }

    @Override
    public boolean canMate(net.minecraft.world.entity.animal.Animal otro) {
        return false;
    }

    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double lejos) {
        return false;
    }

    @Override
    public boolean isBaby() {
        return false;
    }

    /** Si muere, quedan sus dos muestras para volver a hacerla. */
    @Override
    protected void dropCustomDeathLoot(ServerLevel sl, DamageSource f, boolean reciente) {
        super.dropCustomDeathLoot(sl, f, reciente);
        spawnAtLocation(Adn.muestra(tipoCuerpo()));
        spawnAtLocation(Adn.muestra(tipoGen()));
        for (int i = 0; i < bodega.getContainerSize(); i++) {
            ItemStack s = bodega.removeItemNoUpdate(i);
            if (!s.isEmpty())
                spawnAtLocation(s);
        }
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putString("Cuerpo", entityData.get(CUERPO));
        t.putString("Gen", entityData.get(GEN));
        t.putBoolean("Montura", montura());
        t.putInt("Cosecha", cosecha);
        t.put("Bodega", bodega.createTag(registryAccess()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        if (t.contains("Cuerpo")) {
            float vida = t.contains("Health") ? t.getFloat("Health") : 0;
            mezclar(Adn.tipo(t.getString("Cuerpo")), Adn.tipo(t.getString("Gen")), t.getBoolean("Montura"));
            if (vida > 0)
                setHealth(vida);
        }
        super.readAdditionalSaveData(t);
        cosecha = t.contains("Cosecha") ? t.getInt("Cosecha") : COSECHA;
        bodega.fromTag(t.getList("Bodega", 10), registryAccess());
    }

    // ---------------------------------------------------------------- el silbato

    @Override
    public boolean oye(Player p) {
        return isOwnedBy(p);
    }

    @Override
    public boolean quieto() {
        return isOrderedToSit();
    }

    @Override
    public void atender(Player p, boolean seQueda) {
        setOrderedToSit(seQueda);
    }
}
