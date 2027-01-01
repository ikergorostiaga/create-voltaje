package com.voltaje.heroe.villano;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Armas;
import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.traje.MisilEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Los malos con traje: los ladrones, con uno de chatarra robado, y el Doctor Cortocircuito, con un Coloso a su manera. */
public class VillanoEntity extends EnTrajeEntity implements Enemy {

    public static final int LADRON = 0, DOCTOR = 1;
    private static final EntityDataAccessor<Integer> TIPO = SynchedEntityData.defineId(VillanoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> FASE = SynchedEntityData.defineId(VillanoEntity.class, EntityDataSerializers.INT);

    private final ServerBossEvent barra = new ServerBossEvent(Component.literal("Doctor Cortocircuito"), BossEvent.BossBarColor.GREEN, BossEvent.BossBarOverlay.NOTCHED_6);
    private int recarga = 30, turno = 0, hace = 0, salva = 0, solo = 0;
    /** Lo que está haciendo el Doctor: nada, el unirrayo, los misiles, el salto o los puñetazos. */
    private int que = 0;

    public VillanoEntity(EntityType<? extends VillanoEntity> t, Level l) {
        super(t, l);
        xpReward = 30;
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ARMOR, 8).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.FOLLOW_RANGE, 64)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.ATTACK_KNOCKBACK, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TIPO, LADRON);
        b.define(FASE, 0);
    }

    public int tipo() {
        return entityData.get(TIPO);
    }

    public int fase() {
        return entityData.get(FASE);
    }

    public VillanoEntity preparar(int tipo) {
        entityData.set(TIPO, tipo);
        ItemStack s = HeroeItems.TRAJES.get(tipo == DOCTOR ? Modelo.COLOSO : Modelo.CHATARRA).get().lleno();
        TrajeItem.color(s, 0, tipo == DOCTOR ? 0x2F6B33 : 0x3A3A40);
        TrajeItem.color(s, 1, tipo == DOCTOR ? 0x26262B : 0x7A2A24);
        TrajeItem.color(s, 2, tipo == DOCTOR ? 0x7CFF4A : 0xFF5A2A);
        traje(s);
        if (tipo == DOCTOR) {
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(420);
            getAttribute(Attributes.ARMOR).setBaseValue(12);
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(1);
            getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(14);
            getAttribute(Attributes.SCALE).setBaseValue(Modelo.COLOSO.talla);
            xpReward = 400;
            setCustomName(Component.literal("Doctor Cortocircuito"));
        } else
            setCustomName(Component.literal("Ladrón con traje"));
        setHealth(getMaxHealth());
        return this;
    }

    // ------------------------------------------------------------------ lo que hace

    @Nullable
    private LivingEntity presa(ServerLevel l) {
        LivingEntity yo = getLastHurtByMob();
        LivingEntity mejor = yo != null && yo.isAlive() && Armas.vale(this, yo) && !(yo instanceof VillanoEntity) && distanceToSqr(yo) < 70 * 70 && !(yo instanceof Player p && p.isCreative()) ? yo : null;
        double cerca = mejor == null ? 64 * 64 : distanceToSqr(mejor) * 0.5;
        for (ServerPlayer p : l.players())
            if (p.isAlive() && !p.isCreative() && !p.isSpectator() && distanceToSqr(p) < cerca && Armas.vale(this, p)) {
                mejor = p;
                cerca = distanceToSqr(p);
            }
        return mejor;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        barra.setVisible(tipo() == DOCTOR);
        barra.setProgress(getHealth() / getMaxHealth());
        if (recarga > 0)
            recarga--;
        LivingEntity t = tickCount % 5 == 0 || getTarget() == null || !getTarget().isAlive() ? presa(l) : getTarget();
        setTarget(t);
        if (t == null) {
            esta(FUEGO, false);
            conElPecho(false);
            posarse();
            if (++solo > 1200)
                setHealth(getMaxHealth());
            return;
        }
        solo = 0;
        if (tipo() == DOCTOR)
            doctor(l, t);
        else
            ladron(l, t);
    }

    /** Se acerca a saltos con los propulsores y escupe fuego; de lejos dispara. */
    private void ladron(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        mirarA(t.getBoundingBox().getCenter(), 25);
        boolean ve = hasLineOfSight(t), fuego = d < 7 && ve && tickCount % 80 < 50;
        if (d > 14 || t.getY() - getY() > 3)
            volarA(t.position().add(0, 2.5, 0).add(position().subtract(t.position()).multiply(1, 0, 1).normalize().scale(5)), 0.34);
        else {
            posarse();
            if (!esta(VUELA))
                if (d > 4.5)
                    getNavigation().moveTo(t, 1.1);
                else
                    getNavigation().stop();
        }
        esta(FUEGO, fuego);
        if (fuego) {
            apuntar(4);
            if (tickCount % 2 == 0)
                Red.efecto(l, Red.LLAMA, this, t.getBoundingBox().getCenter(), 1, 0xFF8A2A);
            if (tickCount % 8 == 0) {
                Armas.sonar(this, HeroeRegistro.SON_LLAMA.get(), 0.8f, 0.8f);
                if (t.hurt(damageSources().mobAttack(this), 2.5f))
                    t.igniteForSeconds(2);
            }
        } else if (d > 8 && ve && recarga <= 0) {
            recarga = 40 + random.nextInt(20);
            dispararA(t, 5, 0.2f, 0.045);
        }
    }

    private void doctor(ServerLevel l, LivingEntity t) {
        int f = getHealth() > getMaxHealth() * 0.66f ? 0 : getHealth() > getMaxHealth() * 0.33f ? 1 : 2;
        if (f > fase()) {
            entityData.set(FASE, f);
            decir(l, f == 1 ? "¡Basta de juegos! ¡Probad mi Coloso en el aire!" : "¡Sobrecarga total! ¡Si caigo, os llevo conmigo!");
            Armas.sonar(this, HeroeRegistro.SON_VILLANO.get(), 2, f == 1 ? 1 : 0.8f);
            Red.efecto(l, Red.ONDA, this, position(), 9, luz());
            recarga = 30;
            conElPecho(false);
            que = 0;
        }
        if (f == 2 && tickCount % 7 == 0)
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY() + 2, getZ(), 10, 0.9, 1.2, 0.9, 0.4);
        hace++;
        Vec3 c = t.getBoundingBox().getCenter();
        double d = distanceTo(t);
        switch (que) {
            case 1 -> { // el unirrayo: gira despacio, así que se puede esquivar
                mirarA(c, f == 2 ? 2.6f : 1.8f);
                setDeltaMovement(getDeltaMovement().scale(0.6));
                if (hace == 1) {
                    conElPecho(true);
                    Armas.sonar(this, HeroeRegistro.SON_UNIRRAYO_CARGA.get(), 2, 0.8f);
                }
                if (hace == 24)
                    Armas.sonar(this, HeroeRegistro.SON_UNIRRAYO.get(), 2, 0.8f);
                if (hace >= 24)
                    Armas.chorro(l, this, 5, hace, false);
                if (hace > (f == 2 ? 90 : 65))
                    acabar(f);
            }
            case 2 -> { // los misiles
                mirarA(c, 20);
                flotar(t, f);
                if (hace % 3 == 0)
                    MisilEntity.lanzar(l, this, t, 6, salva++);
                if (hace > (f == 0 ? 18 : 30))
                    acabar(f);
            }
            case 3 -> { // sube y se deja caer encima
                if (hace == 1)
                    Armas.sonar(this, HeroeRegistro.SON_DESPEGUE.get(), 2, 0.7f);
                if (hace < 26)
                    volarA(t.position().add(0, 14, 0), 1.1);
                else {
                    esta(VUELA, false);
                    setNoGravity(false);
                    setDeltaMovement(getDeltaMovement().x * 0.5, -1.5, getDeltaMovement().z * 0.5);
                    if (onGround() || hace > 70) {
                        aterrizar(7, 9);
                        acabar(f);
                    }
                }
            }
            case 4 -> { // a puñetazos
                mirarA(c, 20);
                posarse();
                if (!esta(VUELA))
                    getNavigation().moveTo(t, 1.5);
                if (d < 4.2 && hace % 12 == 0) {
                    swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    doHurtTarget(t);
                }
                if (hace > 80)
                    acabar(f);
            }
            default -> {
                mirarA(c, 20);
                flotar(t, f);
                if (hasLineOfSight(t) && hace % (f == 2 ? 11 : 16) == 0)
                    dispararA(t, 7, f == 0 ? 0.3f : 0.7f, 0.03);
                if (recarga <= 0) {
                    que = 1 + turno++ % 4;
                    if (que == 4 && d > 22)
                        que = 3;
                    hace = 0;
                }
            }
        }
    }

    private void flotar(LivingEntity t, int f) {
        if (f == 0) {
            posarse();
            if (!esta(VUELA))
                if (distanceTo(t) > 9)
                    getNavigation().moveTo(t, 1);
                else
                    getNavigation().stop();
            return;
        }
        double a = tickCount * 0.025;
        volarA(t.position().add(Math.cos(a) * 11, 6, Math.sin(a) * 11), 0.55);
        esta(RAPIDO, false);
    }

    private void acabar(int f) {
        conElPecho(false);
        que = 0;
        hace = 0;
        recarga = f == 0 ? 80 : f == 1 ? 60 : 40;
    }

    public void decir(ServerLevel l, String que) {
        for (ServerPlayer p : l.players())
            if (distanceToSqr(p) < 80 * 80)
                p.sendSystemMessage(Component.literal("<Doctor Cortocircuito> ").withStyle(net.minecraft.ChatFormatting.GREEN).append(Component.literal(que).withStyle(net.minecraft.ChatFormatting.WHITE)));
    }

    // ------------------------------------------------------------------ los golpes

    @Override
    public boolean hurt(DamageSource s, float n) {
        if (!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (s.getEntity() instanceof VillanoEntity || s.is(DamageTypeTags.IS_FIRE)))
            return false;
        return super.hurt(s, n);
    }

    @Override
    public void die(DamageSource s) {
        super.die(s);
        if (!(level() instanceof ServerLevel l))
            return;
        l.sendParticles(ParticleTypes.EXPLOSION_EMITTER, getX(), getY() + 1, getZ(), 1, 0, 0, 0, 0);
        playSound(HeroeRegistro.SON_ROTO.get(), 2, tipo() == DOCTOR ? 0.7f : 1);
        if (tipo() == DOCTOR) {
            decir(l, "Esto... no... acaba... aquí...");
            for (ServerPlayer p : l.players())
                if (distanceToSqr(p) < 64 * 64)
                    Logros.dar(p, "doctor");
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel l, DamageSource s, boolean jugador) {
        super.dropCustomDeathLoot(l, s, jugador);
        if (tipo() == DOCTOR) {
            spawnAtLocation(new ItemStack(HeroeItems.NUCLEO_INESTABLE.get(), 2));
            spawnAtLocation(new ItemStack(HeroeItems.PLACA.get(), 8));
            spawnAtLocation(new ItemStack(Items.DIAMOND, 4));
        } else {
            spawnAtLocation(new ItemStack(Items.EMERALD, 2 + random.nextInt(4)));
            if (random.nextInt(3) == 0)
                spawnAtLocation(new ItemStack(HeroeItems.PLACA.get()));
        }
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Tipo", tipo());
        t.putInt("FaseD", fase());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        int tipo = t.getInt("Tipo");
        if (!t.contains("Traje"))
            preparar(tipo);
        super.readAdditionalSaveData(t);
        entityData.set(TIPO, tipo);
        entityData.set(FASE, t.getInt("FaseD"));
    }

    /** Para los que aparecen con /summon o con el huevo, sin nada más. */
    @Override
    public void onAddedToLevel() {
        super.onAddedToLevel();
        if (!level().isClientSide && traje().isEmpty())
            preparar(tipo());
    }

    public static boolean conTraje(@Nullable LivingEntity e) {
        return Puesto.listo(e) != null;
    }
}
