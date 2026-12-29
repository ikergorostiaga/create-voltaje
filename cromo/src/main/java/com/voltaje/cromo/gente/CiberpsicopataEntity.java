package com.voltaje.cromo.gente;

import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Alguien que se pasó con el cromo. Hay tres: el de las cuchillas, el de los puños y el del látigo, y sueltan lo que llevan. */
public class CiberpsicopataEntity extends Cromado {

    private static final String[] ALIAS = { "Ceniza", "Doble Cero", "Mordisco", "La Aguja", "Sin Rostro", "Chatarra", "Mudo", "Tijeras", "El Último Byte", "Cortocircuito", "Santa Bala", "Rata Blanca" };
    private static final String[] VOCES = { "¡Callaos! ¡Callaos todos!", "No soy yo. Son las manos.", "¿Tú también las oyes?", "Me falta una pieza. La tuya me vale.", "Ya no me duele nada. NADA.", "Error. Error. Error.",
            "Antes tenía nombre.", "¡Quítamelo! ¡QUÍTAMELO!", "Hueles a carne." };
    private int callado = 0;

    public CiberpsicopataEntity(EntityType<? extends CiberpsicopataEntity> type, Level level) {
        super(type, level);
        xpReward = 60;
        conBarra(BossEvent.BossBarColor.PINK);
        // -1: aún no ha elegido
        setPiel(-1);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1, true));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 20, true, false, x -> x instanceof AbstractVillager || x instanceof IronGolem || x instanceof PandilleroEntity));
    }

    @Override
    public String piel() {
        return "ciberpsicopata_" + Math.max(0, getPiel());
    }

    @Override
    protected void equipar(Cuerpo c) {
        if (getPiel() < 0)
            setPiel(random.nextInt(3));
        if (!hasCustomName())
            setCustomName(Component.literal(ALIAS[random.nextInt(ALIAS.length)]).withStyle(ChatFormatting.LIGHT_PURPLE));
        lleva(c, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.RARO, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.COMUN, Hueco.COLUMNA, Implante.COLUMNA_BATERIA, Calidad.RARO,
                Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.COMUN);
        switch (getPiel()) {
            case 0 -> lleva(c, Hueco.BRAZOS, Implante.CUCHILLAS_MANTIS, Calidad.RARO, Hueco.CEREBRO, Implante.ACELERADOR, Calidad.COMUN, Hueco.PIEL_FUERA, Implante.CAMUFLAJE, Calidad.COMUN);
            case 1 -> lleva(c, Hueco.BRAZOS, Implante.BRAZOS_GORILA, Calidad.RARO, Hueco.CEREBRO, Implante.BERSERKER, Calidad.RARO, Hueco.ANTEBRAZO, Implante.LANZAMISILES, Calidad.COMUN);
            default -> lleva(c, Hueco.BRAZOS, Implante.LATIGO_ENERGIA, Calidad.RARO, Hueco.CEREBRO, Implante.CUBIERTA_HACKEO, Calidad.COMUN, Hueco.ANTEBRAZO, Implante.LANZAMISILES, Calidad.COMUN);
        }
    }

    @Override
    protected void pelear(ServerLevel server, Cuerpo c, LivingEntity x) {
        super.pelear(server, c, x);
        if (--callado <= 0) {
            callado = 200 + random.nextInt(200);
            decir(VOCES[random.nextInt(VOCES.length)]);
            playSound(CromoRegistro.SON_GLITCH.get(), 1, 0.8f);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        // le saltan chispas de la cabeza
        if (level().isClientSide && random.nextInt(9) == 0)
            level().addParticle(ParticleTypes.ELECTRIC_SPARK, getRandomX(0.4), getEyeY() + 0.1, getRandomZ(0.4), 0, 0.1, 0);
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel server, DamageSource source, boolean porJugador) {
        super.dropCustomDeathLoot(server, source, porJugador);
        soltarImplante(1);
        soltarImplante(0.4f);
        spawnAtLocation(CromoItems.PLACA_CROMO.asStack(2 + random.nextInt(4)));
        spawnAtLocation(CromoItems.CHIP_NEURAL.asStack(1 + random.nextInt(2)));
        if (random.nextFloat() < 0.4f)
            spawnAtLocation(CromoItems.FIRMWARE_RARO.asStack());
        if (random.nextFloat() < 0.08f)
            spawnAtLocation(CromoItems.FIRMWARE_LEGENDARIO.asStack());
        if (source.getEntity() instanceof LivingEntity quien)
            LogrosCromo.dar(quien, "psicopata");
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        // al invocarlo sin decir cuál, que elija
        if (!tag.contains("Piel"))
            setPiel(-1);
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return d > 96 * 96 && !isPersistenceRequired();
    }
}
