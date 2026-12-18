package com.voltaje.cohete;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Antena de satélite: recibe la energía de un satélite en órbita, de día y de noche. Necesita ver el cielo. */
public class AntenaSateliteBlockEntity extends GeneradorSimple {

    private String motivo = "";
    private int numero = -1;

    public AntenaSateliteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000);
    }

    @Override
    protected int calcular() {
        if (!(level instanceof ServerLevel server))
            return 0;
        if (!level.canSeeSky(worldPosition.above())) {
            motivo = "Necesita ver el cielo";
            numero = -1;
            return 0;
        }
        SatelitesData d = SatelitesData.get(server.getServer());
        int n = d.numero(level, worldPosition);
        if (n >= d.lanzados()) {
            motivo = d.lanzados() == 0 ? "No hay satélites en órbita: lanza uno con un cohete"
                    : "Todos los satélites tienen ya su antena: lanza otro";
            numero = -1;
            return 0;
        }
        motivo = "";
        numero = n + 1;
        return VoltajeConfig.get(VoltajeConfig.SATELITE_FE);
    }

    @Override
    protected String nombre() {
        return "Antena de satélite";
    }

    @Override
    protected String motivoParado() {
        return motivo.isEmpty() ? "Buscando satélite..." : motivo;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (numero > 0)
            tooltip.add(Component.literal("    Conectada al satélite nº " + numero).withStyle(ChatFormatting.LIGHT_PURPLE));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket) {
            tag.putString("Motivo", motivo);
            tag.putInt("Numero", numero);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket) {
            motivo = tag.getString("Motivo");
            numero = tag.getInt("Numero");
        }
    }
}
