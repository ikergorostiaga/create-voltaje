package com.voltaje.defensa.canon;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.torreta.TorretaBase;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Cañón pesado: necesita una plataforma de 3x3 bases debajo. Cada 6 segundos dispara un obús que estalla y hace mucho daño;
 * prefiere a los enemigos más duros (los jefes). A los que tiene encima no puede dispararles.
 */
public class CanonPesadoBlockEntity extends TorretaBase {

    private static final double MINIMO = 7;

    private boolean montado = false;

    public CanonPesadoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 400_000, 1);
    }

    @Override
    protected String nombre() {
        return "Cañón pesado";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(DefensaItems.OBUS.get());
    }

    @Override
    protected int radioBase() {
        return 64;
    }

    @Override
    protected int cadencia() {
        return 120;
    }

    @Override
    protected int fePorDisparo() {
        return 8_000;
    }

    @Override
    protected float danoBase() {
        return 60;
    }

    @Override
    public double alturaPivote() {
        return 1.15;
    }

    @Override
    public int disparos() {
        return enHueco();
    }

    @Override
    protected void gastarMunicion() {
        quitarDelHueco();
    }

    @Override
    protected boolean montada() {
        return montado;
    }

    @Override
    protected boolean alcanza(LivingEntity e) {
        return e.distanceToSqr(pivote()) > MINIMO * MINIMO && super.alcanza(e);
    }

    /** Primero los más duros; a igual vida, el más cercano. */
    @Override
    protected double preferencia(LivingEntity e) {
        return super.preferencia(e) - e.getMaxHealth() * 100_000.0;
    }

    @Override
    protected boolean cambiaDeObjetivo() {
        return espera > 40;
    }

    /** El tubo es muy largo. */
    @Override
    protected Vec3 boca(LivingEntity e) {
        Vec3 p = pivote();
        return p.add(e.getBoundingBox().getCenter().subtract(p).normalize().scale(2.6));
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide && Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 10) == 0)
            comprobarBase();
        super.tick();
    }

    private BlockPos pieza(int i) {
        return worldPosition.offset(i % 3 - 1, -1, i / 3 - 1);
    }

    private void comprobarBase() {
        boolean ok = true;
        for (int i = 0; i < 9 && ok; i++)
            ok = level.getBlockState(pieza(i)).is(DefensaBlocks.BASE_CANON.get());
        boolean cambia = ok != montado;
        montado = ok;
        ponerPiezas(ok);
        if (cambia) {
            if (ok && level instanceof ServerLevel server) {
                Vec3 c = worldPosition.getCenter();
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y - 0.4, c.z, 40, 1.2, 0.1, 1.2, 0.2);
                server.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1f, 0.5f);
            }
            sendData();
        }
    }

    /** Pone a las nueve bases el dibujo de la plataforma entera, o las deja sueltas. */
    private void ponerPiezas(boolean juntas) {
        for (int i = 0; i < 9; i++) {
            BlockPos p = pieza(i);
            BlockState st = level.getBlockState(p);
            int quiere = juntas ? i : BaseCanonBlock.SUELTA;
            if (!st.is(DefensaBlocks.BASE_CANON.get()) || st.getValue(BaseCanonBlock.PIEZA) == quiere)
                continue;
            // si no está completa, solo suelta las que eran suyas (podría haber otro cañón al lado)
            if (!juntas && st.getValue(BaseCanonBlock.PIEZA) != i)
                continue;
            level.setBlock(p, st.setValue(BaseCanonBlock.PIEZA, quiere), Block.UPDATE_ALL);
            // los cables pegados a la base ya pueden (o ya no pueden) dar energía por ella
            level.invalidateCapabilities(p);
        }
    }

    @Override
    public void soltarContenido() {
        super.soltarContenido();
        if (level != null && !level.isClientSide)
            ponerPiezas(false);
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity e) {
        Vec3 b = boca(e), c = e.getBoundingBox().getCenter();
        ObusEntity o = new ObusEntity(DefensaRegistro.OBUS.get(), level);
        // apunta un poco por delante de los que andan
        double t = b.distanceTo(c) / ObusEntity.VELOCIDAD;
        Vec3 v = e.getDeltaMovement().multiply(1, 0, 1);
        o.lanzar(b, c.add(v.scale(Math.min(20, t))), dano(), getDueno());
        level.addFreshEntity(o);
        Vec3 d = c.subtract(b).normalize();
        for (int i = 0; i < 12; i++)
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, b.x, b.y, b.z, 0, d.x + level.random.nextGaussian() * 0.25,
                    d.y + level.random.nextGaussian() * 0.25, d.z + level.random.nextGaussian() * 0.25, 0.12);
        Danos.particulas(level, ParticleTypes.FLASH, b, 1, 0, 0);
        Danos.particulas(level, ParticleTypes.LARGE_SMOKE, b, 14, 0.25, 0.05);
        level.playSound(null, worldPosition, DefensaRegistro.SON_CANON.get(), SoundSource.BLOCKS, 5f, 0.95f + level.random.nextFloat() * 0.1f);
    }
}
