package com.voltaje.jurasico.dino;

import java.util.function.IntFunction;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.voltaje.jurasico.JurasicoRegistro;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.EntityType;

/** Los nueve dinosaurios (y los dos que no lo son del todo). Las medidas, en bloques, son las de uno adulto. */
public enum Especie implements StringRepresentable {

    TREX("trex", Dieta.CARNE, 2.5f, 4.7f, 1.7f, 180, 18, 0.3f, 6, 4.65f, 1.05f, 1, 0x7A5B3B, 160, "Rugido", "todo lo que tiene delante sale corriendo"),
    RAPTOR("raptor", Dieta.CARNE, 0.95f, 1.75f, 1.05f, 44, 8, 0.36f, 2, 1.42f, 0.35f, 1, 0x4E8A80, 60, "Salto", "se lanza sobre su presa"),
    DILOFOSAURIO("dilofosaurio", Dieta.CARNE, 1.05f, 2.2f, 1.1f, 50, 7, 0.32f, 2, 1.85f, 0.45f, 1, 0x74963F, 70, "Escupitajo", "veneno que ciega"),
    TRICERATOPS("triceratops", Dieta.PLANTAS, 2.4f, 2.9f, 1.35f, 130, 13, 0.24f, 4, 2.85f, 0.5f, 2, 0x838A72, 120, "Embestida", "corre y se lleva todo por delante"),
    ESTEGOSAURIO("estegosaurio", Dieta.PLANTAS, 2.3f, 3.2f, 1.35f, 110, 11, 0.21f, 4, 2.5f, 1.05f, 1, 0x7C924C, 80, "Coletazo", "barre todo lo que tiene alrededor"),
    ANQUILOSAURIO("anquilosaurio", Dieta.PLANTAS, 2.3f, 1.9f, 1.25f, 140, 12, 0.19f, 4, 1.95f, 0.4f, 1, 0x84704E, 50, "Mazazo", "rompe la piedra que tiene delante"),
    BRAQUIOSAURIO("braquiosaurio", Dieta.PLANTAS, 3.6f, 6.2f, 1.9f, 300, 16, 0.19f, 9, 6.05f, 1.2f, 3, 0x8094A2, 140, "Pisotón", "la tierra tiembla y todos saltan"),
    PTERANODON("pteranodon", Dieta.PESCADO, 1.5f, 1.6f, 1.25f, 46, 7, 0.24f, 2, 1.55f, 0.05f, 1, 0x9A8264, 50, "Picado", "un acelerón en el aire"),
    MOSASAURIO("mosasaurio", Dieta.PESCADO, 2.7f, 1.9f, 1.6f, 200, 17, 0.24f, 6, 1.75f, 0.9f, 1, 0x3C7A90, 80, "Salto del agua", "sale del agua con la boca abierta");

    public static final Codec<Especie> CODEC = StringRepresentable.fromEnum(Especie::values);
    private static final IntFunction<Especie> POR_NUMERO = ByIdMap.continuous(Especie::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
    public static final StreamCodec<ByteBuf, Especie> STREAM_CODEC = ByteBufCodecs.idMapper(POR_NUMERO, Especie::ordinal);

    public final String id, poder, detalle;
    public final Dieta dieta;
    /** Ancho y alto de su caja; escala: lo que se agranda el modelo; espalda y delante: dónde va sentado el primero. */
    public final float ancho, alto, escala, velocidad, espalda, delante;
    public final int vida, dano, dardos, plazas, color, espera;

    Especie(String id, Dieta dieta, float ancho, float alto, float escala, int vida, int dano, float velocidad, int dardos, float espalda, float delante, int plazas, int color, int espera,
            String poder, String detalle) {
        this.id = id;
        this.dieta = dieta;
        this.ancho = ancho;
        this.alto = alto;
        this.escala = escala;
        this.vida = vida;
        this.dano = dano;
        this.velocidad = velocidad;
        this.dardos = dardos;
        this.espalda = espalda;
        this.delante = delante;
        this.plazas = plazas;
        this.color = color;
        this.espera = espera;
        this.poder = poder;
        this.detalle = detalle;
    }

    public boolean carnivoro() {
        return dieta != Dieta.PLANTAS;
    }

    public boolean nada() {
        return this == MOSASAURIO;
    }

    public boolean vuela() {
        return this == PTERANODON;
    }

    /** Los que hacen temblar el suelo al andar. */
    public boolean pesado() {
        return ancho > 2.2f && !nada();
    }

    public EntityType<DinoEntity> tipo() {
        return JurasicoRegistro.DINOS.get(this).get();
    }

    /** La de ese bicho, o null si no es un dinosaurio. */
    @Nullable
    public static Especie de(EntityType<?> t) {
        for (Especie e : values())
            if (JurasicoRegistro.DINOS.get(e).get() == t)
                return e;
        return null;
    }

    public MutableComponent nombre() {
        return Component.translatable("entity.voltaje_jurasico." + id);
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
