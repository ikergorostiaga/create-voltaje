package com.voltaje.defensa.barrera;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.properties.BlockSetType;

/** Puerta blindada: se abre con la mano (los monstruos no saben) y no hay explosión que la tire. */
public class PuertaBlindadaBlock extends DoorBlock {

    public static final BlockSetType TIPO = BlockSetType.register(new BlockSetType("voltaje_defensa:blindada", true, false, false,
            BlockSetType.PressurePlateSensitivity.EVERYTHING, SoundType.NETHERITE_BLOCK,
            SoundEvents.IRON_DOOR_CLOSE, SoundEvents.IRON_DOOR_OPEN, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundEvents.IRON_TRAPDOOR_OPEN,
            SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF, SoundEvents.METAL_PRESSURE_PLATE_CLICK_ON,
            SoundEvents.STONE_BUTTON_CLICK_OFF, SoundEvents.STONE_BUTTON_CLICK_ON));

    public PuertaBlindadaBlock(Properties properties) {
        super(TIPO, properties);
    }
}
