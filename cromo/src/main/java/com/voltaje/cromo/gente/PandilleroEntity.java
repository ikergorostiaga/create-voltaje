package com.voltaje.cromo.gente;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.arma.BalaEntity;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Uno de una banda: los Neones, los Oxidados, o el portero de la clínica (que solo pelea si le pegas a él o al cirujano). Puede llevar una
 * katana, una pistola inteligente o los brazos cromados. Las dos bandas se odian.
 */
public class PandilleroEntity extends Cromado implements RangedAttackMob {

    public static final int NEONES = 0, OXIDADOS = 1, PORTERO = 2;
    public static final int KATANA = 0, PISTOLA = 1, CROMO = 2;
    public static final String[] BANDAS = { "los Neones", "los Oxidados", "la clínica" };

    private static final EntityDataAccessor<Integer> BANDA = SynchedEntityData.defineId(PandilleroEntity.class, EntityDataSerializers.INT);
    private int clase = -1;

    /** Los de una guarida, y el portero, no se alejan de su sitio (salvo que vayan a por alguien). */
    @Nullable
    private BlockPos casa;

    public PandilleroEntity(EntityType<? extends PandilleroEntity> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(BANDA, 0);
    }

    public int getBanda() {
        return entityData.get(BANDA);
    }

    public PandilleroEntity de(int banda, int clase) {
        entityData.set(BANDA, banda);
        this.clase = clase;
        return this;
    }

    @Override
    public String piel() {
        return getBanda() == PORTERO ? "portero" : (getBanda() == OXIDADOS ? "oxidado_" : "neon_") + Math.floorMod(getPiel(), 3);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new RangedAttackGoal(this, 1.05, 22, 34, 18) {
            @Override
            public boolean canUse() {
                return clase == PISTOLA && super.canUse();
            }
        });
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true) {
            @Override
            public boolean canUse() {
                return clase != PISTOLA && super.canUse();
            }
        });
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.9));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, x -> getBanda() != PORTERO && enemigo(x)));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 20, true, false,
                x -> getBanda() != PORTERO && (x instanceof PandilleroEntity p && p.getBanda() == 1 - getBanda() || x instanceof CiberpsicopataEntity)));
    }

    @Override
    protected void equipar(Cuerpo c) {
        setPiel(random.nextInt(3));
        if (clase < 0)
            clase = random.nextInt(3);
        // algo de metal llevan todos
        switch (random.nextInt(3)) {
            case 0 -> lleva(c, Hueco.OJO_DERECHO, Implante.OJO_NOCTURNO, Calidad.COMUN);
            case 1 -> lleva(c, Hueco.PIERNAS, Implante.PIERNAS_RESORTE, Calidad.COMUN);
            default -> lleva(c, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.COMUN);
        }
        if (getBanda() == PORTERO) {
            clase = CROMO;
            lleva(c, Hueco.BRAZOS, Implante.BRAZOS_GORILA, Calidad.RARO, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.LEGENDARIO, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO);
            return;
        }
        switch (clase) {
            case KATANA -> setItemSlot(EquipmentSlot.MAINHAND, CromoItems.KATANA.asStack());
            case PISTOLA -> setItemSlot(EquipmentSlot.MAINHAND, CromoItems.pistolaLlena());
            default -> lleva(c, Hueco.BRAZOS, new Implante[] { Implante.CUCHILLAS_MANTIS, Implante.BRAZOS_GORILA, Implante.LATIGO_ENERGIA }[random.nextInt(3)], Calidad.COMUN);
        }
        setDropChance(EquipmentSlot.MAINHAND, 0.06f);
    }

    /** Los de un encargo o una emboscada van a por quien sea. */
    public void provocado() {
        getPersistentData().putBoolean("VoltajeProvocado", true);
    }

    /** En la ciudad no buscan pelea con cualquiera: solo con los que se han portado mal con su banda. */
    private boolean enemigo(LivingEntity x) {
        return !com.voltaje.cromo.ciudad.Ciudad.es(level()) || getPersistentData().getBoolean("VoltajeProvocado")
                || getBanda() < PORTERO && x instanceof Player p && com.voltaje.cromo.ciudad.Ficha.de(p).fama[getBanda()] <= -15;
    }

    /** Cuánto se aleja de su sitio cuando no pasa nada. */
    protected int paseo() {
        return getBanda() == PORTERO ? 2 : 9;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (casa == null && isPersistenceRequired())
            casa = blockPosition();
        if (casa != null && tickCount % 10 == 0)
            restrictTo(casa, getTarget() != null ? 48 : paseo());
    }

    @Override
    public void performRangedAttack(LivingEntity x, float fuerza) {
        BalaEntity.disparar(this, x, 4);
    }

    /** Entre los de la misma banda no se pegan. */
    @Override
    public boolean isAlliedTo(Entity x) {
        return x instanceof PandilleroEntity p && p.getBanda() == getBanda() || getBanda() == PORTERO && x instanceof CirujanoEntity || super.isAlliedTo(x);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel server, DamageSource source, boolean porJugador) {
        super.dropCustomDeathLoot(server, source, porJugador);
        soltarImplante(0.12f);
        if (random.nextInt(3) == 0)
            spawnAtLocation(CromoItems.PLACA_CROMO.asStack());
        if (random.nextInt(6) == 0)
            spawnAtLocation(CromoItems.CHIP_NEURAL.asStack());
        if (random.nextInt(10) == 0)
            spawnAtLocation(CromoItems.CONTACTO.asStack());
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Banda", getBanda());
        tag.putInt("Clase", clase);
        if (casa != null)
            tag.putLong("Casa", casa.asLong());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(BANDA, Math.clamp(tag.getInt("Banda"), 0, 2));
        clase = tag.contains("Clase") ? tag.getInt("Clase") : -1;
        if (tag.contains("Casa"))
            casa = BlockPos.of(tag.getLong("Casa"));
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return d > 80 * 80 && !isPersistenceRequired();
    }
}
