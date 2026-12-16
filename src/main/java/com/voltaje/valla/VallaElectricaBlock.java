package com.voltaje.valla;

import com.simibubi.create.foundation.block.IBE;
import com.voltaje.VoltajeBlockEntityTypes;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * Valla eléctrica: se une como una valla normal. Si le llega energía (por un cable a cualquiera
 * de sus postes) la reparte por toda la valla y da descargas a los monstruos que la tocan.
 */
public class VallaElectricaBlock extends FenceBlock implements IBE<VallaElectricaBlockEntity> {

    public static final BooleanProperty ACTIVA = BooleanProperty.create("activa");

    public VallaElectricaBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVA);
    }

    @Override
    public Class<VallaElectricaBlockEntity> getBlockEntityClass() {
        return VallaElectricaBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends VallaElectricaBlockEntity> getBlockEntityType() {
        return VoltajeBlockEntityTypes.VALLA.get();
    }
}
