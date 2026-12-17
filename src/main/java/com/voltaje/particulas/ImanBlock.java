package com.voltaje.particulas;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Imán del acelerador: al montarse el anillo cada imán se une con sus vecinos (recto o en esquina). */
public class ImanBlock extends Block {

    public enum Forma implements StringRepresentable {
        SUELTO, X, Z, NE, NW, SE, SW;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Forma> FORMA = EnumProperty.create("forma", Forma.class);
    public static final BooleanProperty ACTIVA = com.voltaje.generador.BloqueConBE.ACTIVA;

    public ImanBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FORMA, Forma.SUELTO).setValue(ACTIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMA, ACTIVA);
    }
}
