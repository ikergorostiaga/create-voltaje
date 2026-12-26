package com.voltaje.central;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BarreraLaserBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 20_000, GASTO = 12, MAXIMO = 12;

    private final MotorEnergyStorage energia = new MotorEnergyStorage(CAPACIDAD, 1_000);
    /** Hasta dónde llega el rayo, en bloques. */
    private int largo = 0;
    /** Ticks encendida y apagada (0 = siempre encendida), y cuánto se retrasa. */
    private int ritmo = 0, fase = 0;
    /** Las de la central van solas: ni gastan ni se cambian. */
    private boolean propia = false;

    public BarreraLaserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    public int largo() {
        return largo;
    }

    public boolean propia() {
        return propia;
    }

    boolean cambiarRitmo() {
        ritmo = ritmo == 0 ? 40 : 0;
        setChanged();
        sendData();
        return ritmo > 0;
    }

    private int medir(Direction d) {
        for (int i = 1; i <= MAXIMO; i++) {
            BlockPos p = worldPosition.relative(d, i);
            if (!level.isLoaded(p))
                return i - 1;
            BlockState st = level.getBlockState(p);
            // el cristal deja pasar el rayo
            if (!st.getCollisionShape(level, p).isEmpty() && st.canOcclude())
                return i - 1;
            if (st.getBlock() instanceof BarreraLaserBlock)
                return i - 1;
        }
        return MAXIMO;
    }

    /** La señal de redstone que le llega, sin contar la alarma de otra barrera pegada a ella. */
    private boolean senal(ServerLevel s) {
        for (Direction d : Direction.values()) {
            BlockPos p = worldPosition.relative(d);
            if (!(s.getBlockState(p).getBlock() instanceof BarreraLaserBlock) && s.getSignal(p, d) > 0)
                return true;
        }
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel s))
            return;
        BlockState st = getBlockState();
        Direction d = st.getValue(BarreraLaserBlock.FACING);
        if (s.getGameTime() % 10 == 0) {
            int l = medir(d);
            if (l != largo) {
                largo = l;
                sendData();
            }
        }
        boolean hay = propia || energia.getEnergyStored() >= GASTO;
        boolean pulso = ritmo == 0 || (s.getGameTime() + fase) / ritmo % 2 == 0;
        boolean activa = hay && pulso && largo > 0 && !senal(s);
        if (st.getValue(BarreraLaserBlock.ACTIVA) != activa) {
            st = st.setValue(BarreraLaserBlock.ACTIVA, activa);
            s.setBlockAndUpdate(worldPosition, st);
        }
        if (!activa)
            return;
        if (!propia) {
            energia.consume(GASTO);
            setChanged();
        }
        if (s.getGameTime() % 5 != 0)
            return;
        for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, zona(d), x -> x.isAlive() && !(x instanceof Player p && (p.isCreative() || p.isSpectator())))) {
            // los de la casa pasan sin problema
            if (propia && (e instanceof ArgosEntity || e instanceof RodadorEntity || e instanceof ZombiIrradiadoEntity))
                continue;
            if (!e.hurt(s.damageSources().inFire(), 5))
                continue;
            e.igniteForSeconds(2);
            s.sendParticles(ParticleTypes.ELECTRIC_SPARK, e.getX(), e.getY(0.5), e.getZ(), 10, 0.2, 0.3, 0.2, 0.2);
            if (!st.getValue(BarreraLaserBlock.ALERTA)) {
                s.playSound(null, worldPosition, VoltajeSonidos.ALARMA.get(), SoundSource.BLOCKS, 0.8f, 1.3f);
                st = st.setValue(BarreraLaserBlock.ALERTA, true);
                s.setBlockAndUpdate(worldPosition, st);
            }
            s.scheduleTick(worldPosition, st.getBlock(), 60);
        }
    }

    private AABB zona(Direction d) {
        AABB a = new AABB(worldPosition).deflate(0.44, 0.06, 0.44);
        return a.expandTowards(d.getStepX() * (largo + 0.4), 0, d.getStepZ() * (largo + 0.4));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(MAXIMO, 0, MAXIMO);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Barrera láser").withStyle(ChatFormatting.WHITE));
        boolean on = getBlockState().getValue(BarreraLaserBlock.ACTIVA);
        tooltip.add(Component.literal("    " + (on ? "Encendida" : ritmo > 0 ? "Apagada (va a pulsos)" : energia.getEnergyStored() < GASTO && !propia ? "Sin energía" : "Apagada"))
                .withStyle(on ? ChatFormatting.AQUA : ChatFormatting.RED));
        if (!propia)
            tooltip.add(Component.literal("    Gasta " + GASTO + " FE por tick").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energia.getEnergyStored());
        tag.putInt("Largo", largo);
        tag.putInt("Ritmo", ritmo);
        tag.putInt("Fase", fase);
        tag.putBoolean("Propia", propia);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energia.setEnergy(tag.getInt("Energy"));
        largo = tag.getInt("Largo");
        ritmo = tag.getInt("Ritmo");
        fase = tag.getInt("Fase");
        propia = tag.getBoolean("Propia");
    }
}
