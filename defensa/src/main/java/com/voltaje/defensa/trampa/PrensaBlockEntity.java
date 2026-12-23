package com.voltaje.defensa.trampa;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Espera a que haya un enemigo delante, sale de golpe hasta el siguiente bloque y vuelve despacio. */
public class PrensaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int ALCANCE = 3;
    private static final int COSTE = 600, REARME = 36;
    private static final float DANO = 22;
    /** Ticks que tarda en salir, que se queda apretando, y que tarda en volver. */
    private static final int SALE = 3, APRIETA = 7, VUELVE = 22;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 2_000);
    /** Tiempo desde el último golpe, y lo lejos que ha llegado. */
    private int t = 1000;
    private int largo = ALCANCE;

    public PrensaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private Direction hacia() {
        return getBlockState().getValue(PrensaBlock.FACING);
    }

    /** Los bloques libres que tiene delante, como mucho {@link #ALCANCE}. */
    private int hueco() {
        int n = 0;
        while (n < ALCANCE && level.getBlockState(worldPosition.relative(hacia(), n + 1)).getCollisionShape(level, worldPosition.relative(hacia(), n + 1)).isEmpty())
            n++;
        return n;
    }

    private AABB zona(int n) {
        return AABB.encapsulatingFullBlocks(worldPosition.relative(hacia()), worldPosition.relative(hacia(), n));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (t < 1000)
            t++;
        if (!(level instanceof ServerLevel server))
            return;
        boolean lista = energy.getEnergyStored() >= COSTE && !level.hasNeighborSignal(worldPosition);
        BloqueConBE.activa(level, worldPosition, lista);
        if (level.getGameTime() % 20 == 0)
            sendData();
        if (t == SALE)
            golpe(server);
        if (!lista || t < REARME || level.getGameTime() % 2 != 0)
            return;
        int n = hueco();
        if (n == 0)
            return;
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, zona(n), x -> x instanceof Enemy && x.isAlive())) {
            // espera a que esté bien metido debajo
            Vec3 c = e.position();
            if (hacia().getAxis().isVertical() && (Math.abs(c.x - worldPosition.getX() - 0.5) > 0.55 || Math.abs(c.z - worldPosition.getZ() - 0.5) > 0.55))
                continue;
            energy.consume(COSTE);
            largo = n;
            t = 0;
            level.playSound(null, worldPosition, DefensaRegistro.SON_PRENSA.get(), SoundSource.BLOCKS, 1.3f, 0.95f + level.random.nextFloat() * 0.1f);
            level.blockEvent(worldPosition, getBlockState().getBlock(), 1, largo);
            setChanged();
            return;
        }
    }

    private void golpe(ServerLevel server) {
        Vec3 d = Vec3.atLowerCornerOf(hacia().getNormal());
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, zona(largo).inflate(0.1), x -> x instanceof Enemy && x.isAlive())) {
            Danos.golpear(server, e, DANO, null);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 4));
            if (hacia().getAxis().isHorizontal())
                e.push(d.x * 0.9, 0.2, d.z * 0.9);
        }
        BlockPos fin = worldPosition.relative(hacia(), largo + 1);
        Vec3 c = worldPosition.getCenter().add(d.scale(largo + 0.45));
        BlockState st = level.getBlockState(fin);
        if (!st.isAir())
            server.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, st), c.x, c.y, c.z, 30, 0.4 * (1 - Math.abs(d.x)), 0.4 * (1 - Math.abs(d.y)), 0.4 * (1 - Math.abs(d.z)), 0.15);
        server.sendParticles(ParticleTypes.CLOUD, c.x, c.y, c.z, 10, 0.4 * (1 - Math.abs(d.x)), 0.4 * (1 - Math.abs(d.y)), 0.4 * (1 - Math.abs(d.z)), 0.06);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        largo = param;
        t = 0;
        return true;
    }

    /** Cuántos bloques ha salido la placa. */
    public float fuera(float pt) {
        float x = t + pt;
        if (x < SALE)
            return largo * (x / SALE) * (x / SALE);
        if (x < SALE + APRIETA)
            return largo;
        float v = (x - SALE - APRIETA) / VUELVE;
        return v >= 1 ? 0 : largo * (1 - v) * (1 - v * 0.3f);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        boolean on = getBlockState().getValue(BloqueConBE.ACTIVA);
        tooltip.add(Component.literal("    Prensa aplastadora").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(on ? "    Lista" : level != null && level.hasNeighborSignal(worldPosition) ? "    Apagada por redstone" : "    Sin energía")
                .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
    }
}
