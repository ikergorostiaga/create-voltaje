package com.voltaje.defensa.torreta;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Torreta francotiradora: un disparo cada 5 segundos, pero desde muy lejos y siempre al más fuerte. Atraviesa la armadura. */
public class FrancotiradoraBlockEntity extends TorretaBase {

    public FrancotiradoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 1);
    }

    @Override
    protected String nombre() {
        return "Torreta francotiradora";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.BALA_PERFORANTE.get());
    }

    @Override
    protected int radioBase() {
        return 80;
    }

    @Override
    protected int cadencia() {
        return 100;
    }

    @Override
    protected int fePorDisparo() {
        return 2_000;
    }

    @Override
    protected float danoBase() {
        return 40;
    }

    @Override
    public int disparos() {
        return enHueco();
    }

    @Override
    protected void gastarMunicion() {
        quitarDelHueco();
    }

    /** Primero el que más vida tiene; a igual vida, el más cercano. */
    @Override
    protected double preferencia(LivingEntity e) {
        return super.preferencia(e) - e.getHealth() * 100_000.0;
    }

    /** Mientras recarga va mirando si ha llegado alguien más fuerte. */
    @Override
    protected boolean cambiaDeObjetivo() {
        return espera > 25;
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Vec3 c = e.getBoundingBox().getCenter(), b = boca(e);
        Danos.perforar(level, e, dano(), getDueno());
        Danos.particulas(level, ParticleTypes.CRIT, c, 16, 0.25, 0.4);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, b.x, b.y, b.z, 6, 0.05, 0.05, 0.05, 0.03);
        level.playSound(null, worldPosition, DefensaRegistro.SON_FRANCO.get(), SoundSource.BLOCKS, 3f, 0.95f + level.random.nextFloat() * 0.1f);
    }
}
