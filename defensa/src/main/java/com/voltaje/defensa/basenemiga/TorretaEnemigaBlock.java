package com.voltaje.defensa.basenemiga;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.BloqueDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Una torreta láser de las bases enemigas. Al capturar la base (la propiedad ACTIVA) pasa a disparar a los monstruos, y te la puedes llevar. */
public class TorretaEnemigaBlock extends BloqueDefensa<TorretaEnemigaBlockEntity> {

    public TorretaEnemigaBlock(Properties p, Supplier<BlockEntityType<? extends TorretaEnemigaBlockEntity>> tipo) {
        super(p, TorretaEnemigaBlockEntity.class, tipo, Block.box(1, 0, 1, 15, 14, 15));
    }

    /** La que pone un jugador ya es de los buenos. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity quien, ItemStack stack) {
        super.setPlacedBy(level, pos, state, quien, stack);
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TorretaEnemigaBlockEntity t)
            t.cambiarDeBando(quien instanceof Player p ? p.getUUID() : null);
    }
}
