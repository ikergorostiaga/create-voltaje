package com.voltaje.defensa.torreta;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Torreta ametralladora: muchos disparos flojos y seguidos. Cada caja de balas da para 10 disparos. */
public class AmetralladoraBlockEntity extends TorretaBase {

    public static final int POR_CAJA = 10;
    private int cargador = 0;

    public AmetralladoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 40_000, 1);
    }

    @Override
    protected String nombre() {
        return "Torreta ametralladora";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.BALAS.get());
    }

    @Override
    protected int radioBase() {
        return 20;
    }

    @Override
    protected int cadencia() {
        return 4;
    }

    @Override
    protected int fePorDisparo() {
        return 40;
    }

    @Override
    protected float danoBase() {
        return 3;
    }

    @Override
    public int disparos() {
        return cargador + enHueco() * POR_CAJA;
    }

    @Override
    protected void gastarMunicion() {
        if (cargador <= 0 && enHueco() > 0) {
            quitarDelHueco();
            cargador = POR_CAJA;
        }
        if (cargador > 0)
            cargador--;
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Danos.golpear(level, e, dano(), getDueno());
        Vec3 c = e.getBoundingBox().getCenter(), b = boca(e);
        level.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 3, 0.15, 0.2, 0.15, 0.1);
        level.sendParticles(ParticleTypes.SMOKE, b.x, b.y, b.z, 1, 0.02, 0.02, 0.02, 0.01);
        level.playSound(null, worldPosition, DefensaRegistro.SON_BALA.get(), SoundSource.BLOCKS, 0.6f, 0.95f + level.random.nextFloat() * 0.1f);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Cargador", cargador);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cargador = tag.getInt("Cargador");
    }
}
