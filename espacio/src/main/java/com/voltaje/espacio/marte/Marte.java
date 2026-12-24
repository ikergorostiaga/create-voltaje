package com.voltaje.espacio.marte;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** La dimensión de Marte y lo que hay que saber de ella. */
public final class Marte {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("marte"));
    /** La arena roja: donde las tormentas levantan polvo. */
    public static final TagKey<Block> ARENA = BlockTags.create(VoltajeEspacio.rl("arena_marciana"));

    private Marte() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }
}
