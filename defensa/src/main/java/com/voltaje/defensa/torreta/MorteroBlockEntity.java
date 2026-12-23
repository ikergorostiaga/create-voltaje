package com.voltaje.defensa.torreta;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.proyectil.ProyectilMorteroEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Mortero: dispara por encima de los muros a los enemigos lejanos. Necesita ver el cielo y no alcanza a los que están pegados. */
public class MorteroBlockEntity extends TorretaBase {

    /** Más cerca que esto no puede disparar. */
    public static final int MINIMO = 6;

    public MorteroBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 80_000, 1);
    }

    @Override
    protected String nombre() {
        return "Mortero";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.PROYECTIL_MORTERO.get());
    }

    @Override
    protected int radioBase() {
        return 40;
    }

    @Override
    protected int cadencia() {
        return 60;
    }

    @Override
    protected int fePorDisparo() {
        return 500;
    }

    @Override
    protected float danoBase() {
        return 14;
    }

    @Override
    public int disparos() {
        return enHueco();
    }

    @Override
    protected void gastarMunicion() {
        quitarDelHueco();
    }

    /** Dispara por el aire: no hace falta que lo vea, pero sí cielo libre encima y que el enemigo esté al aire libre. */
    @Override
    protected boolean alcanza(LivingEntity e) {
        return e.distanceToSqr(pivote()) >= MINIMO * MINIMO && !AntiaereaBlockEntity.vuela(e)
                && level.canSeeSky(worldPosition.above()) && level.canSeeSky(e.blockPosition());
    }

    @Override
    protected float inclinacionPara(Vec3 d) {
        return 1.1f;
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Vec3 desde = pivote().add(0, 0.7, 0);
        Vec3 hasta = e.position();
        // apunta a donde estará el enemigo cuando caiga
        int t = ProyectilMorteroEntity.vuelo(desde, hasta);
        Vec3 avance = new Vec3(e.getX() - e.xo, 0, e.getZ() - e.zo).scale(t);
        if (avance.length() > 8)
            avance = avance.normalize().scale(8);
        ProyectilMorteroEntity p = new ProyectilMorteroEntity(DefensaRegistro.PROYECTIL_MORTERO.get(), level);
        p.lanzar(desde, hasta.add(avance), dano(), getDueno());
        level.addFreshEntity(p);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, desde.x, desde.y, desde.z, 8, 0.1, 0.1, 0.1, 0.05);
        level.playSound(null, worldPosition, DefensaRegistro.SON_MORTERO.get(), SoundSource.BLOCKS, 1.2f, 1f);
    }
}
