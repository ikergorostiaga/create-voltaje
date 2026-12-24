package com.voltaje.aero;

import com.voltaje.clima.Ambiente;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Aerogenerador gigante: cuanto más alto, más energía. Necesita un mástil debajo y sitio para las aspas. */
public class GondolaBlockEntity extends GeneradorSimple {

    public static final int RADIO_ASPAS = 6;

    private String motivo = "";
    private int revisar = 0;
    private boolean libre = false;
    public float angulo, anguloAntes;

    public GondolaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 400_000);
    }

    private Direction frente() {
        return getBlockState().getValue(GondolaBlock.FACING);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide) {
            anguloAntes = angulo;
            float vel = generando > 0 ? Math.min(7f, 1.5f + generando / 120f) : 0f;
            angulo = (angulo + vel) % 360f;
            if (angulo < anguloAntes)
                anguloAntes -= 360f;
        }
    }

    @Override
    protected int calcular() {
        int mastil = 0;
        BlockPos p = worldPosition.below();
        while (mastil < 64 && level.getBlockState(p).is(VoltajeBlocks.MASTIL_AERO.get())) {
            mastil++;
            p = p.below();
        }
        int minimo = VoltajeConfig.get(VoltajeConfig.AERO_MIN_MASTIL);
        if (mastil < minimo) {
            motivo = "Necesita un mástil de " + minimo + " bloques debajo (tiene " + mastil + ")";
            return 0;
        }
        if (--revisar <= 0) {
            revisar = 10;
            libre = aspasLibres();
        }
        if (!libre) {
            motivo = "Las aspas chocan con algo: necesitan " + RADIO_ASPAS + " bloques libres alrededor por delante";
            return 0;
        }
        double altura = Mth.clamp((worldPosition.getY() - 40) / 120.0, 0.1, 1.0);
        double clima = Ambiente.viento(level);
        motivo = clima <= 0 ? "Aquí no hay viento" : "";
        return (int) (VoltajeConfig.get(VoltajeConfig.AERO_FE_MAX) * altura * clima);
    }

    private boolean aspasLibres() {
        Direction f = frente();
        Direction lado = f.getClockWise();
        BlockPos centro = worldPosition.relative(f);
        for (int a = -RADIO_ASPAS; a <= RADIO_ASPAS; a++)
            for (int b = -RADIO_ASPAS; b <= RADIO_ASPAS; b++) {
                if (a * a + b * b > RADIO_ASPAS * RADIO_ASPAS)
                    continue;
                BlockPos q = centro.relative(lado, a).above(b);
                if (!level.isLoaded(q))
                    return false;
                if (!level.getBlockState(q).getCollisionShape(level, q).isEmpty())
                    return false;
            }
        return true;
    }

    @Override
    protected boolean saleHacia(Direction d) {
        return d != frente();
    }

    @Override
    protected String nombre() {
        return "Aerogenerador gigante";
    }

    @Override
    protected String motivoParado() {
        return motivo.isEmpty() ? "Parado" : motivo;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Motivo", motivo);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        motivo = tag.getString("Motivo");
    }
}
