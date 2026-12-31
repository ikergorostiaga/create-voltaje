package com.voltaje.infeccion.foco;

import org.jetbrains.annotations.Nullable;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/** En qué se convierte cada bloque cuando lo alcanza la infección. Solo cambia lo natural: lo que construye la gente se queda como está. */
public final class Transformar {

    /** El suelo que se vuelve biomasa. */
    public static final TagKey<Block> SUELO = TagKey.create(Registries.BLOCK, VoltajeInfeccion.rl("se_infecta"));
    /** Las paredes y el suelo de los laboratorios: solo se los come la infección que nace dentro. */
    public static final TagKey<Block> LABORATORIO = TagKey.create(Registries.BLOCK, VoltajeInfeccion.rl("laboratorio"));
    /** Los bloques de la infección: los que se quitan al curar. */
    public static final TagKey<Block> INFECCION = TagKey.create(Registries.BLOCK, VoltajeInfeccion.rl("infeccion"));

    private Transformar() {
    }

    @Nullable
    public static BlockState en(BlockState st, boolean laboratorio) {
        if (st.is(INFECCION) || st.isAir() || st.hasBlockEntity())
            return null;
        if (st.is(SUELO) || laboratorio && st.is(LABORATORIO))
            return InfeccionBlocks.BIOMASA.getDefaultState();
        if (st.is(BlockTags.LOGS))
            return InfeccionBlocks.MADERA.getDefaultState().setValue(RotatedPillarBlock.AXIS, st.hasProperty(RotatedPillarBlock.AXIS) ? st.getValue(RotatedPillarBlock.AXIS) : net.minecraft.core.Direction.Axis.Y);
        if (st.is(BlockTags.LEAVES))
            return InfeccionBlocks.MEMBRANA.getDefaultState();
        return null;
    }

    /** Si encima de un bloque infectado puede crecer algo: hay aire, hierba o una flor. */
    public static boolean hueco(BlockState st) {
        return st.isAir() || st.getFluidState().isEmpty() && !st.is(INFECCION) && !st.hasBlockEntity() && (st.canBeReplaced() || st.is(BlockTags.FLOWERS) || st.is(BlockTags.SAPLINGS));
    }

    /** Lo que crece encima: casi siempre venas, a veces un tentáculo, una pústula o un saco. */
    public static BlockState encima(RandomSource r, int etapa) {
        int n = r.nextInt(100);
        if (n < 62)
            return InfeccionBlocks.VENAS.getDefaultState();
        if (n < 84)
            return InfeccionBlocks.TENTACULO.getDefaultState();
        if (n < 95 || etapa < 2)
            return InfeccionBlocks.PUSTULA.getDefaultState();
        return InfeccionBlocks.SACO.getDefaultState();
    }

    /** Si le da el aire por algún lado: la infección va por la superficie. */
    public static boolean alAire(LevelReader l, BlockPos p) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (var d : net.minecraft.core.Direction.values()) {
            q.setWithOffset(p, d);
            BlockState st = l.getBlockState(q);
            if (!st.isSolidRender(l, q) && !(st.is(INFECCION) && st.isCollisionShapeFullBlock(l, q)))
                return true;
        }
        return false;
    }
}
