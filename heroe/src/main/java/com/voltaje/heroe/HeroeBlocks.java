package com.voltaje.heroe;

import java.util.List;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.heroe.base.EstatuaBlock;
import com.voltaje.heroe.base.PlataformaBlock;
import com.voltaje.heroe.base.VitrinaBlock;
import com.voltaje.heroe.villano.CentralBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;

/** Los bloques de Héroe. */
public class HeroeBlocks {

    /** La central, que al romperse suspende la emergencia que haya. */
    public static class CentralBlock extends AparatoBlock<CentralBlockEntity> {
        public CentralBlock(Properties p) {
            super(p, CentralBlockEntity.class, () -> HeroeBlockEntities.CENTRAL.get(), Block.box(0, 0, 0, 16, 16, 16));
        }

        @Override
        protected void onRemove(BlockState st, Level l, BlockPos pos, BlockState nuevo, boolean mueve) {
            if (!st.is(nuevo.getBlock()) && l.getBlockEntity(pos) instanceof CentralBlockEntity be)
                be.alRomper();
            super.onRemove(st, l, pos, nuevo, mueve);
        }
    }

    public static final BlockEntry<PlataformaBlock> PLATAFORMA = VoltajeHeroe.REGISTRATE.block("plataforma_montaje", PlataformaBlock::new).properties(HeroeBlocks::mando).item().build().register();
    public static final BlockEntry<VitrinaBlock> VITRINA = VoltajeHeroe.REGISTRATE.block("vitrina_traje", VitrinaBlock::new)
            .properties(p -> p.mapColor(MapColor.METAL).strength(2, 6).sound(SoundType.METAL).noOcclusion().lightLevel(st -> st.getValue(VitrinaBlock.ACTIVA) ? 11 : 4).isViewBlocking((st, l, pos) -> false).isSuffocating((st, l, pos) -> false)).item().build()
            .register();
    public static final BlockEntry<CentralBlock> CENTRAL = VoltajeHeroe.REGISTRATE.block("central_emergencias", CentralBlock::new).properties(HeroeBlocks::mando).item().build().register();
    public static final BlockEntry<EstatuaBlock> ESTATUA = VoltajeHeroe.REGISTRATE.block("estatua_heroe", EstatuaBlock::new).properties(p -> p.mapColor(MapColor.GOLD).strength(2, 6).sound(SoundType.METAL).noOcclusion())
            .item(net.minecraft.world.item.BlockItem::new).properties(p -> p.rarity(Rarity.RARE)).build().register();

    public static List<BlockEntry<?>> todos() {
        return List.of(PLATAFORMA, VITRINA, CENTRAL, ESTATUA);
    }

    private static Properties mando(Properties p) {
        return p.mapColor(MapColor.METAL).strength(3, 6).sound(SoundType.METAL).noOcclusion().lightLevel(st -> st.getValue(AparatoBlock.ACTIVA) ? 9 : 3).isViewBlocking((BlockState st, net.minecraft.world.level.BlockGetter l, BlockPos pos) -> false);
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
