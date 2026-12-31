package com.voltaje.jurasico.dino;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.genetica.AtiendeSilbato;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.LogrosJurasico;
import com.voltaje.jurasico.item.HuevoItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

/**
 * Un dinosaurio, de la especie que diga su tipo. Crece, pasa hambre, duerme con los dardos y, si es tuyo, obedece y se deja montar. Con
 * mucha hambre no conoce a nadie. Los poderes están en {@link Poderes} y lo que hace por su cuenta en {@link Metas}.
 */
public class DinoEntity extends TamableAnimal implements PlayerRideableJumping, AtiendeSilbato {

    /** Lo que le ha mandado su dueño. */
    public static final int LIBRE = 0, SEGUIR = 1, QUIETO = 2;
    /** Los avisos que manda el servidor para que se vean los gestos. */
    public static final byte MORDER = 70, RUGIR = 71, ESPECIAL = 72, COMER = 73, DOMADO = 74;
    /** Cada cuántos ticks pierde un punto de tripa y cada cuántos crece uno. */
    private static final int HAMBRE = 600, CRECE = 240;
    /** Con menos de esto caza, y con menos de lo otro se come a su dueño. */
    public static final int CAZA = 35, FAMELICO = 6;

    private static final EntityDataAccessor<Integer> CRECIDO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SACIADO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TONO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ORDEN = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> DORMIDO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SILLA = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> SUELTO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> VOLANDO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.BOOLEAN);
    /** A qué hora del mundo vuelve a tener listo el poder. */
    private static final EntityDataAccessor<Long> LISTO = SynchedEntityData.defineId(DinoEntity.class, EntityDataSerializers.LONG);

    // sin valor inicial: ya se usa mientras se está creando
    private Especie especie;
    @Nullable
    private BlockPos casa;
    private int hambre = 0, crece = 0, sedante = 0, sueno = 0, confianza = 0, mordisco = 0;
    /** Lo que le queda de salto o de embestida: hace daño a lo que toca. */
    int embiste = 0;
    private boolean pideSalto = false;
    private double andado = 0;

    // ---- lo que solo usa el que lo dibuja
    /** En el juego de quien lo monta: si tiene pulsada la tecla de saltar. */
    public boolean subir = false;
    public int gesto = 0, gestoDesde = -100;
    public float sueloAntes = 0, suelo = 0, alas = 0, alasAntes = 0, giro = 0, giroAntes = 0;
    private float yawAntes = 0;

    public DinoEntity(EntityType<? extends DinoEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 5 + especie().vida / 10;
        if (especie().nada()) {
            setPathfindingMalus(PathType.WATER, 0);
            moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.1f, 0.1f, true);
            lookControl = new SmoothSwimmingLookControl(this, 10);
        } else if (especie().pesado())
            setPathfindingMalus(PathType.LEAVES, 0);
    }

    public static AttributeSupplier.Builder atributos(Especie e) {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, e.vida).add(Attributes.MOVEMENT_SPEED, e.velocidad).add(Attributes.ATTACK_DAMAGE, e.dano)
                .add(Attributes.FOLLOW_RANGE, 28).add(Attributes.STEP_HEIGHT, e.pesado() ? 1.6 : 1.1).add(Attributes.KNOCKBACK_RESISTANCE, e.pesado() ? 1 : 0.3)
                .add(Attributes.ARMOR, e == Especie.ANQUILOSAURIO ? 16 : e == Especie.TRICERATOPS || e == Especie.ESTEGOSAURIO ? 8 : 3).add(Attributes.ATTACK_KNOCKBACK, e.pesado() ? 1 : 0.2);
    }

    // ------------------------------------------------------------------ cómo es

    public Especie especie() {
        if (especie == null) {
            Especie e = Especie.de(getType());
            especie = e == null ? Especie.TREX : e;
        }
        return especie;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CRECIDO, 100);
        b.define(SACIADO, 70);
        b.define(TONO, 0);
        b.define(ORDEN, LIBRE);
        b.define(DORMIDO, false);
        b.define(SILLA, false);
        b.define(SUELTO, false);
        b.define(VOLANDO, false);
        b.define(LISTO, 0L);
    }

    public int crecido() {
        return entityData.get(CRECIDO);
    }

    public int saciado() {
        return entityData.get(SACIADO);
    }

    public int tono() {
        return entityData.get(TONO);
    }

    public int orden() {
        return entityData.get(ORDEN);
    }

    public boolean dormido() {
        return entityData.get(DORMIDO);
    }

    public boolean ensillado() {
        return entityData.get(SILLA);
    }

    /** Se ha escapado: no obedece hasta que lo duermas o le des de comer. */
    public boolean suelto() {
        return entityData.get(SUELTO);
    }

    public boolean volando() {
        return entityData.get(VOLANDO);
    }

    void volar(boolean si) {
        if (si != volando())
            entityData.set(VOLANDO, si);
    }

    public boolean adulto() {
        return crecido() >= 100;
    }

    public boolean hambriento() {
        return saciado() < CAZA;
    }

    /** Con la tripa vacía del todo, un carnívoro no conoce a nadie. */
    public boolean famelico() {
        return saciado() < FAMELICO && especie().carnivoro();
    }

    public void ponerTono(int t) {
        entityData.set(TONO, Math.floorMod(t, 3));
    }

    public void ponerSaciado(int n) {
        entityData.set(SACIADO, Mth.clamp(n, 0, 100));
    }

    public void ponerSuelto(boolean si) {
        entityData.set(SUELTO, si);
    }

    public void ponerSilla(boolean si) {
        entityData.set(SILLA, si);
    }

    public void ponerCrecido(int n) {
        entityData.set(CRECIDO, Mth.clamp(n, 0, 100));
        float parte = getHealth() / getMaxHealth(), k = 0.12f + 0.88f * crecido() / 100;
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(Math.max(6, Math.round(especie().vida * k)));
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(Math.max(2, especie().dano * k));
        getAttribute(Attributes.STEP_HEIGHT).setBaseValue(especie().pesado() && crecido() > 60 ? 1.6 : 1.1);
        setHealth(getMaxHealth() * parte);
        refreshDimensions();
    }

    @Override
    public float getAgeScale() {
        return 0.2f + 0.8f * crecido() / 100;
    }

    @Override
    public boolean isBaby() {
        return crecido() < 60;
    }

    @Override
    public void setBaby(boolean cria) {
        ponerCrecido(cria ? 0 : 100);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (CRECIDO.equals(dato))
            refreshDimensions();
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType como, @Nullable SpawnGroupData g) {
        ponerTono(random.nextInt(3));
        SpawnGroupData r = super.finalizeSpawn(l, d, como, g);
        setAge(0);
        return r;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }

    // ------------------------------------------------------------------ por su cuenta

    @Override
    protected void registerGoals() {
        Metas.poner(this, goalSelector, targetSelector);
    }

    @Override
    protected PathNavigation createNavigation(Level l) {
        return especie().nada() ? new WaterBoundPathNavigation(this, l) : super.createNavigation(l);
    }

    @Override
    public float getWalkTargetValue(BlockPos p, LevelReader l) {
        return especie().nada() ? l.getFluidState(p).isEmpty() ? 0 : 10 : 0;
    }

    /** Hace lo que quiere y no lo que le mandan. */
    public boolean porLibre() {
        return !isTame() || suelto() || famelico() || orden() == LIBRE;
    }

    @Nullable
    public BlockPos casa() {
        return casa;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            dibujable();
            return;
        }
        ServerLevel sl = (ServerLevel) level();
        if (especie().vuela() && volando() && (onGround() || isInWater()) && !isVehicle())
            volar(false);
        setNoGravity(volando() && !isVehicle());
        if (mordisco > 0)
            mordisco--;
        if (embiste > 0) {
            embiste--;
            for (LivingEntity e : cerca(getBoundingBox().inflate(0.9)))
                if (e.hurt(damageSources().mobAttack(this), fuerza(1.4f)))
                    e.knockback(especie().pesado() ? 2.2 : 0.8, getX() - e.getX(), getZ() - e.getZ());
        }
        dormirse(sl);
        if (++hambre >= HAMBRE) {
            hambre = 0;
            ponerSaciado(saciado() - 1);
        }
        if (!adulto() && saciado() > 15 && ++crece >= (saciado() > 70 ? CRECE / 2 : CRECE)) {
            crece = 0;
            ponerCrecido(crecido() + 1);
            if (adulto() && getOwner() instanceof ServerPlayer p) {
                p.displayClientMessage(Component.empty().append(getDisplayName()).append(" ya es adulto").withStyle(ChatFormatting.GREEN), true);
                LogrosJurasico.dar(p, "adulto");
            }
        }
        if (famelico() && isVehicle() && tickCount % 40 == 0) {
            if (getFirstPassenger() instanceof Player p)
                p.displayClientMessage(Component.empty().append(getDisplayName()).append(" se muere de hambre: ¡ya no te conoce!").withStyle(ChatFormatting.RED), true);
            ejectPassengers();
        }
        if (tickCount % 100 == 0 && getHealth() < getMaxHealth() && saciado() > 20)
            heal(1 + especie().vida / 60f);
        if (saciado() == 0 && tickCount % 200 == 0 && getHealth() > getMaxHealth() * 0.3f)
            hurt(damageSources().starve(), 1);
        LivingEntity malo = getTarget();
        if (malo != null && malo.isAlive() && !dormido() && getControllingPassenger() == null && listo() && adulto() && random.nextInt(12) == 0)
            Poderes.solo(this, malo);
        if (especie().pesado() && horizontalCollision && tickCount % 4 == 0)
            apartar(sl);
    }

    /** Los grandes no rodean las hojas ni las flores: las atraviesan. */
    private void apartar(ServerLevel sl) {
        if (!sl.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || crecido() < 50)
            return;
        AABB c = getBoundingBox().inflate(0.35, 0, 0.35);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(c.minX, c.minY + 0.1, c.minZ), BlockPos.containing(c.maxX, c.maxY, c.maxZ))) {
            BlockState b = sl.getBlockState(p);
            if (b.is(BlockTags.LEAVES))
                sl.destroyBlock(p, true, this);
        }
    }

    /** La mordaza del sueño: los dardos, lo que dura y despertarse. */
    private void dormirse(ServerLevel sl) {
        if (dormido()) {
            if (tickCount % 30 == 0)
                sl.sendParticles(ParticleTypes.ENCHANTED_HIT, getX(), getY() + getBbHeight() * 0.7, getZ(), 2, getBbWidth() / 4, 0.2, getBbWidth() / 4, 0.02);
            if (--sueno <= 0)
                despertar();
        } else if (sedante > 0 && tickCount % 400 == 0)
            sedante--;
    }

    /** Un dardo más. Los que aguanta dependen de lo grande que sea. */
    public void dardo(@Nullable LivingEntity quien) {
        if (dormido())
            return;
        sedante++;
        int hacen = Math.max(1, Math.round(especie().dardos * (0.3f + 0.7f * crecido() / 100)));
        if (sedante >= hacen)
            dormir(1600);
        else if (quien instanceof Player p)
            p.displayClientMessage(Component.literal("Dardos: " + sedante + " de " + hacen).withStyle(ChatFormatting.AQUA), true);
    }

    public void dormir(int ticks) {
        sedante = 0;
        sueno = ticks;
        ejectPassengers();
        volar(false);
        setTarget(null);
        getNavigation().stop();
        entityData.set(DORMIDO, true);
        // al dormirse deja de estar suelto: se le puede meter en una jaula y devolverlo a su sitio
        ponerSuelto(false);
    }

    public void despertar() {
        sueno = 0;
        confianza = 0;
        entityData.set(DORMIDO, false);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || dormido();
    }

    public void ordenar(int cual) {
        entityData.set(ORDEN, Mth.clamp(cual, LIBRE, QUIETO));
        setTarget(null);
        getNavigation().stop();
        casa = cual == LIBRE ? blockPosition() : null;
        aCasa();
    }

    private void aCasa() {
        if (casa != null && isTame())
            restrictTo(casa, 28);
        else
            clearRestriction();
    }

    // ------------------------------------------------------------------ el silbato

    @Override
    public boolean oye(Player p) {
        return isOwnedBy(p) && !dormido() && !famelico() && !isVehicle();
    }

    @Override
    public boolean quieto() {
        return orden() == QUIETO;
    }

    @Override
    public void atender(Player p, boolean seQueda) {
        ordenar(seQueda ? QUIETO : SEGUIR);
        ponerSuelto(false);
        volar(false);
    }

    @Override
    public boolean puedeVenir(Player p) {
        return !especie().nada() || p.isInWater();
    }

    // ------------------------------------------------------------------ comer y pelear

    @Override
    public boolean isFood(ItemStack s) {
        return especie().dieta.llena(s) > 0;
    }

    /** Se come uno de esos objetos. */
    public void comer(ItemStack s) {
        if (s.isEmpty())
            return;
        int n = especie().dieta.llena(s);
        if (level() instanceof ServerLevel sl) {
            Vec3 b = boca();
            sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s.copyWithCount(1)), b.x, b.y, b.z, 14, 0.25, 0.2, 0.25, 0.06);
            sl.broadcastEntityEvent(this, COMER);
        }
        playSound(SoundEvents.GENERIC_EAT, 1.2f, especie().pesado() ? 0.6f : 0.9f);
        // los pequeños se llenan antes que los gigantes
        ponerSaciado(saciado() + Math.max(1, Math.round(n * (especie().pesado() ? 0.7f : 1.4f))));
        heal(n / 6f);
        s.shrink(1);
    }

    /** De dónde sale lo que echa por la boca. */
    public Vec3 boca() {
        float k = getAgeScale();
        return position().add(new Vec3(0, especie().alto * k * (especie() == Especie.BRAQUIOSAURIO ? 1.15 : 0.78), (especie().ancho * 0.9 + 0.5) * k).yRot(-yBodyRot * Mth.DEG_TO_RAD));
    }

    float fuerza(float k) {
        return (float) getAttributeValue(Attributes.ATTACK_DAMAGE) * k;
    }

    /** A quién no le hace nada: a los que lleva, a su dueño (si no se muere de hambre) y a los demás bichos de su dueño. */
    public boolean enemigo(LivingEntity e) {
        if (e == this || !e.isAlive() || e.isSpectator() || hasPassenger(e))
            return false;
        UUID d = getOwnerUUID();
        if (d == null || famelico() || suelto())
            return !(e instanceof DinoEntity o && o.especie() == especie());
        if (d.equals(e.getUUID()) || e instanceof OwnableEntity o && d.equals(o.getOwnerUUID()))
            return false;
        return !(e instanceof Player p) || getOwner() instanceof Player q && q.canHarmPlayer(p);
    }

    java.util.List<LivingEntity> cerca(AABB caja) {
        return level().getEntitiesOfClass(LivingEntity.class, caja, this::enemigo);
    }

    /** Si se lo comería: los que caben en su boca, de lo que coma. */
    public boolean presa(LivingEntity e) {
        if (!enemigo(e) || dormido() || isBaby() && e.getBbHeight() > 1)
            return false;
        boolean salvaje = !isTame() || suelto();
        if (especie().dieta == Dieta.PESCADO && !(e instanceof net.minecraft.world.entity.animal.WaterAnimal) && !(especie().nada() && e.isInWater()))
            return false;
        if (e instanceof Player || e instanceof net.minecraft.world.entity.npc.AbstractVillager)
            return famelico() || salvaje && (suelto() || saciado() < 85);
        if (e instanceof DinoEntity o)
            return hambriento() && o.especie().vida * (0.3f + o.crecido() / 140f) < especie().vida;
        return hambriento() && (e instanceof Animal || e instanceof net.minecraft.world.entity.animal.WaterAnimal) && !(e instanceof TamableAnimal t && t.isTame());
    }

    @Override
    public boolean canAttack(LivingEntity e) {
        return !dormido() && enemigo(e) && super.canAttack(e);
    }

    @Override
    public boolean wantsToAttack(LivingEntity malo, LivingEntity dueno) {
        return enemigo(malo) && !isBaby();
    }

    /** Hasta dónde llega con la boca (o con los cuernos), desde su costado. */
    public double alcance() {
        return 0.8 + especie().ancho * getAgeScale() * 0.55;
    }

    @Override
    public boolean isWithinMeleeAttackRange(LivingEntity e) {
        return getBoundingBox().inflate(alcance(), 0.8, alcance()).intersects(e.getBoundingBox());
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        gestoATodos(MORDER);
        playSound(JurasicoRegistro.SON_MORDISCO.get(), 1, especie().pesado() ? 0.8f : 1.3f);
        boolean vivo = e.isAlive(), ok = super.doHurtTarget(e);
        if (ok && vivo && !e.isAlive())
            cazado(e);
        return ok;
    }

    /** Lo que caza, se lo come. */
    private void cazado(Entity e) {
        if (especie().carnivoro() && e instanceof LivingEntity v)
            ponerSaciado(saciado() + 15 + Math.round(v.getMaxHealth()));
    }

    public void gestoATodos(byte cual) {
        if (!level().isClientSide)
            level().broadcastEntityEvent(this, cual);
    }

    /** El mordisco del que va montado: a lo que tiene delante. */
    public void morderMontado(Player p) {
        if (mordisco > 0 || dormido() || level().isClientSide)
            return;
        mordisco = 12;
        Vec3 mira = Vec3.directionFromRotation(0, getYRot());
        LivingEntity mejor = null;
        double cerca = 1e9;
        for (LivingEntity e : cerca(getBoundingBox().inflate(alcance() + 1.6))) {
            Vec3 d = e.position().subtract(position()).multiply(1, 0, 1);
            double l = d.length();
            if ((l < 1.2 || d.normalize().dot(mira) > 0.35) && l < cerca) {
                cerca = l;
                mejor = e;
            }
        }
        if (mejor == null) {
            gestoATodos(MORDER);
            playSound(JurasicoRegistro.SON_MORDISCO.get(), 0.8f, especie().pesado() ? 0.8f : 1.3f);
        } else
            doHurtTarget(mejor);
        if (especie().vuela() && !onGround())
            Poderes.usar(this, p.getLookAngle());
    }

    @Override
    public boolean hurt(DamageSource f, float n) {
        if (f.getEntity() instanceof Player p && isOwnedBy(p) && !p.isShiftKeyDown() && !f.isCreativePlayer() && !suelto() && !famelico())
            return false;
        if (f.getEntity() != null && hasPassenger(f.getEntity()))
            return false;
        // un golpe de verdad lo despierta
        if (dormido() && n > 3 && !level().isClientSide)
            sueno = Math.min(sueno, 60);
        return super.hurt(f, n);
    }

    @Override
    public boolean causeFallDamage(float alto, float mult, DamageSource f) {
        return !especie().vuela() && super.causeFallDamage(alto * 0.4f, mult, f);
    }

    @Override
    public boolean canDrownInFluidType(FluidType t) {
        return !especie().nada() && super.canDrownInFluidType(t);
    }

    @Override
    public boolean isPushedByFluid() {
        return !especie().nada() && super.isPushedByFluid();
    }

    @Override
    public boolean isPushable() {
        return super.isPushable() && !especie().pesado();
    }

    // ------------------------------------------------------------------ el poder

    public boolean listo() {
        return level().getGameTime() >= entityData.get(LISTO);
    }

    /** Lo que le queda para tenerlo listo, de 0 a 1. */
    public float recarga(float parte) {
        return Mth.clamp((entityData.get(LISTO) - level().getGameTime() - parte) / especie().espera, 0, 1);
    }

    void gastarPoder() {
        entityData.set(LISTO, level().getGameTime() + especie().espera);
    }

    // ------------------------------------------------------------------ cuidarlo y montarlo

    /** Por su identidad, no buscándolo en el mundo: así también vale para el jugador de mentira de un Deployer. */
    @Override
    public boolean isOwnedBy(net.minecraft.world.entity.LivingEntity e) {
        return e != null && e.getUUID().equals(getOwnerUUID());
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean cliente = level().isClientSide, mio = isOwnedBy(p);
        if (s.getItem() instanceof com.voltaje.clonadora.JaulaItem || s.getItem() instanceof com.voltaje.genetica.JeringuillaItem || s.is(Items.NAME_TAG) || s.is(Items.LEAD)
                || s.getItem() instanceof net.minecraft.world.item.SpawnEggItem)
            return InteractionResult.PASS;
        if (dormido() && !isTame()) {
            if (!isFood(s)) {
                if (!cliente)
                    p.displayClientMessage(Component.literal("Dale de comer mientras duerme para que se fíe de ti").withStyle(ChatFormatting.AQUA), true);
                return InteractionResult.sidedSuccess(cliente);
            }
            if (!cliente)
                ganarselo(p, s);
            return InteractionResult.sidedSuccess(cliente);
        }
        // de comer se le puede dar a cualquiera, pero uno salvaje y despierto no se deja
        if (isFood(s) && isTame() && !dormido()) {
            if (saciado() >= 95 && adulto() && mio && getAge() == 0 && !isInLove()) {
                if (!cliente) {
                    comer(s);
                    setInLove(p);
                }
                return InteractionResult.sidedSuccess(cliente);
            }
            if (saciado() < 100) {
                if (!cliente) {
                    comer(s);
                    if (mio && suelto() && saciado() > 30) {
                        ponerSuelto(false);
                        p.displayClientMessage(Component.empty().append(getDisplayName()).append(" se ha calmado").withStyle(ChatFormatting.GREEN), true);
                    }
                }
                return InteractionResult.sidedSuccess(cliente);
            }
        }
        if (mio && s.is(JurasicoItems.SILLA.get()) && !ensillado()) {
            if (!adulto()) {
                if (!cliente)
                    p.displayClientMessage(Component.literal("Todavía es pequeño para la silla (" + crecido() + " %)").withStyle(ChatFormatting.RED), true);
            } else if (!cliente) {
                entityData.set(SILLA, true);
                s.consume(1, p);
                playSound(SoundEvents.HORSE_SADDLE, 1, 0.8f);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (mio && ensillado() && s.is(Items.SHEARS)) {
            if (!cliente) {
                entityData.set(SILLA, false);
                ejectPassengers();
                spawnAtLocation(JurasicoItems.SILLA.get());
                playSound(SoundEvents.SHEEP_SHEAR, 1, 0.8f);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!isTame())
            return InteractionResult.PASS;
        boolean monta = ensillado() && adulto() && !dormido() && !p.isSecondaryUseActive() && canAddPassenger(p) && (mio || getControllingPassenger() != null);
        if (monta) {
            if (!cliente) {
                volar(false);
                if (mio)
                    p.setYRot(getYRot());
                p.startRiding(this);
                if (p instanceof ServerPlayer sp)
                    LogrosJurasico.dar(sp, especie() == Especie.TREX ? "montar_trex" : "montar");
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (cliente)
            com.voltaje.jurasico.client.PantallaDino.abrir(this);
        return InteractionResult.sidedSuccess(cliente);
    }

    /** Darle de comer dormido: cada bocado, un poco más de confianza. */
    private void ganarselo(Player p, ItemStack s) {
        confianza += 8 + especie().dieta.llena(s);
        comer(s);
        int hace = 20 + especie().vida / 2;
        if (confianza >= hace) {
            tame(p);
            ponerSaciado(80);
            ordenar(SEGUIR);
            gestoATodos(DOMADO);
            sueno = Math.min(sueno, 60);
            if (p instanceof ServerPlayer sp)
                LogrosJurasico.dar(sp, "domar");
        } else
            p.displayClientMessage(Component.literal("Confianza: " + Math.min(99, confianza * 100 / hace) + " %").withStyle(ChatFormatting.AQUA), true);
    }

    @Override
    public boolean canMate(Animal otro) {
        return otro != this && otro instanceof DinoEntity d && d.especie() == especie() && isInLove() && d.isInLove();
    }

    /** No nacen crías: ponen un huevo, que hay que incubar. */
    @Override
    public void spawnChildFromBreeding(ServerLevel sl, Animal otro) {
        if (!(otro instanceof DinoEntity d))
            return;
        for (DinoEntity x : new DinoEntity[] { this, d }) {
            x.setAge(6000);
            x.resetLove();
        }
        spawnAtLocation(HuevoItem.de(especie(), random.nextBoolean() ? tono() : d.tono()));
        playSound(SoundEvents.TURTLE_LAY_EGG, 1.5f, 0.7f);
        if (getOwner() instanceof ServerPlayer p)
            LogrosJurasico.dar(p, "huevo_propio");
    }

    @Override
    @Nullable
    public AgeableMob getBreedOffspring(ServerLevel sl, AgeableMob otro) {
        return null;
    }

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p && isOwnedBy(p) && !dormido() ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < especie().plazas;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float parte) {
        int i = Math.max(0, getPassengers().indexOf(e));
        Especie x = especie();
        float k = getAgeScale();
        Vec3 v = new Vec3(0, x.espalda * k, (x.delante - i * 0.95f) * k);
        float cae = inclinado(1);
        if (cae != 0) {
            // volando y nadando se inclina por su centro, con quien lleva encima
            double c = x.alto * 0.5 * k;
            v = v.subtract(0, c, 0).xRot(-cae * Mth.DEG_TO_RAD).add(0, c, 0);
        }
        return v.yRot(-yBodyRot * Mth.DEG_TO_RAD);
    }

    @Override
    public boolean canSprint() {
        return true;
    }

    /** Cuánto gira por tick: los grandes, despacio. */
    private float giraPorTick() {
        return especie().pesado() ? 5.5f : especie().nada() ? 6 : 12;
    }

    @Override
    protected void tickRidden(Player p, Vec3 entrada) {
        super.tickRidden(p, entrada);
        boolean anda = Math.abs(entrada.x) + Math.abs(entrada.z) > 0.01 || volando();
        float y = anda || embiste > 0 ? Mth.approachDegrees(getYRot(), p.getYRot(), giraPorTick()) : getYRot();
        setRot(y, especie().vuela() || especie().nada() ? Mth.clamp(p.getXRot(), -50, 50) : 0);
        yRotO = yBodyRot = yHeadRot = getYRot();
        if (!isControlledByLocalInstance())
            return;
        if (pideSalto) {
            pideSalto = false;
            Poderes.impulso(this, p.getLookAngle());
        }
    }

    @Override
    protected Vec3 getRiddenInput(Player p, Vec3 entrada) {
        if (embiste > 0 && especie() == Especie.TRICERATOPS)
            return new Vec3(0, 0, 1);
        return new Vec3(p.xxa * 0.4f, 0, p.zza < 0 ? p.zza * 0.35f : p.zza);
    }

    @Override
    protected float getRiddenSpeed(Player p) {
        float v = (float) getAttributeValue(Attributes.MOVEMENT_SPEED) * (p.isSprinting() ? 1.15f : 0.75f);
        return embiste > 0 && especie() == Especie.TRICERATOPS ? v * 2.2f : v;
    }

    @Override
    public void travel(Vec3 entrada) {
        LivingEntity p = getControllingPassenger();
        if (especie().nada()) {
            nadar(entrada, p);
            return;
        }
        if (p == null || !especie().vuela()) {
            super.travel(entrada);
            return;
        }
        boolean aire = !isInWater() && (subir || !onGround());
        if (!aire) {
            super.travel(entrada);
            return;
        }
        // vuela hacia donde se mira; sin mandarle nada, planea y va bajando
        Vec3 mira = Vec3.directionFromRotation(getXRot(), getYRot());
        double rapido = p.isSprinting() ? 1.05 : 0.78;
        Vec3 quiero = mira.scale(entrada.z > 0 ? rapido : 0.25);
        quiero = new Vec3(quiero.x, (entrada.z > 0 ? quiero.y : 0) + (subir ? 0.4 : -0.06), quiero.z);
        setDeltaMovement(getDeltaMovement().lerp(quiero, 0.09));
        move(MoverType.SELF, getDeltaMovement());
        calculateEntityAnimation(false);
    }

    private void nadar(Vec3 entrada, @Nullable LivingEntity p) {
        if (!isInWater() || !isControlledByLocalInstance() && p != null) {
            super.travel(entrada);
            return;
        }
        if (p != null) {
            Vec3 mira = Vec3.directionFromRotation(getXRot(), getYRot());
            Vec3 quiero = mira.scale(entrada.z > 0 ? p.isSprinting() ? 0.95 : 0.65 : entrada.z < 0 ? -0.12 : 0).add(0, subir ? 0.2 : 0, 0);
            setDeltaMovement(getDeltaMovement().lerp(quiero, 0.12));
            move(MoverType.SELF, getDeltaMovement());
            calculateEntityAnimation(false);
        } else if (isEffectiveAi()) {
            moveRelative(getSpeed(), entrada);
            move(MoverType.SELF, getDeltaMovement());
            setDeltaMovement(getDeltaMovement().scale(0.9));
            if (getTarget() == null)
                setDeltaMovement(getDeltaMovement().add(0, -0.005, 0));
            calculateEntityAnimation(false);
        }
    }

    @Override
    public boolean isNoGravity() {
        // para que el servidor no eche a quien va volando encima
        return super.isNoGravity() || !level().isClientSide && isVehicle() && especie().vuela();
    }

    @Override
    public boolean canBeRiddenUnderFluidType(FluidType type, Entity quien) {
        return true;
    }

    /** Quien va en el mosasaurio respira y ve bajo el agua. */
    @Override
    protected void positionRider(Entity e, MoveFunction f) {
        super.positionRider(e, f);
        if (especie().nada() && e instanceof LivingEntity v && !level().isClientSide && tickCount % 20 == 0) {
            v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING, 60, 0, true, false, true));
            v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.CONDUIT_POWER, 60, 0, true, false, false));
        }
        if (e instanceof LivingEntity v && !(e instanceof Player))
            v.yBodyRot = yBodyRot;
    }

    // la barra de salto hace de barra del poder

    @Override
    public void onPlayerJump(int fuerza) {
        if (listo())
            pideSalto = true;
    }

    @Override
    public boolean canJump() {
        return !especie().vuela() && ensillado();
    }

    @Override
    public void handleStartJump(int fuerza) {
        if (getControllingPassenger() instanceof Player p)
            Poderes.usar(this, p.getLookAngle());
    }

    @Override
    public void handleStopJump() {
    }

    @Override
    public int getJumpCooldown() {
        return (int) Math.max(0, entityData.get(LISTO) - level().getGameTime());
    }

    // ------------------------------------------------------------------ sonidos

    @Override
    @Nullable
    protected SoundEvent getAmbientSound() {
        return dormido() ? null : voz();
    }

    public SoundEvent voz() {
        return (switch (especie()) {
            case TREX -> JurasicoRegistro.SON_TREX;
            case RAPTOR -> JurasicoRegistro.SON_RAPTOR;
            case DILOFOSAURIO -> JurasicoRegistro.SON_DILO;
            case BRAQUIOSAURIO -> JurasicoRegistro.SON_BRAQUIO;
            case PTERANODON -> JurasicoRegistro.SON_PTERA;
            case MOSASAURIO -> JurasicoRegistro.SON_MOSA;
            default -> JurasicoRegistro.SON_HERBIVORO;
        }).get();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource f) {
        return voz();
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return voz();
    }

    @Override
    public float getVoicePitch() {
        // las crías, más agudo
        return (1.9f - 0.9f * crecido() / 100) * (0.92f + random.nextFloat() * 0.16f);
    }

    @Override
    protected float getSoundVolume() {
        return especie().pesado() || especie().nada() ? 1.6f : 1;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected void playStepSound(BlockPos p, BlockState b) {
        if (especie().pesado() && crecido() > 50)
            playSound(JurasicoRegistro.SON_PASO.get(), especie() == Especie.BRAQUIOSAURIO ? 1.6f : 1, 0.9f + random.nextFloat() * 0.2f);
        else
            super.playStepSound(p, b);
    }

    @Override
    protected float nextStep() {
        return especie().pesado() ? moveDist + 1.9f * getAgeScale() : super.nextStep();
    }

    // ------------------------------------------------------------------ para dibujarlo

    @Override
    public void handleEntityEvent(byte id) {
        if (id >= MORDER && id <= COMER) {
            gesto = id;
            gestoDesde = tickCount;
            Poderes.verse(this, id);
        } else if (id == DOMADO)
            for (int i = 0; i < 20; i++)
                level().addParticle(ParticleTypes.HEART, getRandomX(1), getY(0.6 + random.nextFloat() * 0.6), getRandomZ(1), 0, 0.1, 0);
        else
            super.handleEntityEvent(id);
    }

    private void dibujable() {
        sueloAntes = suelo;
        suelo = Mth.approach(suelo, dormido() ? 1 : 0, 0.05f);
        alasAntes = alas;
        boolean vuela = especie().vuela() && !onGround() && !isInWater() && !dormido();
        alas = Mth.approach(alas, vuela ? 1 : 0, 0.1f);
        giroAntes = giro;
        giro += (Mth.clamp(Mth.wrapDegrees(yBodyRot - yawAntes) * 3, -40, 40) - giro) * 0.15f;
        yawAntes = yBodyRot;
        if (embiste > 0)
            embiste--;
        // el suelo tiembla con los pasos de los gigantes
        if (especie().pesado() && crecido() > 80 && onGround()) {
            andado += position().subtract(xo, yo, zo).horizontalDistance();
            double paso = especie() == Especie.TREX || especie() == Especie.BRAQUIOSAURIO ? 2.6 : 1e9;
            if (andado > paso) {
                andado = 0;
                Poderes.temblor(this, 0.35f, 7, 22);
            }
        }
    }

    /** Lo que se ve inclinado hacia arriba o hacia abajo: volando y nadando. */
    public float inclinado(float pt) {
        boolean si = especie().vuela() ? alas > 0.5f : especie().nada() && isInWater();
        return si ? Mth.lerp(pt, xRotO, getXRot()) * 0.8f : 0;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        // la cola y el cuello salen mucho de su caja
        return super.getBoundingBoxForCulling().inflate(especie().ancho * 1.6);
    }

    /** El acelerón del pteranodon en el aire, en el juego de quien lo lleva. */
    public void picado(Vec3 mira) {
        if (especie().vuela() && !onGround() && listo())
            Poderes.impulso(this, mira);
    }

    // ------------------------------------------------------------------ guardarlo

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Crecido", crecido());
        t.putInt("Saciado", saciado());
        t.putInt("Tono", tono());
        t.putInt("Orden", orden());
        t.putBoolean("Silla", ensillado());
        t.putBoolean("Suelto", suelto());
        t.putInt("Sueno", dormido() ? sueno : 0);
        t.putInt("Sedante", sedante);
        t.putInt("Confianza", confianza);
        if (casa != null)
            t.put("Casa", NbtUtils.writeBlockPos(casa));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        float vida = getHealth();
        if (t.contains("Crecido"))
            ponerCrecido(t.getInt("Crecido"));
        if (t.contains("Health"))
            setHealth(vida);
        if (t.contains("Saciado"))
            ponerSaciado(t.getInt("Saciado"));
        ponerTono(t.getInt("Tono"));
        entityData.set(ORDEN, Mth.clamp(t.getInt("Orden"), LIBRE, QUIETO));
        entityData.set(SILLA, t.getBoolean("Silla"));
        ponerSuelto(t.getBoolean("Suelto"));
        sueno = t.getInt("Sueno");
        entityData.set(DORMIDO, sueno > 0);
        sedante = t.getInt("Sedante");
        confianza = t.getInt("Confianza");
        casa = NbtUtils.readBlockPos(t, "Casa").orElse(null);
        aCasa();
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (ensillado())
            spawnAtLocation(JurasicoItems.SILLA.get());
    }
}
