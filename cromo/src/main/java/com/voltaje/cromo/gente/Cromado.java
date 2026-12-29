package com.voltaje.cromo.gente;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.cuerpo.Armas;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cerebro;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un enemigo con implantes de verdad: los mismos que se pone un jugador, y pelea con ellos. */
public abstract class Cromado extends Monster {

    private static final EntityDataAccessor<Integer> PIEL = SynchedEntityData.defineId(Cromado.class, EntityDataSerializers.INT);

    /** La barra de arriba, si es un jefe. */
    @Nullable
    protected ServerBossEvent barra;
    private boolean equipado = false;
    /** Los ticks hasta su próximo ataque especial, y si va por el aire para caer de puños. */
    protected int espera = 40;
    private int cayendo = 0;

    protected Cromado(EntityType<? extends Cromado> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder atributos(double vida, double velocidad, double dano) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, vida).add(Attributes.MOVEMENT_SPEED, velocidad).add(Attributes.ATTACK_DAMAGE, dano).add(Attributes.FOLLOW_RANGE, 36)
                .add(Attributes.STEP_HEIGHT, 1).add(Attributes.SAFE_FALL_DISTANCE, 24).add(Attributes.ATTACK_KNOCKBACK, 0.3);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(PIEL, 0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    /** Cuál de sus caras le ha tocado. */
    public int getPiel() {
        return entityData.get(PIEL);
    }

    protected void setPiel(int n) {
        entityData.set(PIEL, n);
    }

    /** El nombre de su textura, sin la ruta. */
    public abstract String piel();

    /** Se pone el cromo y las armas la primera vez que se mueve. */
    protected abstract void equipar(Cuerpo c);

    protected static void lleva(Cuerpo c, Object... huecos) {
        for (int i = 0; i < huecos.length; i += 3)
            c.poner((Hueco) huecos[i], new Cuerpo.Puesto((Implante) huecos[i + 1], (Calidad) huecos[i + 2]));
    }

    protected void conBarra(BossEvent.BossBarColor color) {
        barra = new ServerBossEvent(getDisplayName(), color, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        Cuerpo c = Cuerpo.de(this);
        if (!equipado) {
            equipado = true;
            equipar(c);
            CuerpoEventos.repasar(this, c);
            if (barra != null)
                barra.setName(getDisplayName());
        }
        // su batería no se acaba
        if (tickCount % 20 == 0)
            c.ponerEnergia(c.capacidad());
        if (barra != null)
            barra.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
        LivingEntity x = getTarget();
        if (x != null && x.isAlive() && level() instanceof ServerLevel server && c.frito <= 0)
            pelear(server, c, x);
    }

    /** Lo que hace además de perseguirte y pegarte: cada arma tiene su truco. */
    protected void pelear(ServerLevel server, Cuerpo c, LivingEntity x) {
        if (cayendo > 0) {
            cayendo--;
            if (onGround() && cayendo < 36) {
                cayendo = 0;
                setShiftKeyDown(true);
                c.cansado = 0;
                Armas.especial(this, -1);
                setShiftKeyDown(false);
            }
            return;
        }
        double d = distanceTo(x);
        boolean ve = hasLineOfSight(x);
        float vida = getHealth() / getMaxHealth();
        if (vida < 0.7f && d < 20 && ve && Cerebro.acelerar(this))
            return;
        if (vida < 0.45f && Cerebro.enfurecer(this))
            return;
        if (vida < 0.55f && CuerpoEventos.camuflar(this))
            return;
        if (--espera > 0 || !ve)
            return;
        mirar(x);
        espera = 30 + random.nextInt(40);
        if (d > 7 && Armas.misiles(this))
            return;
        if (d < 18 && c.puesto(Implante.CUBIERTA_HACKEO) != null && random.nextInt(3) == 0 && Cerebro.hackear(this))
            return;
        Cuerpo.Puesto a = Armas.arma(this);
        if (a == null)
            return;
        switch (a.implante) {
            case CUCHILLAS_MANTIS -> {
                if (d > 3.5 && d < 13 && onGround()) {
                    saltar(x, 0.42);
                    Armas.especial(this, -1);
                } else
                    espera = 8;
            }
            case BRAZOS_GORILA -> {
                if (d < 4 && onGround()) {
                    setShiftKeyDown(true);
                    Armas.especial(this, -1);
                    setShiftKeyDown(false);
                } else if (d < 15 && onGround()) {
                    saltar(x, 0.8);
                    cayendo = 40;
                } else
                    espera = 8;
            }
            case LATIGO_ENERGIA -> {
                if (d < a.valor(1) + 0.5) {
                    Armas.alAire(this);
                    espera = 14 + random.nextInt(12);
                } else if (d < a.valor(2) - 1)
                    Armas.especial(this, -1);
                else
                    espera = 8;
            }
            default -> {
            }
        }
    }

    /** Los ataques especiales van hacia donde mira: que mire bien. */
    private void mirar(LivingEntity x) {
        Vec3 v = x.getBoundingBox().getCenter().subtract(getEyePosition());
        setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
        setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        setYHeadRot(getYRot());
        setYBodyRot(getYRot());
    }

    /** Un salto que cae encima de él: en el aire se pierde un 9 % de la velocidad en cada tick. */
    private void saltar(LivingEntity x, double alto) {
        Vec3 v = x.position().subtract(position());
        double t = alto * 2 / 0.08, f = (1 - Math.pow(0.91, t)) / 0.09;
        setDeltaMovement(v.x / f, alto + Mth.clamp(v.y * 0.07, 0, 0.5), v.z / f);
        hasImpulse = true;
        playSound(com.voltaje.cromo.CromoRegistro.SON_SUPERSALTO.get(), 0.7f, 1.2f);
    }

    @Override
    public boolean doHurtTarget(Entity x) {
        boolean si = super.doHurtTarget(x);
        if (si && level() instanceof ServerLevel server)
            Armas.golpeDeMonstruo(server, this, x);
        return si;
    }

    /** Lo dice en el chat a los que estén cerca. */
    protected void decir(String texto) {
        if (level() instanceof ServerLevel server)
            for (ServerPlayer p : server.players())
                if (p.distanceToSqr(this) < 28 * 28)
                    p.sendSystemMessage(Component.literal("<").append(getDisplayName()).append("> " + texto));
    }

    // ------------------------------------------------------------------ lo que suelta

    /** Uno de los implantes que lleva: a veces, arrancarlo le baja la calidad. */
    protected void soltarImplante(float probabilidad) {
        Cuerpo c = Cuerpo.si(this);
        if (c == null || random.nextFloat() > probabilidad || c.puestos().isEmpty())
            return;
        var l = new java.util.ArrayList<>(c.puestos().values());
        Cuerpo.Puesto p = l.get(random.nextInt(l.size()));
        Calidad q = p.calidad == Calidad.COMUN || random.nextFloat() < 0.35f ? p.calidad : Calidad.de(p.calidad.ordinal() - 1);
        spawnAtLocation(ImplanteItem.con(p.implante, q));
    }

    // ------------------------------------------------------------------ la barra y lo de siempre

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        if (barra != null)
            barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        if (barra != null)
            barra.removePlayer(p);
    }

    @Override
    public void setCustomName(@Nullable Component nombre) {
        super.setCustomName(nombre);
        if (barra != null)
            barra.setName(getDisplayName());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Piel", getPiel());
        tag.putBoolean("Equipado", equipado);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setPiel(tag.getInt("Piel"));
        equipado = tag.getBoolean("Equipado");
        if (barra != null)
            barra.setName(getDisplayName());
    }

    /** A la luz del día no les pasa nada, y salen aunque haya luz: son gente. */
    @Override
    public float getWalkTargetValue(net.minecraft.core.BlockPos pos, net.minecraft.world.level.LevelReader level) {
        return 0;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.PLAYER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.PLAYER_DEATH;
    }
}
