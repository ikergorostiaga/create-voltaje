package com.voltaje.cocina.carta;

import java.util.function.Supplier;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.CropBlock;

/** Una planta del huerto: crece en tierra arada, como el trigo. */
public class CultivoBlock extends CropBlock {

    private final Supplier<? extends Item> semilla;

    public CultivoBlock(Properties p, Supplier<? extends Item> semilla) {
        super(p);
        this.semilla = semilla;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return semilla.get();
    }
}
