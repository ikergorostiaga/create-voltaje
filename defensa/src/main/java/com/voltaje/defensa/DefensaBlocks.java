package com.voltaje.defensa;

import java.util.function.Supplier;

import com.tterrag.registrate.util.entry.BlockEntry;
import com.voltaje.defensa.barrera.AlambradaBlock;
import com.voltaje.defensa.barrera.MinaBlock;
import com.voltaje.defensa.barrera.MinaElectricaBlock;
import com.voltaje.defensa.barrera.MuroBlindadoBlock;
import com.voltaje.defensa.barrera.PuertaBlindadaBlock;
import com.voltaje.defensa.fabrica.FabricaBlock;
import com.voltaje.defensa.gui.TipoDefensa;
import com.voltaje.defensa.mando.CentroMandoBlockEntity;
import com.voltaje.defensa.nucleo.NucleoBlock;
import com.voltaje.defensa.radar.RadarBaseBlockEntity;
import com.voltaje.defensa.torreta.AmetralladoraBlockEntity;
import com.voltaje.defensa.torreta.AntiaereaBlockEntity;
import com.voltaje.defensa.torreta.CriogenicaBlockEntity;
import com.voltaje.defensa.torreta.LanzallamasBlockEntity;
import com.voltaje.defensa.torreta.MorteroBlockEntity;
import com.voltaje.defensa.torreta.TorretaBase;
import com.voltaje.defensa.torreta.TorretaDefensaBlock;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.granja.MaquinaGranjaBlock;

import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.VoxelShape;

public class DefensaBlocks {

    // ---------------------------------------------------------------- núcleo y mandos

    public static final BlockEntry<NucleoBlock> NUCLEO = VoltajeDefensa.REGISTRATE
            .block("nucleo_base", p -> new NucleoBlock(p, () -> DefensaBlockEntities.NUCLEO.get()))
            // las explosiones no lo rompen: le quitan vida
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(5f, 3_600_000f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 14 : 8).pushReaction(PushReaction.BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<BloqueDefensa<RadarBaseBlockEntity>> RADAR_BASE = aparato("radar_base", RadarBaseBlockEntity.class,
            () -> DefensaBlockEntities.RADAR_BASE.get(), Block.box(1, 0, 1, 15, 14, 15), 6);

    public static final BlockEntry<BloqueDefensa<CentroMandoBlockEntity>> CENTRO_MANDO = aparato("centro_mando", CentroMandoBlockEntity.class,
            () -> DefensaBlockEntities.CENTRO_MANDO.get(), null, 9);

    // ---------------------------------------------------------------- torretas

    public static final BlockEntry<TorretaDefensaBlock<AmetralladoraBlockEntity>> AMETRALLADORA = torreta("torreta_ametralladora",
            AmetralladoraBlockEntity.class, () -> DefensaBlockEntities.AMETRALLADORA.get(), TipoDefensa.AMETRALLADORA);
    public static final BlockEntry<TorretaDefensaBlock<LanzallamasBlockEntity>> LANZALLAMAS = torreta("torreta_lanzallamas",
            LanzallamasBlockEntity.class, () -> DefensaBlockEntities.LANZALLAMAS.get(), TipoDefensa.LANZALLAMAS);
    public static final BlockEntry<TorretaDefensaBlock<MorteroBlockEntity>> MORTERO = torreta("torreta_mortero",
            MorteroBlockEntity.class, () -> DefensaBlockEntities.MORTERO.get(), TipoDefensa.MORTERO);
    public static final BlockEntry<TorretaDefensaBlock<CriogenicaBlockEntity>> CRIOGENICA = torreta("torreta_criogenica",
            CriogenicaBlockEntity.class, () -> DefensaBlockEntities.CRIOGENICA.get(), TipoDefensa.CRIOGENICA);
    public static final BlockEntry<TorretaDefensaBlock<AntiaereaBlockEntity>> ANTIAEREA = torreta("torreta_antiaerea",
            AntiaereaBlockEntity.class, () -> DefensaBlockEntities.ANTIAEREA.get(), TipoDefensa.ANTIAEREA);

    public static final BlockEntry<FabricaBlock> FABRICA = VoltajeDefensa.REGISTRATE
            .block("fabrica_municion", p -> new FabricaBlock(p, () -> DefensaBlockEntities.FABRICA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(3f, 6f).sound(SoundType.METAL)
                    .lightLevel(MaquinaGranjaBlock::luz).requiresCorrectToolForDrops())
            .item().build()
            .register();

    // ---------------------------------------------------------------- barreras

    public static final BlockEntry<MuroBlindadoBlock> MURO = VoltajeDefensa.REGISTRATE
            .block("muro_blindado", MuroBlindadoBlock::new)
            // resistencia baja a propósito: así las explosiones le "llegan" y BarreraEventos las convierte en grietas
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(8f, 6f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<PuertaBlindadaBlock> PUERTA = VoltajeDefensa.REGISTRATE
            .block("puerta_blindada", PuertaBlindadaBlock::new)
            .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(12f, 1200f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                    .pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops())
            .item(DoubleHighBlockItem::new).build()
            .register();

    public static final BlockEntry<AlambradaBlock> ALAMBRADA = VoltajeDefensa.REGISTRATE
            .block("alambrada_electrica", p -> new AlambradaBlock(p, () -> DefensaBlockEntities.ALAMBRADA.get()))
            .properties(p -> p.mapColor(MapColor.METAL).strength(3f, 8f).sound(SoundType.CHAIN).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).requiresCorrectToolForDrops())
            .item().build()
            .register();

    public static final BlockEntry<MinaBlock> MINA_EXPLOSIVA = mina("mina_explosiva", false);
    public static final BlockEntry<MinaBlock> MINA_HUMO = mina("mina_humo", true);

    public static final BlockEntry<MinaElectricaBlock> MINA_ELECTRICA = VoltajeDefensa.REGISTRATE
            .block("mina_electrica", p -> new MinaElectricaBlock(p, () -> DefensaBlockEntities.MINA_ELECTRICA.get()))
            .properties(p -> p.mapColor(MapColor.COLOR_CYAN).strength(1f, 6f).sound(SoundType.METAL).noOcclusion()
                    .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? 4 : 0).pushReaction(PushReaction.DESTROY))
            .item().build()
            .register();

    // ---------------------------------------------------------------- ayudas

    private static <T extends TorretaBase> BlockEntry<TorretaDefensaBlock<T>> torreta(String nombre, Class<T> clase,
            Supplier<BlockEntityType<? extends T>> tipo, TipoDefensa gui) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new TorretaDefensaBlock<T>(p, clase, tipo, gui))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(4f, 12f).sound(SoundType.NETHERITE_BLOCK).noOcclusion()
                        .lightLevel(st -> st.getValue(MaquinaGranjaBlock.ACTIVA) ? 5 : 0).requiresCorrectToolForDrops())
                .item().build()
                .register();
    }

    private static <T extends BlockEntity> BlockEntry<BloqueDefensa<T>> aparato(String nombre, Class<T> clase,
            Supplier<BlockEntityType<? extends T>> tipo, VoxelShape forma, int luz) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new BloqueDefensa<T>(p, clase, tipo, forma))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(3f, 8f).sound(SoundType.METAL).noOcclusion()
                        .lightLevel(st -> st.getValue(BloqueConBE.ACTIVA) ? luz : 0).requiresCorrectToolForDrops())
                .item().build()
                .register();
    }

    private static BlockEntry<MinaBlock> mina(String nombre, boolean humo) {
        return VoltajeDefensa.REGISTRATE
                .block(nombre, p -> new MinaBlock(p, humo))
                .properties(p -> p.mapColor(MapColor.COLOR_GRAY).strength(0.5f, 6f).sound(SoundType.METAL).noOcclusion().noCollission()
                        .pushReaction(PushReaction.DESTROY))
                .item().build()
                .register();
    }

    /** Se llama desde la clase principal para que Java cargue esta clase. */
    public static void register() {
    }
}
