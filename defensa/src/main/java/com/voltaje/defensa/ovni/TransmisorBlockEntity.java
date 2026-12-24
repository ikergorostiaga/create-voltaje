package com.voltaje.defensa.ovni;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;
import com.voltaje.TieneEnergia;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El transmisor: una antena que manda un mensaje al espacio. A los cinco segundos llega la respuesta: la oleada que toque en
 * el núcleo más cercano empieza al momento y es una invasión ovni, con la nave nodriza.
 */
public class TransmisorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia, BloqueDefensa.ConPantalla {

    public static final int CAPACIDAD = 200_000, COSTE = 100_000, RADIO = 48, ENVIA = 100;
    /** Lo que puede decir su pantalla. */
    public static final int LISTO = 0, SIN_NUCLEO = 1, SIN_ENERGIA = 2, SIN_CIELO = 3, EN_CURSO = 4, PACIFICO = 5;
    public static final String[] ESTADOS = { "Listo para transmitir", "No hay ningún núcleo cerca", "Le falta energía", "Necesita ver el cielo", "Ya hay una oleada en marcha", "En pacífico no viene nadie" };

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 10_000);
    private int envia = 0, estado = SIN_NUCLEO, distancia = 0, oleada = 0;
    private boolean conRedstone = false;
    /** Solo en el cliente: lo que ha girado el plato y lo encendido que está el haz. */
    public float giro, giroAntes, haz, hazAntes;
    private int reloj = 0;

    public TransmisorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Nullable
    private NucleoBlockEntity nucleo() {
        return level == null ? null : NucleoBlockEntity.cercano(level, worldPosition, RADIO);
    }

    private int mirar(@Nullable NucleoBlockEntity n) {
        return n == null ? SIN_NUCLEO : level.getDifficulty() == Difficulty.PEACEFUL ? PACIFICO : n.enCurso() ? EN_CURSO
                : !level.canSeeSky(worldPosition.above()) ? SIN_CIELO : energy.getEnergyStored() < COSTE ? SIN_ENERGIA : LISTO;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        reloj++;
        if (level.isClientSide) {
            giroAntes = giro;
            hazAntes = haz;
            giro += envia > 0 ? 9 : energy.getEnergyStored() > 0 ? 0.8f : 0;
            haz += ((envia > 0 ? 1 : 0) - haz) * 0.15f;
            return;
        }
        if (envia > 0 && --envia == 0 && level instanceof ServerLevel) {
            NucleoBlockEntity n = nucleo();
            if (n != null)
                n.llamarOvnis();
            BloqueConBE.activa(level, worldPosition, false);
            sendData();
        }
        if (reloj % 20 != 0)
            return;
        NucleoBlockEntity n = nucleo();
        estado = mirar(n);
        distancia = n == null ? 0 : (int) Math.round(Math.sqrt(n.getBlockPos().distSqr(worldPosition)));
        oleada = n == null ? 0 : n.getOleada();
        setChanged();
        sendData();
    }

    /** El botón de la pantalla. */
    public void boton(Player p) {
        String no = transmitir();
        if (no != null)
            p.displayClientMessage(Component.literal(no).withStyle(ChatFormatting.GOLD), true);
    }

    /** Devuelve por qué no puede, o null si ya está en ello. */
    @Nullable
    private String transmitir() {
        if (envia > 0)
            return "Ya está transmitiendo";
        estado = mirar(nucleo());
        if (estado != LISTO)
            return ESTADOS[estado];
        energy.consume(COSTE);
        envia = ENVIA;
        BloqueConBE.activa(level, worldPosition, true);
        level.playSound(null, worldPosition, DefensaRegistro.SON_TRANSMISOR.get(), SoundSource.BLOCKS, 3f, 1f);
        setChanged();
        sendData();
        return null;
    }

    void mirarRedstone() {
        boolean ahora = level.hasNeighborSignal(worldPosition);
        if (ahora && !conRedstone)
            transmitir();
        conRedstone = ahora;
    }

    /** Transmitiendo, para Ponder. */
    public void demo(boolean si) {
        envia = si ? 10_000 : 0;
        energy.setEnergy(CAPACIDAD);
    }

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.TransmisorScreen.abrir(this);
    }

    // ------------------------------------------------------------------ datos

    public int getEstado() {
        return estado;
    }

    public int getDistancia() {
        return distancia;
    }

    public int getOleada() {
        return oleada;
    }

    /** Ticks que le quedan de transmisión. */
    public int getEnvia() {
        return envia;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Transmisor").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(envia > 0 ? "    Transmitiendo al espacio..." : "    " + ESTADOS[estado])
                .withStyle(envia > 0 || estado == LISTO ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Envia", envia);
        tag.putInt("Estado", estado);
        tag.putInt("Distancia", distancia);
        tag.putInt("Oleada", oleada);
        tag.putBoolean("Redstone", conRedstone);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        envia = tag.getInt("Envia");
        estado = Math.floorMod(tag.getInt("Estado"), ESTADOS.length);
        distancia = tag.getInt("Distancia");
        oleada = tag.getInt("Oleada");
        conRedstone = tag.getBoolean("Redstone");
    }
}
