package com.voltaje.espacio.luna;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** La dimensión de la Luna y lo que hay que saber de ella. */
public final class Luna {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("luna"));
    /** Lo que forma el suelo de la Luna: solo esto rompen los meteoritos. */
    public static final TagKey<Block> SUELO = BlockTags.create(VoltajeEspacio.rl("suelo_lunar"));
    /** Donde quedan marcadas las pisadas. */
    public static final TagKey<Block> POLVO = BlockTags.create(VoltajeEspacio.rl("polvo_lunar"));

    private Luna() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }
}
