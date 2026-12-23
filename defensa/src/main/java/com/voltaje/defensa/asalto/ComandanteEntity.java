package com.voltaje.defensa.asalto;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.proyectil.BombaEntity;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** El Comandante, el jefe de las bases enemigas: ráfagas largas, granadas por encima de lo que te tape, y pide refuerzos por el aire. */
public class ComandanteEntity extends AsaltoEntity {

    private final ServerBossEvent barra = new ServerBossEvent(Component.translatable("entity.voltaje_defensa.comandante"),
            BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
    private int granada = 80, llamadas = 0;

    public ComandanteEntity(EntityType<? extends ComandanteEntity> type, Level level) {
        super(type, level);
        xpReward = 60;
    }

    public static AttributeSupplier.Builder atributos() {
        return AsaltoEntity.atributos()
                .add(Attributes.MAX_HEALTH, 180)
                .add(Attributes.ARMOR, 10)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
                .add(Attributes.MOVEMENT_SPEED, 0.3);
    }

    @Override
    protected float dano() {
        return 3.5f;
    }

    @Override
    protected double alcance() {
        return 26;
    }

    @Override
    protected int rafaga() {
        return 7;
    }

    @Override
    protected int descanso() {
        return 30;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        barra.setProgress(getHealth() / getMaxHealth());
        ServerLevel server = (ServerLevel) level();
        LivingEntity t = getTarget();
        if (t == null || !t.isAlive())
            return;
        if (--granada <= 0 && distanceToSqr(t) > 25 && distanceToSqr(t) < 34 * 34) {
            granada = 90 + random.nextInt(40);
            BombaEntity.lanzar(server, this, getEyePosition().add(0, 0.4, 0), t.position().add(t.getDeltaMovement().multiply(14, 0, 14)), 28);
            server.playSound(null, blockPosition(), DefensaRegistro.SON_BOMBA.get(), SoundSource.HOSTILE, 1.2f, 1.4f);
        }
        // al perder un tercio y dos tercios de la vida, llama a tres paracaidistas
        if (getHealth() < getMaxHealth() * (2 - llamadas) / 3f && llamadas < 2) {
            llamadas++;
            refuerzos(server, t.position());
        }
    }

    private void refuerzos(ServerLevel server, Vec3 donde) {
        server.playSound(null, blockPosition(), DefensaRegistro.SON_CUERNO.get(), SoundSource.HOSTILE, 3f, 1.3f);
        Danos.particulas(server, ParticleTypes.FIREWORK, getEyePosition().add(0, 1, 0), 40, 0.1, 0.25);
        for (int i = 0; i < 3; i++) {
            AsaltoEntity a = DefensaRegistro.ASALTO.get().create(server);
            if (a == null)
                return;
            double x = donde.x + random.nextGaussian() * 5, z = donde.z + random.nextGaussian() * 5;
            a.moveTo(x, Math.max(getY(), server.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z)) + 20 + i * 3, z, random.nextFloat() * 360, 0);
            a.setPersistenceRequired();
            if (casa() != null)
                a.guardar(casa());
            if (server.addFreshEntity(a))
                a.abrirParacaidas();
        }
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Llamadas", llamadas);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        llamadas = tag.getInt("Llamadas");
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
    public float getVoicePitch() {
        return 0.55f;
    }
}
