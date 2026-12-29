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
import net.minecraft.world.level.Level;

/** El jefe de una banda, en su guarida. Con cromo legendario y un segundo corazón: hay que matarlo dos veces. */
public class JefeBandaEntity extends PandilleroEntity {

    private boolean pidio = false;

    public JefeBandaEntity(EntityType<? extends JefeBandaEntity> type, Level level) {
        super(type, level);
        xpReward = 150;
        conBarra(BossEvent.BossBarColor.BLUE);
    }

    @Override
    public String piel() {
        return getBanda() == OXIDADOS ? "jefe_oxidado" : "jefe_neon";
    }

    @Override
    protected void equipar(Cuerpo c) {
        de(getBanda() == OXIDADOS ? OXIDADOS : NEONES, CROMO);
        boolean oxido = getBanda() == OXIDADOS;
        if (!hasCustomName())
            setCustomName(Component.literal(oxido ? "Rey Óxido" : "Dama Neón").withStyle(oxido ? ChatFormatting.GOLD : ChatFormatting.AQUA));
        lleva(c, Hueco.CORAZON, Implante.SEGUNDO_CORAZON, Calidad.RARO, Hueco.PIEL_DENTRO, Implante.PIEL_BLINDADA, Calidad.RARO, Hueco.COLUMNA, Implante.COLUMNA_BATERIA, Calidad.LEGENDARIO,
                Hueco.PIERNAS, Implante.PIERNAS_TITANIO, Calidad.LEGENDARIO, Hueco.OJO_DERECHO, Implante.OJO_TACTICO, Calidad.LEGENDARIO, Hueco.ANTEBRAZO, Implante.LANZAMISILES, Calidad.RARO,
                Hueco.BRAZOS, oxido ? Implante.BRAZOS_GORILA : Implante.CUCHILLAS_MANTIS, Calidad.RARO,
                Hueco.CEREBRO, oxido ? Implante.BERSERKER : Implante.ACELERADOR, oxido ? Calidad.RARO : Calidad.COMUN);
    }

    @Override
    protected int paseo() {
        return 3;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (barra != null)
            barra.setColor(getBanda() == OXIDADOS ? BossEvent.BossBarColor.YELLOW : BossEvent.BossBarColor.BLUE);
    }

    @Override
    protected void pelear(ServerLevel server, Cuerpo c, LivingEntity x) {
        super.pelear(server, c, x);
        // a media vida llama a los suyos
        if (pidio || getHealth() > getMaxHealth() / 2)
            return;
        pidio = true;
        decir(getBanda() == OXIDADOS ? "¡A mí, chatarreros! ¡Desguazadlo!" : "Neones. Apagadle la luz.");
        playSound(CromoRegistro.SON_FURIA.get(), 1.5f, 1.1f);
        for (int i = 0; i < 3; i++) {
            PandilleroEntity p = CromoRegistro.PANDILLERO.get().create(server);
            if (p == null)
                continue;
            double a = i * 2.1 + random.nextDouble();
            p.moveTo(getX() + Math.cos(a) * 1.6, getY() + 0.1, getZ() + Math.sin(a) * 1.6, getYRot(), 0);
            if (!server.noCollision(p))
                p.moveTo(position());
            p.de(getBanda(), i);
            p.setTarget(x);
            server.addFreshEntity(p);
            server.sendParticles(ParticleTypes.POOF, p.getX(), p.getY() + 1, p.getZ(), 10, 0.3, 0.6, 0.3, 0.02);
        }
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel server, DamageSource source, boolean porJugador) {
        soltarImplante(1);
        soltarImplante(1);
        spawnAtLocation(CromoItems.PLACA_CROMO.asStack(6 + random.nextInt(6)));
        spawnAtLocation(CromoItems.FIRMWARE_RARO.asStack(2));
        spawnAtLocation(CromoItems.KATANA.asStack());
        if (random.nextInt(3) == 0)
            spawnAtLocation(CromoItems.FIRMWARE_LEGENDARIO.asStack());
        if (source.getEntity() instanceof LivingEntity quien)
            LogrosCromo.dar(quien, "jefe_banda");
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Pidio", pidio);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        pidio = tag.getBoolean("Pidio");
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return false;
    }
}
