package com.voltaje.defensa.capsula;

import net.minecraft.core.BlockPos;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Las paredes, el suelo y el techo del búnker de la cápsula. No se pueden coger: van y vienen con él. */
public class CascoBunkerBlock extends Block {

    public enum Parte implements StringRepresentable {
        ZOCALO, PARED, ESQUINA, SUELO, TECHO, LUZ, RENDIJA_X, RENDIJA_Z;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);

    private static final VoxelShape BORDES = Shapes.or(Block.box(0, 0, 0, 16, 7, 16), Block.box(0, 12, 0, 16, 16, 16));
    private static final VoxelShape RX = Shapes.or(BORDES, Block.box(0, 7, 0, 2, 12, 16), Block.box(14, 7, 0, 16, 12, 16));
    private static final VoxelShape RZ = Shapes.or(BORDES, Block.box(0, 7, 0, 16, 12, 2), Block.box(0, 7, 14, 16, 12, 16));

    public CascoBunkerBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(PARTE, Parte.PARED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PARTE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return switch (state.getValue(PARTE)) {
            case RENDIJA_X -> RX;
            case RENDIJA_Z -> RZ;
            default -> Shapes.block();
        };
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation r) {
        if (r != Rotation.CLOCKWISE_90 && r != Rotation.COUNTERCLOCKWISE_90)
            return state;
        return switch (state.getValue(PARTE)) {
            case RENDIJA_X -> state.setValue(PARTE, Parte.RENDIJA_Z);
            case RENDIJA_Z -> state.setValue(PARTE, Parte.RENDIJA_X);
            default -> state;
        };
    }
}
