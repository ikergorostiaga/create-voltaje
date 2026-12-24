package com.voltaje.solar;

import com.voltaje.clima.Ambiente;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Panel solar avanzado (un bloque) y panel solar gigante (3x3): como el normal pero dan mucho más. */
public class PanelAvanzadoBlockEntity extends GeneradorSimple {

    private final boolean gigante;

    public PanelAvanzadoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000);
        this.gigante = state.getBlock() instanceof PanelGiganteBlock;
    }

    @Override
    protected int calcular() {
        float sol = Ambiente.sol(level);
        if (sol <= 0 || !level.canSeeSky(worldPosition.above()))
            return 0;
        return Math.round(VoltajeConfig.get(gigante ? VoltajeConfig.SOLAR_GIGANTE_FE : VoltajeConfig.SOLAR_AVANZADO_FE) * sol);
    }

    @Override
    protected boolean saleHacia(Direction d) {
        return d != Direction.UP;
    }

    @Override
    protected String nombre() {
        return gigante ? "Panel solar gigante" : "Panel solar avanzado";
    }

    @Override
    protected String motivoParado() {
        return "Sin sol (noche, lluvia o techo)";
    }
}
