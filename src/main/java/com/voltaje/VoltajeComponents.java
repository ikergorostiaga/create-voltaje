package com.voltaje;

import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Datos que se guardan dentro de los objetos (la energía de la batería portátil y del taladro). */
public class VoltajeComponents {

    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Voltaje.MOD_ID);

    public static final Supplier<DataComponentType<Integer>> ENERGIA = COMPONENTS.registerComponentType("energia",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    public static final Supplier<DataComponentType<Boolean>> ACTIVA = COMPONENTS.registerComponentType("activa",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
}
