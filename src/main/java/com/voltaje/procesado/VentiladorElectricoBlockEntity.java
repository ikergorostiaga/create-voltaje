package com.voltaje.procesado;

import java.util.List;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ventilador eléctrico: hace el procesado en masa del ventilador de Create (lavar, ahumar, fundir, embrujar) dentro
 * de la máquina, con energía y sin rotación. Lo que hace depende de lo que tenga pegado: agua (lavar), fuego o
 * fogata (ahumar), lava (fundir) o fuego de almas (embrujar). Huecos: 0-8 lo que entra, 9-17 lo procesado.
 */
public class VentiladorElectricoBlockEntity extends MaquinaGranja {

    private FanProcessingType tipo;
    private int buscarTimer = 0;
    private int progreso = 0;
    private String tipoCliente = "";

    public VentiladorElectricoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 9);
    }

    /** El procesado que toca según lo que tiene pegado (el de más prioridad, como en Create). */
    private FanProcessingType buscarTipo(ServerLevel level) {
        FanProcessingType mejor = null;
        for (Direction d : Direction.values()) {
            FanProcessingType t = FanProcessingType.getAt(level, worldPosition.relative(d));
            if (t != null && (mejor == null || t.getPriority() > mejor.getPriority()))
                mejor = t;
        }
        return mejor;
    }

    /** Para la pantalla: 0 nada, 1 lavar, 2 ahumar, 3 fundir, 4 embrujar, 5 otro. */
    @Override
    public int getExtraGui(int i) {
        return switch (tipoCliente) {
            case "" -> 0;
            case "splashing" -> 1;
            case "smoking" -> 2;
            case "blasting" -> 3;
            case "haunting" -> 4;
            default -> 5;
        };
    }

    public static String nombreTipo(String id) {
        return switch (id) {
            case "splashing" -> "Lavar";
            case "smoking" -> "Ahumar";
            case "blasting" -> "Fundir";
            case "haunting" -> "Embrujar";
            case "" -> "";
            default -> id;
        };
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (--buscarTimer <= 0) {
            buscarTimer = 20;
            FanProcessingType nuevo = buscarTipo(level);
            ResourceLocation id = nuevo == null ? null : CreateBuiltInRegistries.FAN_PROCESSING_TYPE.getKey(nuevo);
            String n = id == null ? "" : id.getPath();
            if (!n.equals(tipoCliente)) {
                tipoCliente = n;
                sendData();
            }
            tipo = nuevo;
        }
        trabajando = false;
        if (tipo == null) {
            progreso = 0;
            return;
        }
        int slot = -1;
        for (int i = 0; i < entradas; i++) {
            ItemStack s = items.getStackInSlot(i);
            if (!s.isEmpty() && tipo.canProcess(s.copyWithCount(1), level)) {
                slot = i;
                break;
            }
        }
        if (slot < 0) {
            progreso = 0;
            return;
        }
        if (!gastar(VoltajeConfig.get(VoltajeConfig.VENTILADOR_FE)))
            return;
        trabajando = true;
        if (level.getGameTime() % 4 == 0)
            level.sendParticles(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
                    worldPosition.getZ() + 0.5, 2, 0.3, 0.05, 0.3, 0.02);
        if (level.getGameTime() % 30 == 0)
            level.playSound(null, worldPosition, SoundEvents.PHANTOM_FLAP, SoundSource.BLOCKS, 0.2f, 1.4f);
        if (++progreso < VoltajeConfig.get(VoltajeConfig.VENTILADOR_TICKS))
            return;
        progreso = 0;
        ItemStack uno = items.getStackInSlot(slot).copyWithCount(1);
        List<ItemStack> res = tipo.process(uno, level);
        if (res == null)
            res = List.of(uno);
        if (!caben(res))
            return;
        items.extractItem(slot, 1, false);
        guardar(res);
        setChanged();
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.VENTILADOR_TICKS);
    }

    @Override
    protected String nombre() {
        return "Ventilador eléctrico";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (tipoCliente.isEmpty())
            tooltip.add(Component.literal("    Pon pegado agua, fuego, lava o fuego de almas").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Modo: " + nombreTipo(tipoCliente)).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Progreso", progreso);
        if (clientPacket)
            tag.putString("Tipo", tipoCliente);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        progreso = tag.getInt("Progreso");
        if (clientPacket)
            tipoCliente = tag.getString("Tipo");
    }
}
