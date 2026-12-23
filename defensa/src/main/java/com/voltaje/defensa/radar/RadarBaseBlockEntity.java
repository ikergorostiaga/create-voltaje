package com.voltaje.defensa.radar;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.nucleo.ColosoEntity;
import com.voltaje.defensa.nucleo.DirigibleEntity;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.Oleadas;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Radar de base: vigila a los monstruos que hay al aire libre a menos de 96 bloques. Los enseña en su pantalla y da
 * señal de redstone (más fuerte cuantos más haya).
 */
public class RadarBaseBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, BloqueDefensa.ConPantalla, BloqueDefensa.ConSenal, BloqueDefensa.ConComparador {

    public static final int RADIO = 96;
    public static final int FE_POR_TICK = 10;
    private static final int MAX_PUNTOS = 100;
    /** Tipos de punto. */
    public static final int NORMAL = 0, OLEADA = 1, VOLADOR = 2, JEFE = 3;

    /** Un enemigo en la pantalla: a cuántos bloques está del radar y qué es. */
    public record Punto(int x, int z, int tipo) {
    }

    private final MotorEnergyStorage energy = new MotorEnergyStorage(20_000, 2_000);
    private List<Punto> puntos = new ArrayList<>();
    private int senal = 0;

    // Lo que sabe del núcleo más cercano (para la pantalla)
    private boolean hayNucleo = false, nucleoEnCurso = false;
    private int nucleoOleada = 0, nucleoQuedan = 0, nucleoFaltan = -1, nucleoVida = 0, nucleoX = 0, nucleoZ = 0;

    /** Solo en el cliente: cuánto ha girado la antena. */
    public float giro, giroAntes;

    public RadarBaseBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public boolean encendido() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            giroAntes = giro;
            if (encendido() || isVirtual())
                giro += 6;
            if (giro > 360) {
                giro -= 360;
                giroAntes -= 360;
            }
            return;
        }
        boolean on = energy.getEnergyStored() >= FE_POR_TICK;
        if (on)
            energy.consume(FE_POR_TICK);
        BloqueConBE.activa(level, worldPosition, on);
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20) != 0)
            return;
        List<Punto> nuevos = new ArrayList<>();
        if (on)
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(RADIO, 64, RADIO),
                    x -> x instanceof Enemy && x.isAlive())) {
                int dx = e.getBlockX() - worldPosition.getX(), dz = e.getBlockZ() - worldPosition.getZ();
                // los de las cuevas no cuentan: solo los que están al aire libre
                boolean deOleada = e.getPersistentData().contains(Oleadas.ETIQUETA);
                if (dx * dx + dz * dz > RADIO * RADIO || !deOleada && !level.canSeeSky(e.blockPosition()))
                    continue;
                if (nuevos.size() < MAX_PUNTOS)
                    nuevos.add(new Punto(dx, dz, e instanceof ColosoEntity || e instanceof DirigibleEntity ? JEFE : AntiaereaBlockEntity.vuela(e) ? VOLADOR
                            : deOleada ? OLEADA : NORMAL));
            }
        puntos = nuevos;
        NucleoBlockEntity n = on ? NucleoBlockEntity.cercano(level, worldPosition, RADIO) : null;
        hayNucleo = n != null;
        if (n != null) {
            nucleoEnCurso = n.enCurso();
            nucleoOleada = n.getOleada();
            nucleoQuedan = n.getQuedan();
            nucleoFaltan = n.faltan();
            nucleoVida = n.getVida() * 100 / NucleoBlockEntity.VIDA_MAX;
            nucleoX = n.getBlockPos().getX() - worldPosition.getX();
            nucleoZ = n.getBlockPos().getZ() - worldPosition.getZ();
        }
        int s = Math.min(15, puntos.size());
        if (s != senal) {
            senal = s;
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
        setChanged();
        sendData();
    }

    @Override
    public int senal() {
        return senal;
    }

    @Override
    public int comparador() {
        return senal;
    }

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.RadarBaseScreen.abrir(this);
    }

    public List<Punto> getPuntos() {
        return puntos;
    }

    public boolean hayNucleo() {
        return hayNucleo;
    }

    public boolean nucleoEnCurso() {
        return nucleoEnCurso;
    }

    public int nucleoOleada() {
        return nucleoOleada;
    }

    public int nucleoQuedan() {
        return nucleoQuedan;
    }

    public int nucleoFaltan() {
        return nucleoFaltan;
    }

    public int nucleoVida() {
        return nucleoVida;
    }

    /** Dónde está el núcleo, contado desde el radar. */
    public int nucleoX() {
        return nucleoX;
    }

    public int nucleoZ() {
        return nucleoZ;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Radar de base").withStyle(ChatFormatting.WHITE));
        if (!encendido())
            tooltip.add(Component.literal("    Sin energía").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal(puntos.isEmpty() ? "    Todo tranquilo" : "    " + puntos.size() + " enemigos a menos de " + RADIO + " bloques")
                    .withStyle(puntos.isEmpty() ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE ("
                + FE_POR_TICK + " FE/t)").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Senal", senal);
        if (!clientPacket)
            return;
        // cada punto en un solo número: x, z y tipo
        tag.putIntArray("Puntos", puntos.stream().map(p -> (p.x() + 128) | (p.z() + 128) << 8 | p.tipo() << 16).toList());
        if (hayNucleo)
            tag.putIntArray("Nucleo", new int[] { nucleoEnCurso ? 1 : 0, nucleoOleada, nucleoQuedan, nucleoFaltan, nucleoVida, nucleoX, nucleoZ });
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        senal = tag.getInt("Senal");
        if (!clientPacket)
            return;
        List<Punto> l = new ArrayList<>();
        for (int n : tag.getIntArray("Puntos"))
            l.add(new Punto((n & 255) - 128, (n >> 8 & 255) - 128, n >> 16));
        puntos = l;
        int[] d = tag.getIntArray("Nucleo");
        hayNucleo = d.length == 7;
        if (hayNucleo) {
            nucleoEnCurso = d[0] == 1;
            nucleoOleada = d[1];
            nucleoQuedan = d[2];
            nucleoFaltan = d[3];
            nucleoVida = d[4];
            nucleoX = d[5];
            nucleoZ = d[6];
        }
    }
}
