package com.voltaje.jurasico.laboratorio;

import java.util.function.Supplier;

import org.jetbrains.annotations.Nullable;

import com.voltaje.granja.MaquinaGranjaBlock;
import com.voltaje.gigante.Gigante;
import com.voltaje.gigante.Planta;
import com.voltaje.gui.AbrirGui;
import com.voltaje.jurasico.item.HuevoItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;

/** Una máquina del laboratorio de los dinosaurios: mira hacia quien la pone y abre su pantalla. */
public class MaquinaJurasicaBlock<T extends MaquinaJurasica> extends MaquinaGranjaBlock<T> {

    public MaquinaJurasicaBlock(Properties p, Class<T> clase, Supplier<BlockEntityType<? extends T>> tipo) {
        super(p, clase, tipo, null);
        registerDefaultState(defaultBlockState().setValue(Gigante.FRENTE, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        super.createBlockStateDefinition(b);
        b.add(Gigante.FRENTE);
    }

    @Override
    protected BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) {
        return st.setValue(Gigante.FRENTE, r.rotate(st.getValue(Gigante.FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, net.minecraft.world.level.block.Mirror m) {
        return st.setValue(Gigante.FRENTE, m.mirror(st.getValue(Gigante.FRENTE)));
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(Gigante.FRENTE, c.getHorizontalDirection().getOpposite());
    }

    /** Lo que se lleva en la mano, si vale, entra sin abrir la pantalla. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack s, BlockState st, Level l, BlockPos p, Player j, InteractionHand mano, BlockHitResult hit) {
        if (!AbrirGui.esLlave(s) && !s.isEmpty() && l.getBlockEntity(p) instanceof MaquinaJurasica m)
            for (int i = 0; i < m.huecos().size(); i++) {
                if (m.huecos().get(i).salida())
                    continue;
                ItemStack resto = m.getItemsGui().insertItem(i, s.copy(), l.isClientSide);
                if (resto.getCount() == s.getCount())
                    continue;
                if (!l.isClientSide) {
                    if (HuevoItem.especie(s) != null)
                        m.alAbrir(j);
                    if (!j.isCreative() || HuevoItem.especie(s) != null)
                        j.setItemInHand(mano, resto);
                    l.playSound(null, p, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, 0.9f);
                }
                return ItemInteractionResult.sidedSuccess(l.isClientSide);
            }
        return super.useItemOn(s, st, l, p, j, mano, hit);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult hit) {
        if (AbrirGui.esLlave(j.getMainHandItem()))
            return InteractionResult.PASS;
        if (j instanceof ServerPlayer sp && l.getBlockEntity(p) instanceof MaquinaJurasica m) {
            m.alAbrir(j);
            sp.openMenu(new SimpleMenuProvider((id, inv, q) -> new LabMenu(id, inv, m), Component.translatable(getDescriptionId())), buf -> buf.writeBlockPos(p));
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType t) {
        return false;
    }

    /** La incubadora: 3x3 y 3 de alto, de una vez. La dibuja entera su renderizador. */
    public static class Incubadora extends MaquinaJurasicaBlock<IncubadoraBlockEntity> implements Gigante {

        public static final Planta PLANTA = Planta.caja(3, 3, "La incubadora necesita 3x3 bloques libres y 3 de alto");

        public Incubadora(Properties p, Supplier<BlockEntityType<? extends IncubadoraBlockEntity>> tipo) {
            super(p, IncubadoraBlockEntity.class, tipo);
        }

        @Override
        public Planta planta() {
            return PLANTA;
        }

        @Override
        @Nullable
        public BlockState getStateForPlacement(BlockPlaceContext c) {
            BlockState st = super.getStateForPlacement(c);
            return st != null && cabe(c, st.getValue(FRENTE)) ? st : null;
        }

        @Override
        protected void onPlace(BlockState st, Level l, BlockPos p, BlockState antes, boolean movido) {
            super.onPlace(st, l, p, antes, movido);
            if (!l.isClientSide && !antes.is(this))
                montar(l, p, st);
        }

        @Override
        protected void onRemove(BlockState st, Level l, BlockPos p, BlockState nuevo, boolean movido) {
            if (!l.isClientSide && !st.is(nuevo.getBlock()))
                desmontar(l, p, st);
            super.onRemove(st, l, p, nuevo, movido);
        }

        @Override
        protected RenderShape getRenderShape(BlockState st) {
            return RenderShape.INVISIBLE;
        }

        @Override
        protected float getShadeBrightness(BlockState st, BlockGetter l, BlockPos p) {
            return 1;
        }

        @Override
        protected boolean propagatesSkylightDown(BlockState st, BlockGetter l, BlockPos p) {
            return true;
        }
    }
}
