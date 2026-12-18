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

    /** El modo de la varita de construcción (0 superficie, 1 3x3, 2 5x5, 3 línea). */
    public static final Supplier<DataComponentType<Integer>> MODO = COMPONENTS.registerComponentType("modo",
            b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    /** A qué terminal de la red está unido el mando inalámbrico (v0.16). */
    public static final Supplier<DataComponentType<net.minecraft.core.GlobalPos>> VINCULO = COMPONENTS.registerComponentType("vinculo",
            b -> b.persistent(net.minecraft.core.GlobalPos.CODEC).networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC));

    /** Si el casco eléctrico lleva el módulo comedero (v0.17). */
    public static final Supplier<DataComponentType<Boolean>> COMEDERO = COMPONENTS.registerComponentType("comedero",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** Las máquinas que vigila la tableta (v0.17). */
    public static final Supplier<DataComponentType<java.util.List<net.minecraft.core.GlobalPos>>> ENLACES = COMPONENTS.registerComponentType("enlaces",
            b -> b.persistent(net.minecraft.core.GlobalPos.CODEC.listOf())
                    .networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC.apply(ByteBufCodecs.list())));

    /** v0.18: el casco eléctrico con minimapa. */
    public static final Supplier<DataComponentType<Boolean>> MINIMAPA = COMPONENTS.registerComponentType("minimapa",
            b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    /** v0.18: el punto al que vuelve la baliza de regreso. */
    public static final Supplier<DataComponentType<net.minecraft.core.GlobalPos>> PUNTO = COMPONENTS.registerComponentType("punto",
            b -> b.persistent(net.minecraft.core.GlobalPos.CODEC).networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC));

    /** v0.18: el líquido que lleva la bomba de mano. */
    public static final Supplier<DataComponentType<net.neoforged.neoforge.fluids.SimpleFluidContent>> LIQUIDO = COMPONENTS.registerComponentType("liquido",
            b -> b.persistent(net.neoforged.neoforge.fluids.SimpleFluidContent.CODEC)
                    .networkSynchronized(net.neoforged.neoforge.fluids.SimpleFluidContent.STREAM_CODEC));
}
