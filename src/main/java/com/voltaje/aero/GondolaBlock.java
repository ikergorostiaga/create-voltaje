package com.voltaje.aero;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/** Góndola del aerogenerador gigante: va encima del mástil y las aspas salen por delante. */
public class GondolaBlock extends HorizontalDirectionalBlock implements IBE<GondolaBlockEntity>, IWrenchable {

    public static final com.mojang.serialization.MapCodec<GondolaBlock> CODEC = simpleCodec(GondolaBlock::new);

    public GondolaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(BloqueConBE.ACTIVA, false));
    }

    @Override
    protected com.mojang.serialization.MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, BloqueConBE.ACTIVA);
    }

    /** Las aspas miran hacia donde está el jugador al ponerla. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public Class<GondolaBlockEntity> getBlockEntityClass() {
        return GondolaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GondolaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.GONDOLA.get();
    }
}
