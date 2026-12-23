package com.voltaje.defensa.torreta;

import java.util.List;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.hidrogeno.VoltajeFluidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Torreta lanzallamas: quema a todo lo que tenga delante, de cerca. Gasta biocombustible o gasolina (quema más). */
public class LanzallamasBlockEntity extends TorretaBase {

    private static final int TANQUE = 8000, POR_DISPARO = 5;
    /** Coseno de la mitad del ángulo del chorro (unos 25 grados). */
    private static final double ANGULO = 0.9;

    private final FluidTank combustible = new FluidTank(TANQUE, f -> esGasolina(f) || f.getFluid().isSame(VoltajeFluidos.BIOCOMBUSTIBLE.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Se puede llenar, pero no vaciar. */
    private final IFluidHandler entrada = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return combustible.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return TANQUE;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return combustible.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack stack, FluidAction action) {
            return combustible.fill(stack, action);
        }

        @Override
        public FluidStack drain(FluidStack stack, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int max, FluidAction action) {
            return FluidStack.EMPTY;
        }
    };

    public LanzallamasBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 40_000, 0);
    }

    private static boolean esGasolina(FluidStack f) {
        return f.getFluid().isSame(VoltajeFluidos.GASOLINA.quieto().get());
    }

    public IFluidHandler getFluidHandler() {
        return entrada;
    }

    @Override
    protected String nombre() {
        return "Torreta lanzallamas";
    }

    @Override
    protected int radioBase() {
        return 8;
    }

    @Override
    protected int cadencia() {
        return 2;
    }

    @Override
    protected int fePorDisparo() {
        return 20;
    }

    @Override
    protected float danoBase() {
        return combustible.isEmpty() || !esGasolina(combustible.getFluid()) ? 4 : 6;
    }

    @Override
    public int disparos() {
        return combustible.getFluidAmount() / POR_DISPARO;
    }

    @Override
    protected void gastarMunicion() {
        combustible.drain(POR_DISPARO, IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected void disparar(ServerLevel level, LivingEntity objetivo) {
        Vec3 b = boca(objetivo);
        Vec3 dir = objetivo.getBoundingBox().getCenter().subtract(b).normalize();
        int r = radio();
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r),
                x -> x.isAlive() && (x == objetivo || x instanceof Enemy))) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(b);
            if (e != objetivo && (d.lengthSqr() > r * r || d.normalize().dot(dir) < ANGULO || !seVe(e)))
                continue;
            // aquí sí cuenta el tiempo de invulnerabilidad: quema unas dos veces por segundo
            if (e.invulnerableTime <= 10)
                Danos.golpearSinReiniciar(level, e, dano(), getDueno());
            e.igniteForSeconds(5);
        }
        for (int i = 0; i < 5; i++) {
            Vec3 v = dir.add((level.random.nextDouble() - 0.5) * 0.3, (level.random.nextDouble() - 0.5) * 0.3,
                    (level.random.nextDouble() - 0.5) * 0.3);
            double vel = 0.35 + level.random.nextDouble() * 0.25 + r * 0.01;
            // con cuenta 0, los tres números siguientes son hacia dónde va la partícula
            level.sendParticles(i == 4 ? ParticleTypes.SMALL_FLAME : ParticleTypes.FLAME, b.x, b.y, b.z, 0, v.x, v.y, v.z, vel);
        }
        if (level.getGameTime() % 8 < 2)
            level.playSound(null, worldPosition, DefensaRegistro.SON_LLAMAS.get(), SoundSource.BLOCKS, 0.6f, 1f);
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Combustible: " + combustible.getFluidAmount() + " / " + TANQUE + " mB"
                + (combustible.isEmpty() ? "" : esGasolina(combustible.getFluid()) ? " de gasolina" : " de biocombustible"))
                .withStyle(ChatFormatting.GOLD));
    }

    @Override
    public int getTanqueGui() {
        return combustible.getFluidAmount() * 1000 / TANQUE;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Combustible", combustible.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        combustible.readFromNBT(registries, tag.getCompound("Combustible"));
    }
}
