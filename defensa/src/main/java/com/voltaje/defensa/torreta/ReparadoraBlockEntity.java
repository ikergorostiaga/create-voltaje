package com.voltaje.defensa.torreta;

import java.util.Comparator;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Torreta reparadora: no ataca. Cura a su dueño y a los suyos, y va quitando las grietas de los muros blindados. */
public class ReparadoraBlockEntity extends TorretaBase {

    private static final int TODO = 0, MUROS = 1, CURAR = 2;
    /** Bloques que revisa por tick buscando grietas (da la vuelta entera en medio segundo). */
    private static final int POR_TICK = 1500;

    private int cursor = 0;
    /** El muro que está arreglando. */
    @Nullable
    private BlockPos muro;

    public ReparadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 60_000, 0);
    }

    @Override
    protected String nombre() {
        return "Torreta reparadora";
    }

    @Override
    protected int radioBase() {
        return 12;
    }

    @Override
    protected int cadencia() {
        return 20;
    }

    @Override
    protected int fePorDisparo() {
        return 500;
    }

    /** Aquí es la vida que cura cada vez. */
    @Override
    protected float danoBase() {
        return 2;
    }

    @Override
    protected int cuantosModos() {
        return 3;
    }

    @Override
    protected String textoModo() {
        return getModo() == MUROS ? "Solo repara muros" : getModo() == CURAR ? "Solo cura" : "Repara muros y cura";
    }

    @Override
    protected int estadoListo() {
        return muro != null || getObjetivo() != null ? REPARANDO : TODO_BIEN;
    }

    /** No busca enemigos. */
    @Override
    protected void buscar() {
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
    }

    private static boolean agrietado(ServerLevel level, BlockPos p) {
        if (!level.isLoaded(p))
            return false;
        BlockState st = level.getBlockState(p);
        return st.getBlock() instanceof MuroBlindadoBlock && st.getValue(MuroBlindadoBlock.GRIETAS) > 0;
    }

    private void buscarMuro(ServerLevel level) {
        if (muro != null && agrietado(level, muro))
            return;
        BlockPos antes = muro;
        muro = null;
        int r = radio(), n = 2 * r + 1, total = n * n * n;
        for (int i = 0; i < POR_TICK && muro == null; i++) {
            cursor = (cursor + 1) % total;
            BlockPos p = worldPosition.offset(cursor % n - r, cursor / n % n - r, cursor / (n * n) - r);
            if (agrietado(level, p))
                muro = p;
        }
        if (antes != muro)
            sendData();
    }

    private boolean deLosNuestros(LivingEntity e) {
        UUID jefe = getDueno();
        if (e instanceof Player p) {
            if (p.isCreative() || p.isSpectator())
                return false;
            Player d = jefe == null || level == null ? null : level.getPlayerByUUID(jefe);
            return jefe == null || p.getUUID().equals(jefe) || d != null && d.isAlliedTo(p);
        }
        if (e instanceof OwnableEntity m && m.getOwnerUUID() != null)
            return jefe == null || jefe.equals(m.getOwnerUUID());
        return e instanceof IronGolem;
    }

    @Nullable
    private LivingEntity herido(ServerLevel level) {
        double r = radio();
        return level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r),
                e -> e.isAlive() && e.getHealth() < e.getMaxHealth() - 0.4f && deLosNuestros(e) && e.distanceToSqr(pivote()) <= r * r && seVe(e))
                .stream().min(Comparator.comparingDouble(e -> e.getHealth() / e.getMaxHealth())).orElse(null);
    }

    @Override
    protected void trabajar(ServerLevel server) {
        if (espera > 0)
            espera--;
        if (!estaEncendida() || saboteada() || !tieneEnergia(fePorDisparo())) {
            trabajando = false;
            return;
        }
        if (getModo() == CURAR)
            muro = null;
        else
            buscarMuro(server);
        if (espera > 0)
            return;
        LivingEntity e = getModo() == MUROS ? null : herido(server);
        cambiarObjetivo(e == null ? -1 : e.getId());
        trabajando = e != null || muro != null;
        if (!trabajando)
            return;
        gastar(fePorDisparo());
        espera = cadencia();
        // primero las personas
        if (e != null) {
            e.heal(dano());
            server.sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + e.getBbHeight() + 0.2, e.getZ(), 2, 0.3, 0.1, 0.3, 0);
        } else {
            BlockState st = server.getBlockState(muro);
            server.setBlock(muro, st.setValue(MuroBlindadoBlock.GRIETAS, st.getValue(MuroBlindadoBlock.GRIETAS) - 1), Block.UPDATE_ALL);
            Vec3 c = muro.getCenter();
            server.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.x, c.y, c.z, 8, 0.5, 0.5, 0.5, 0);
            server.sendParticles(ParticleTypes.WAX_OFF, c.x, c.y, c.z, 6, 0.5, 0.5, 0.5, 0.5);
        }
        server.playSound(null, worldPosition, DefensaRegistro.SON_REPARA.get(), SoundSource.BLOCKS, 0.5f, 0.95f + server.random.nextFloat() * 0.1f);
        avisarDisparo(server);
        setChanged();
    }

    @Override
    @Nullable
    public Vec3 puntoObjetivo(float pt) {
        Vec3 p = super.puntoObjetivo(pt);
        return p != null ? p : muro != null ? muro.getCenter() : null;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket && muro != null)
            tag.putLong("Muro", muro.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket)
            muro = tag.contains("Muro") ? BlockPos.of(tag.getLong("Muro")) : null;
    }
}
