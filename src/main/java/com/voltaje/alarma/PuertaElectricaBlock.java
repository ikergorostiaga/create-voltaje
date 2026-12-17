package com.voltaje.alarma;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/**
 * Puerta automática: se abre sola cuando un jugador se acerca (a 1 bloque y medio) y se cierra cuando se va.
 * También se abre con redstone. A mano no se abre, como la de hierro.
 */
public class PuertaElectricaBlock extends DoorBlock {

    public PuertaElectricaBlock(Properties properties) {
        super(BlockSetType.IRON, properties);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && state.getValue(HALF) == DoubleBlockHalf.LOWER)
            level.scheduleTick(pos, this, 4);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(HALF) != DoubleBlockHalf.LOWER)
            return;
        AABB zona = new AABB(pos).inflate(1.5, 0, 1.5).expandTowards(0, 1, 0);
        boolean cerca = !level.getEntitiesOfClass(Player.class, zona, p -> !p.isSpectator()).isEmpty();
        boolean quiere = cerca || state.getValue(POWERED);
        if (state.getValue(OPEN) != quiere)
            setOpen(null, level, state, pos, quiere);
        level.scheduleTick(pos, this, 4);
    }
}
