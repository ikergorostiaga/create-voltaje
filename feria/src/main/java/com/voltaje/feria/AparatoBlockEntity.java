package com.voltaje.feria;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Lo común a las máquinas de Feria: la batería, si está en marcha y los ajustes de su pantalla. */
public abstract class AparatoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, Ajustable {

    protected final MotorEnergyStorage energia;
    protected boolean marcha = false;
    private int reloj = 0;
    /** El reloj del dibujo: en el Ponder el del mundo está parado. */
    public int ticks = 0;
    /** De 0 (parada) a 1 (en marcha): para que se encienda poco a poco. */
    public float fuerza = 0, fuerzaAntes = 0;

    protected AparatoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacidad, int entra) {
        super(type, pos, state);
        energia = new MotorEnergyStorage(capacidad, entra);
    }

    /** El trabajo de cada tick. Dice si está en marcha. */
    protected abstract boolean trabajar(ServerLevel server);

    @Override
    public void ajustar(Player p, int campo, int valor) {
    }

    public abstract String nombre();

    protected abstract void info(List<Component> t);

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    public int fe() {
        return energia.getEnergyStored();
    }

    public int capacidad() {
        return energia.getMaxEnergyStored();
    }

    /** La batería llena, para las pruebas. */
    public void llenar() {
        energia.setEnergy(capacidad());
        setChanged();
    }

    public boolean enMarcha() {
        return marcha;
    }

    /** En las escenas de ayuda no hay servidor que la ponga en marcha. */
    public void demo(boolean encendida) {
        marcha = encendida;
    }

    /** Para las pruebas: la batería llena. */
    public void llenar() {
        energia.setEnergy(capacidad());
        setChanged();
    }

    protected boolean gastar(int fe) {
        if (energia.getEnergyStored() < fe)
            return false;
        energia.consume(fe);
        setChanged();
        return true;
    }

    protected String estado() {
        return marcha ? "En marcha" : "Parado";
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        fuerzaAntes = fuerza;
        fuerza = Math.clamp(fuerza + (marcha ? 0.035f : -0.05f), 0, 1);
        if (!(level instanceof ServerLevel server))
            return;
        if (this instanceof com.voltaje.feria.gente.Atraccion && ticks % 40 == 1)
            com.voltaje.feria.gente.Parque.apuntar(this);
        boolean antes = marcha;
        marcha = trabajar(server);
        if (antes != marcha)
            BloqueConBE.activa(level, worldPosition, marcha);
        if (antes != marcha || ++reloj >= 10) {
            reloj = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    " + estado()).withStyle(marcha ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        t.add(Component.literal("    Energía: " + fe() + " / " + capacidad() + " FE").withStyle(ChatFormatting.AQUA));
        info(t);
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", fe());
        tag.putBoolean("Marcha", marcha);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energia.setEnergy(tag.getInt("Energia"));
        marcha = tag.getBoolean("Marcha");
    }
}
