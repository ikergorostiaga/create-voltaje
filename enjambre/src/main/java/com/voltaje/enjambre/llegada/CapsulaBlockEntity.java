package com.voltaje.enjambre.llegada;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.ser.Absorber;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** La cápsula guarda una reserva de masa: con la mano vacía se recoge, y con energía fabrica más. */
public class CapsulaBlockEntity extends SmartBlockEntity implements BloqueConBE.Usable, TieneEnergia, IHaveGoggleInformation {

    public static final int CABE = 200;
    private final MotorEnergyStorage energia = new MotorEnergyStorage(40_000, 4_000);
    public float masa = 40;
    public int ticks = 0;
    /** Recién caída: echa más humo. */
    public int caliente = 0;

    public CapsulaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    @Override
    public void usar(Player p, boolean agachado) {
        Cuerpo c = Cuerpo.alien(p);
        if (c == null) {
            p.displayClientMessage(Component.literal("Dentro se mueve algo. No parece para humanos").withStyle(ChatFormatting.DARK_AQUA), true);
            return;
        }
        float cabe = Math.min(masa, c.max() - c.masa);
        if (cabe < 0.5f) {
            Cuerpo.decir(p, masa < 0.5f ? "La cápsula está vacía. Con energía fabricaría más masa para nosotros" : "Estamos llenos. La cápsula guardará el resto");
            return;
        }
        c.ganar(cabe);
        masa -= cabe;
        level.playSound(null, worldPosition, EnjambreRegistro.SON_CAPSULA.get(), SoundSource.BLOCKS, 0.9f, 1);
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level.isClientSide) {
            if (caliente > 0)
                caliente--;
            if (level.random.nextInt(caliente > 0 ? 2 : 14) == 0)
                level.addParticle(caliente > 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE, worldPosition.getX() + level.random.nextDouble(), worldPosition.getY() + 1.6, worldPosition.getZ() + level.random.nextDouble(), 0, 0.05, 0);
            return;
        }
        if (masa < CABE && energia.getEnergyStored() >= Absorber.FE / 2) {
            energia.consume(Absorber.FE / 2);
            masa = Math.min(CABE, masa + 0.5f);
            setChanged();
        }
        if (ticks % 20 == 0)
            sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Cápsula estrellada").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    Masa guardada: " + Math.round(masa) + " / " + CABE).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Energía: " + energia.getEnergyStored() + " / " + energia.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Energia", energia.getEnergyStored());
        t.putFloat("Masa", masa);
        t.putInt("Caliente", caliente);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        energia.setEnergy(t.getInt("Energia"));
        masa = t.contains("Masa") ? t.getFloat("Masa") : 40;
        caliente = t.getInt("Caliente");
    }
}
