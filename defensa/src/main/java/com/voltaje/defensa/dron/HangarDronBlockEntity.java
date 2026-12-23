package com.voltaje.defensa.dron;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaRegistro;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El hangar: la casa del dron centinela. Lo carga cuando se posa y lo vuelve a sacar si se pierde. */
public class HangarDronBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, BloqueConBE.Usable, BloqueDefensa.ConDueno, BloqueDefensa.ConComparador {

    private static final int CARGA_POR_TICK = 100;
    /** Lo que cuesta sacar un dron nuevo si el suyo ha desaparecido. */
    private static final int COSTE_DRON = 5_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(100_000, 10_000);
    private boolean encendido = true;
    @Nullable
    private UUID dron, dueno;
    private int perdido = 0;
    /** Para las gafas: lo que hace el dron y la batería que tiene. */
    private int estado = -1, bateria = 0;

    public HangarDronBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** Donde se posa el dron. */
    public Vec3 pista() {
        return Vec3.atLowerCornerOf(worldPosition).add(0.5, 0.45, 0.5);
    }

    /** Si tiene que salir a patrullar. */
    boolean patrullar() {
        return encendido && level != null && !level.hasNeighborSignal(worldPosition);
    }

    @Nullable
    UUID getDueno() {
        return dueno;
    }

    boolean esMio(DronCentinelaEntity d) {
        return d.getUUID().equals(dron);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server) || Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 10) != 0)
            return;
        DronCentinelaEntity d = dron != null && server.getEntity(dron) instanceof DronCentinelaEntity x && x.isAlive() ? x : null;
        if (d == null) {
            estado = -1;
            // espera un poco: al cargar el mundo, el dron puede tardar en aparecer
            if (++perdido > (dron == null ? 2 : 10) && energy.getEnergyStored() >= COSTE_DRON) {
                perdido = 0;
                energy.consume(COSTE_DRON);
                d = new DronCentinelaEntity(DefensaRegistro.DRON.get(), level);
                d.nacer(worldPosition, pista());
                if (server.addFreshEntity(d))
                    dron = d.getUUID();
            }
        } else {
            perdido = 0;
            estado = d.getEstado();
            bateria = d.getBateria() * 100 / DronCentinelaEntity.BATERIA;
            if (estado == DronCentinelaEntity.POSADO) {
                int pasa = Math.min(CARGA_POR_TICK * 10, Math.min(energy.getEnergyStored(), DronCentinelaEntity.BATERIA - d.getBateria()));
                if (pasa > 0) {
                    energy.consume(pasa);
                    d.cargar(pasa);
                }
            }
        }
        BloqueConBE.activa(level, worldPosition, d != null && patrullar());
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    public void usar(Player player, boolean agachado) {
        encendido = !encendido;
        player.displayClientMessage(Component.literal(encendido ? "Dron: a patrullar" : "Dron: vuelve a casa")
                .withStyle(encendido ? ChatFormatting.GREEN : ChatFormatting.GOLD), true);
        setChanged();
        sendData();
    }

    @Override
    public void setDueno(Player p) {
        dueno = p.getUUID();
        setChanged();
    }

    /** Un comparador lee la batería del dron. */
    @Override
    public int comparador() {
        return estado < 0 ? 0 : bateria * 15 / 100;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Hangar del dron centinela").withStyle(ChatFormatting.WHITE));
        String t = estado < 0 ? energy.getEnergyStored() < COSTE_DRON ? "Sin energía para sacar el dron" : "Preparando el dron"
                : !encendido ? "Apagado: el dron se queda en casa"
                : new String[] { bateria < 95 ? "Cargando el dron" : "Dron en casa", "Patrullando", "¡Atacando!", "Volviendo a cargar" }[Math.min(3, estado)];
        tooltip.add(Component.literal("    " + t).withStyle(estado == DronCentinelaEntity.ATAQUE ? ChatFormatting.RED
                : estado < 0 || !encendido ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        if (estado >= 0)
            tooltip.add(Component.literal("    Batería del dron: " + bateria + "%").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putBoolean("Encendido", encendido);
        if (clientPacket) {
            tag.putInt("Estado", estado);
            tag.putInt("Bateria", bateria);
        }
        if (dron != null)
            tag.putUUID("Dron", dron);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        encendido = !tag.contains("Encendido") || tag.getBoolean("Encendido");
        if (clientPacket) {
            estado = tag.getInt("Estado");
            bateria = tag.getInt("Bateria");
        }
        dron = tag.hasUUID("Dron") ? tag.getUUID("Dron") : null;
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
    }
}
