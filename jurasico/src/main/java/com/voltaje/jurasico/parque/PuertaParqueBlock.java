package com.voltaje.jurasico.parque;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;
import com.voltaje.gigante.Gigante;
import com.voltaje.gigante.Planta;
import com.voltaje.jurasico.JurasicoBlockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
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

/**
 * La puerta del parque: dos torres con antorchas, el cartel arriba y dos hojas enormes. El bloque que manda es el pie de la torre
 * izquierda (vista de frente); el hueco mide 6 de ancho y 7 de alto, para que quepa hasta un braquiosaurio.
 */
public class PuertaParqueBlock extends Block implements IBE<PuertaParqueBlockEntity>, IWrenchable, Gigante {

    /** Lo que mide el hueco. */
    public static final int ANCHO = 6, ALTO = 7;

    public static final Planta PLANTA = new Planta() {
        @Override
        public List<BlockPos> piezas(Direction f) {
            Direction l = lado(f);
            List<BlockPos> r = new ArrayList<>();
            for (int y = 0; y < ALTO + 2; y++)
                for (int x = 0; x <= ANCHO + 1; x++)
                    if ((x > 0 || y > 0) && (x == 0 || x == ANCHO + 1 || y >= ALTO))
                        r.add(BlockPos.ZERO.relative(l, x).above(y));
            return r;
        }

        @Override
        public List<BlockPos> libres(Direction f) {
            return hojas(f);
        }

        @Override
        public String pide() {
            return "La puerta necesita " + (ANCHO + 2) + " bloques libres hacia la derecha y " + (ALTO + 2) + " de alto";
        }
    };

    public PuertaParqueBlock(Properties p) {
        super(p);
        registerDefaultState(defaultBlockState().setValue(FRENTE, Direction.NORTH));
    }

    /** Hacia dónde se extiende la puerta: a la derecha de quien la mira de frente. */
    public static Direction lado(Direction frente) {
        return frente.getCounterClockWise();
    }

    static List<BlockPos> hojas(Direction f) {
        List<BlockPos> r = new ArrayList<>();
        for (int y = 0; y < ALTO; y++)
            for (int x = 1; x <= ANCHO; x++)
                r.add(BlockPos.ZERO.relative(lado(f), x).above(y));
        return r;
    }

    @Override
    public Planta planta() {
        return PLANTA;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FRENTE);
    }

    @Override
    protected BlockState rotate(BlockState st, net.minecraft.world.level.block.Rotation r) {
        return st.setValue(FRENTE, r.rotate(st.getValue(FRENTE)));
    }

    @Override
    protected BlockState mirror(BlockState st, net.minecraft.world.level.block.Mirror m) {
        return st.setValue(FRENTE, m.mirror(st.getValue(FRENTE)));
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState st = defaultBlockState().setValue(FRENTE, c.getHorizontalDirection().getOpposite());
        return cabe(c, st.getValue(FRENTE)) ? st : null;
    }

    @Override
    protected void onPlace(BlockState st, Level l, BlockPos p, BlockState antes, boolean movido) {
        super.onPlace(st, l, p, antes, movido);
        if (l.isClientSide || antes.is(this))
            return;
        montar(l, p, st);
        if (l.getBlockEntity(p) instanceof PuertaParqueBlockEntity e)
            e.ponerHojas(false);
    }

    /** El cartel dice lo que ponga en el nombre del objeto. */
    @Override
    public void setPlacedBy(Level l, BlockPos p, BlockState st, @Nullable LivingEntity quien, ItemStack s) {
        super.setPlacedBy(l, p, st, quien, s);
        if (s.has(DataComponents.CUSTOM_NAME) && l.getBlockEntity(p) instanceof PuertaParqueBlockEntity e)
            e.ponerNombre(s.getHoverName().getString());
    }

    @Override
    protected void onRemove(BlockState st, Level l, BlockPos p, BlockState nuevo, boolean movido) {
        if (!l.isClientSide && !st.is(nuevo.getBlock())) {
            for (BlockPos d : hojas(st.getValue(FRENTE)))
                if (l.getBlockState(p.offset(d)).getBlock() instanceof HojaPuertaBlock)
                    l.removeBlock(p.offset(d), false);
            desmontar(l, p, st);
        }
        super.onRemove(st, l, p, nuevo, movido);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState st, Level l, BlockPos p, Player j, BlockHitResult hit) {
        if (!l.isClientSide && l.getBlockEntity(p) instanceof PuertaParqueBlockEntity e)
            e.usar(j);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    public InteractionResult onWrenched(BlockState st, net.minecraft.world.item.context.UseOnContext c) {
        return InteractionResult.PASS;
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

    @Override
    protected boolean isPathfindable(BlockState st, PathComputationType t) {
        return false;
    }

    @Override
    public Class<PuertaParqueBlockEntity> getBlockEntityClass() {
        return PuertaParqueBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends PuertaParqueBlockEntity> getBlockEntityType() {
        return JurasicoBlockEntities.PUERTA.get();
    }
}
