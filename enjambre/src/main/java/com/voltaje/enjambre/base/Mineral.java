package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que sabe buscar la raíz: dónde lo hay, lo que cuesta sacarlo de lo hondo y de qué color es. */
public enum Mineral {
    TODO(0xE2DED6, "ores", "minecraft:iron_ore", 0, 1),
    PIEDRA(0x8C8C92, null, "minecraft:cobblestone", 0, 0.25f),
    CARBON(0x4A4A52, "ores/coal", "minecraft:coal_ore", 30, 1),
    COBRE(0xE8875A, "ores/copper", "minecraft:copper_ore", 22, 1),
    HIERRO(0xE8C0A0, "ores/iron", "minecraft:iron_ore", 22, 1.2f),
    ZINC(0xB8D8B0, "ores/zinc", "create:zinc_ore", 14, 1.3f),
    REDSTONE(0xFF3A2A, "ores/redstone", "minecraft:redstone_ore", 12, 1.6f),
    LAPIS(0x3A64E8, "ores/lapis", "minecraft:lapis_ore", 7, 2),
    ORO(0xFFD84A, "ores/gold", "minecraft:gold_ore", 7, 2.5f),
    LITIO(0xF0B8D0, "ores/litio", "voltaje:mineral_litio", 7, 2.5f),
    URANIO(0x7CF04A, "ores/uranio", "voltaje:mineral_uranio", 3, 5),
    ESMERALDA(0x3AE87A, "ores/emerald", "minecraft:emerald_ore", 1, 10),
    DIAMANTE(0x6AF0F0, "ores/diamond", "minecraft:diamond_ore", 1, 10),
    CUARZO(0xF4ECE4, "ores/quartz", "minecraft:nether_quartz_ore", 0, 1.3f),
    NETHERITA(0x8A6A5A, "ores/netherite_scrap", "minecraft:ancient_debris", 0, 0);

    public static final Mineral[] TODOS = values();

    public final int color;
    @Nullable
    public final TagKey<Block> donde;
    private final ResourceLocation muestra;
    /** Cuántas papeletas tiene al sacar lo que salga, y cuánto cuesta arrancarlo de lo hondo (0, no se puede). */
    private final int suerte;
    public final float duro;

    Mineral(int color, @Nullable String donde, String muestra, int suerte, float duro) {
        this.color = color;
        this.donde = donde == null ? null : TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", donde));
        this.muestra = ResourceLocation.parse(muestra);
        this.suerte = suerte;
        this.duro = duro;
    }

    public static Mineral de(int i) {
        return TODOS[Math.clamp(i, 0, TODOS.length - 1)];
    }

    public Block bloque() {
        return BuiltInRegistries.BLOCK.get(muestra);
    }

    public ItemStack pila() {
        return new ItemStack(this == TODO ? Blocks.RAW_IRON_BLOCK : this == NETHERITA ? Blocks.ANCIENT_DEBRIS : bloque());
    }

    public Component texto() {
        return Component.translatable("mineral.voltaje_enjambre." + name().toLowerCase(Locale.ROOT));
    }

    public boolean vale(BlockState st) {
        return donde != null && (st.is(donde) || this == TODO && st.is(Blocks.ANCIENT_DEBRIS) || this == NETHERITA && st.is(Blocks.ANCIENT_DEBRIS));
    }

    /** De qué mineral es ese bloque. */
    public static Mineral de(BlockState st) {
        for (Mineral m : TODOS)
            if (m != TODO && m.vale(st))
                return m;
        return TODO;
    }

    private static boolean infierno(Level l) {
        return l.dimension() == Level.NETHER;
    }

    /** ¿Lo hay en lo hondo de ese mundo, aunque no se vea ninguna veta cerca? */
    public boolean hondo(Level l) {
        if (this == PIEDRA || this == TODO && l.dimension() != Level.END)
            return true;
        if (duro <= 0 || l.dimension() == Level.END)
            return false;
        return infierno(l) ? this == CUARZO || this == ORO : this != CUARZO;
    }

    /** Lo que sale de lo hondo cuando vale todo. */
    public Mineral saca(Level l, RandomSource r) {
        if (this != TODO)
            return this;
        if (infierno(l))
            return r.nextInt(4) == 0 ? ORO : CUARZO;
        List<Mineral> ms = new ArrayList<>();
        int n = 0;
        for (Mineral m : TODOS)
            if (m.suerte > 0 && m.bloque() != Blocks.AIR) {
                ms.add(m);
                n += m.suerte;
            }
        n = r.nextInt(n);
        for (Mineral m : ms)
            if ((n -= m.suerte) < 0)
                return m;
        return HIERRO;
    }

    /** Lo que queda en el sitio cuando se lo llevan: la roca de alrededor. */
    public static BlockState roca(Level l, BlockState mena) {
        String id = BuiltInRegistries.BLOCK.getKey(mena.getBlock()).getPath();
        if (id.contains("deepslate") || id.contains("profundo"))
            return Blocks.DEEPSLATE.defaultBlockState();
        if (l.dimension() == Level.NETHER || id.contains("nether") || id.contains("debris"))
            return Blocks.NETHERRACK.defaultBlockState();
        return (l.dimension() == Level.END ? Blocks.END_STONE : Blocks.STONE).defaultBlockState();
    }
}
