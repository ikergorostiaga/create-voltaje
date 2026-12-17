package com.voltaje.granja;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AttachedStemBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Cosechadora eléctrica: recorre su área (9x9, desde un bloque por debajo hasta dos por encima)
 * buscando cultivos maduros. Los recoge, vuelve a plantar y guarda lo cosechado.
 * Sirve para trigo, zanahorias, patatas, remolachas, verrugas del Nether, cacao, bayas,
 * calabazas, sandías, caña de azúcar, cactus y bambú.
 */
public class CosechadoraBlockEntity extends MaquinaGranja {

    private int cursor = 0;

    public CosechadoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 0, 9);
    }

    @Override
    protected String nombre() {
        return "Cosechadora eléctrica";
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int fe = VoltajeConfig.get(VoltajeConfig.COSECHADORA_FE_POR_COSECHA);
        if (!tieneEnergia(fe) || !hayHueco()) {
            trabajando = false;
            return;
        }
        trabajando = true;
        int r = radio(), lado = 2 * r + 1, capa = lado * lado, total = capa * 4;
        for (int n = 0; n < 8; n++) {
            cursor = (cursor + 1) % total;
            int dy = cursor / capa - 1, resto = cursor % capa;
            BlockPos p = worldPosition.offset(resto % lado - r, dy, resto / lado - r);
            if (cosechar(level, p)) {
                gastar(fe);
                return;
            }
        }
    }

    private boolean cosechar(ServerLevel level, BlockPos p) {
        BlockState st = level.getBlockState(p);
        Block b = st.getBlock();
        List<ItemStack> drops;

        if (b instanceof CropBlock crop) {
            if (!crop.isMaxAge(st))
                return false;
            drops = new ArrayList<>(Block.getDrops(st, level, p, null));
            quitarUno(drops, crop.asItem());
            level.setBlock(p, crop.getStateForAge(0), Block.UPDATE_ALL);
        } else if (b instanceof NetherWartBlock) {
            if (st.getValue(NetherWartBlock.AGE) < 3)
                return false;
            drops = new ArrayList<>(Block.getDrops(st, level, p, null));
            quitarUno(drops, Items.NETHER_WART);
            level.setBlock(p, st.setValue(NetherWartBlock.AGE, 0), Block.UPDATE_ALL);
        } else if (b instanceof CocoaBlock) {
            if (st.getValue(CocoaBlock.AGE) < 2)
                return false;
            drops = new ArrayList<>(Block.getDrops(st, level, p, null));
            quitarUno(drops, Items.COCOA_BEANS);
            level.setBlock(p, st.setValue(CocoaBlock.AGE, 0), Block.UPDATE_ALL);
        } else if (b instanceof SweetBerryBushBlock) {
            if (st.getValue(SweetBerryBushBlock.AGE) < 3)
                return false;
            drops = new ArrayList<>(List.of(new ItemStack(Items.SWEET_BERRIES, 2 + level.random.nextInt(2))));
            level.setBlock(p, st.setValue(SweetBerryBushBlock.AGE, 1), Block.UPDATE_ALL);
        } else if (st.is(Blocks.PUMPKIN) || st.is(Blocks.MELON)) {
            if (!tieneTallo(level, p))
                return false;
            drops = new ArrayList<>(Block.getDrops(st, level, p, null));
            level.removeBlock(p, false);
        } else if (st.is(Blocks.SUGAR_CANE) || st.is(Blocks.CACTUS) || st.is(Blocks.BAMBOO)) {
            // Solo lo de encima de la base, de arriba abajo para que no se caiga nada al suelo
            if (!level.getBlockState(p.below()).is(b))
                return false;
            BlockPos top = p;
            while (level.getBlockState(top.above()).is(b) && top.getY() - p.getY() < 32)
                top = top.above();
            drops = new ArrayList<>();
            for (BlockPos q = top; q.getY() >= p.getY(); q = q.below()) {
                drops.addAll(Block.getDrops(level.getBlockState(q), level, q, null));
                level.removeBlock(q, false);
            }
        } else {
            return false;
        }
        level.levelEvent(2001, p, Block.getId(st));
        guardar(drops);
        return true;
    }

    /** Las calabazas y sandías solo se recogen si tienen su tallo al lado (para no romper las de decoración). */
    private static boolean tieneTallo(ServerLevel level, BlockPos p) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockState n = level.getBlockState(p.relative(d));
            if (n.getBlock() instanceof AttachedStemBlock && n.getValue(AttachedStemBlock.FACING) == d.getOpposite())
                return true;
        }
        return false;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Cursor", cursor);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cursor = tag.getInt("Cursor");
    }
}
