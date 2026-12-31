package com.voltaje.cromo.ciudad;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.arma.BalaEntity;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.gente.Cromado;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** La policía de la ciudad: el de la patrulla, el guardia de una sede y el antidisturbios. A quien no ha hecho nada no le hacen caso. */
public class AgenteEntity extends Cromado implements RangedAttackMob {

    public static final int PATRULLA = 0, GUARDIA = 1, ANTIDISTURBIOS = 2;
    private static final EntityDataAccessor<Integer> CLASE = SynchedEntityData.defineId(AgenteEntity.class, EntityDataSerializers.INT);
    @Nullable
    private BlockPos casa;
    /** Los ticks que lleva sin nadie a quien perseguir. */
    private int ocioso = 0;

    public AgenteEntity(EntityType<? extends AgenteEntity> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CLASE, 0);
    }

    public int clase() {
        return entityData.get(CLASE);
    }

    public AgenteEntity de(int clase) {
        entityData.set(CLASE, Mth.clamp(clase, 0, 2));
        return this;
    }

    @Override
    public String piel() {
        return clase() == ANTIDISTURBIOS ? "antidisturbios" : clase() == GUARDIA ? "guardia" : "agente";
    }

    @Override
    protected Component getTypeName() {
        return Component.literal(clase() == ANTIDISTURBIOS ? "Antidisturbios" : clase() == GUARDIA ? "Guardia de seguridad" : "Agente");
    }

    /** A quién persiguen: a los que tienen estrellas. Los guardias, solo si están cerca. */
    private boolean culpable(LivingEntity x) {
        return Busqueda.estrellas(x) > 0 && (clase() != GUARDIA || casa == null || x.distanceToSqr(casa.getCenter()) < 40 * 40);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.05, 24, 38, 18) {
            @Override
            public boolean canUse() {
                return clase() != ANTIDISTURBIOS && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override
            public boolean canUse() {
                return clase() == ANTIDISTURBIOS && super.canUse();
            }
        });
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::culpable));
    }

    @Override
    protected void equipar(Cuerpo c) {
        if (clase() == ANTIDISTURBIOS) {
            lleva(c, Hueco.BRAZOS, Implante.BRAZOS_GORILA, Calidad.RARO, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.RARO, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.COMUN);
            getAttribute(Attributes.MAX_HEALTH).setBaseValue(60);
            getAttribute(Attributes.ARMOR).setBaseValue(12);
            getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(0.6);
            setHealth(60);
            return;
        }
        lleva(c, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.COMUN);
        setItemSlot(EquipmentSlot.MAINHAND, CromoItems.pistolaLlena());
        setDropChance(EquipmentSlot.MAINHAND, 0.04f);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (casa == null && isPersistenceRequired())
            casa = blockPosition();
        if (casa != null && tickCount % 10 == 0)
            restrictTo(casa, getTarget() != null ? 40 : 3);
        if (tickCount % 20 == 0) {
            // si le han perdonado, deja de perseguirlo
            if (getTarget() instanceof ServerPlayer p && Ciudad.es(level()) && Busqueda.estrellas(p) == 0 && getLastHurtByMob() != p)
                setTarget(null);
            ocioso = getTarget() == null ? ocioso + 20 : 0;
            if (!isPersistenceRequired() && (ocioso > 900 || level().getNearestPlayer(this, 100) == null))
                discard();
        }
    }

    @Override
    public void performRangedAttack(LivingEntity x, float fuerza) {
        BalaEntity.disparar(this, x, 3.5f);
    }

    @Override
    public boolean isAlliedTo(Entity x) {
        return x instanceof AgenteEntity || x instanceof CiudadanoEntity || super.isAlliedTo(x);
    }

    /** Pegarle a uno ya es un delito. */
    @Override
    public boolean hurt(DamageSource por, float n) {
        boolean si = super.hurt(por, n);
        if (si && por.getEntity() instanceof ServerPlayer p && Ficha.de(p).buscado == 0)
            Busqueda.delito(p, 2, "Atacar a la policía");
        return si;
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel server, DamageSource por, boolean porJugador) {
        super.dropCustomDeathLoot(server, por, porJugador);
        soltarImplante(0.06f);
        if (porJugador)
            spawnAtLocation(CiudadItems.CREDITO.asStack(2 + random.nextInt(4)));
    }

    @Override
    public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Clase", clase());
        if (casa != null)
            t.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        de(t.getInt("Clase"));
        if (t.contains("Casa"))
            casa = BlockPos.of(t.getLong("Casa"));
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
