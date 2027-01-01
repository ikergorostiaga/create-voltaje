package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.annotation.Nullable;

import com.voltaje.enjambre.VoltajeEnjambre;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.TagsUpdatedEvent;

/** Lo que alimenta cada cosa: la masa que da y la materia que deja. Casi todo va por etiquetas, para que valgan también las cosas de otros mods. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID)
public final class Alimento {

    /** Lo que se saca de una unidad. Sin materia, solo da masa. */
    public record Da(float masa, @Nullable Materia materia, int cuanta) {
    }

    /** Una regla: las etiquetas (con #) o los objetos a los que se aplica. */
    public record Regla(List<String> quienes, Da da) {
        boolean vale(ItemStack s) {
            for (String q : quienes)
                if (q.startsWith("#") ? s.is(etiqueta(q.substring(1))) : BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(q))
                    return true;
            return false;
        }
    }

    public static final List<Regla> REGLAS = new ArrayList<>();
    private static final Map<Item, Optional<Da>> SABIDO = new HashMap<>();
    private static final Map<String, TagKey<Item>> ETIQUETAS = new HashMap<>();

    static {
        r(Materia.ALEACION, 1, 12, "voltaje_enjambre:aleacion_viva");
        r(Materia.ALEACION, 0, 2, "voltaje_enjambre:nanites");
        metal(Materia.HIERRO, "iron", "minecraft:chain", "minecraft:iron_bars", "minecraft:iron_door", "minecraft:iron_trapdoor", "minecraft:bucket", "minecraft:shears", "minecraft:rail");
        r(Materia.HIERRO, 5, 15, "minecraft:cauldron", "minecraft:minecart", "minecraft:hopper");
        r(Materia.HIERRO, 20, 50, "minecraft:anvil", "minecraft:chipped_anvil", "minecraft:damaged_anvil");
        metal(Materia.COBRE, "copper", "minecraft:lightning_rod");
        r(Materia.COBRE, 4, 10, "minecraft:copper_block", "minecraft:exposed_copper", "minecraft:weathered_copper", "minecraft:oxidized_copper", "minecraft:cut_copper", "minecraft:waxed_copper_block");
        metal(Materia.ORO, "gold", "minecraft:clock", "minecraft:golden_apple");
        metal(Materia.ACERO, "steel");
        metal(Materia.HIERRO, "zinc");
        metal(Materia.ORO, "brass");
        metal(Materia.ACERO, "tungsten");
        metal(Materia.ACERO, "titanium");
        metal(Materia.NETHERITA, "netherite");
        r(Materia.NETHERITA, 1, 16, "minecraft:ancient_debris", "minecraft:netherite_scrap");
        r(Materia.REDSTONE, 9, 14, "#c:storage_blocks/redstone");
        r(Materia.REDSTONE, 6, 8, "#c:ores/redstone");
        r(Materia.REDSTONE, 1, 1.6f, "#c:dusts/redstone", "minecraft:redstone_torch", "minecraft:repeater", "minecraft:comparator");
        r(Materia.DIAMANTE, 9, 60, "#c:storage_blocks/diamond");
        r(Materia.DIAMANTE, 2, 14, "#c:ores/diamond");
        r(Materia.DIAMANTE, 1, 8, "#c:gems/diamond");
        r(Materia.CARBON, 9, 20, "#c:storage_blocks/coal");
        r(Materia.CARBON, 2, 5, "#c:ores/coal");
        r(Materia.CARBON, 1, 2.5f, "#minecraft:coals");
        r(Materia.CRISTAL, 9, 20, "#c:storage_blocks/lapis", "#c:storage_blocks/emerald");
        r(Materia.CRISTAL, 6, 8, "#c:ores/lapis");
        r(Materia.CRISTAL, 2, 6, "#c:ores/quartz", "#c:ores/emerald", "minecraft:amethyst_cluster");
        r(Materia.CRISTAL, 4, 6, "minecraft:amethyst_block", "minecraft:budding_amethyst", "minecraft:quartz_block", "minecraft:sea_lantern", "minecraft:prismarine");
        r(Materia.CRISTAL, 1, 2, "#c:gems", "#c:glass_blocks", "minecraft:prismarine_shard", "minecraft:prismarine_crystals", "#c:dusts/glowstone", "minecraft:glowstone");
        r(Materia.SLIME, 9, 20, "minecraft:slime_block");
        r(Materia.SLIME, 2, 4, "minecraft:honey_block", "minecraft:honey_bottle", "minecraft:sponge", "minecraft:wet_sponge");
        r(Materia.SLIME, 1, 2.5f, "minecraft:slime_ball", "minecraft:honeycomb");
        r(Materia.OBSIDIANA, 1, 5, "#c:obsidians", "minecraft:crying_obsidian");
        r(Materia.FUEGO, 3, 6, "minecraft:blaze_rod", "minecraft:lava_bucket", "minecraft:fire_charge");
        r(Materia.FUEGO, 1, 2, "minecraft:magma_block", "minecraft:magma_cream", "minecraft:blaze_powder", "minecraft:shroomlight", "minecraft:gunpowder", "minecraft:campfire");
        r(Materia.ENDER, 1, 5, "#c:ender_pearls", "minecraft:ender_eye", "minecraft:chorus_fruit", "minecraft:popped_chorus_fruit");
        r(Materia.ENDER, 1, 2, "#c:end_stones", "minecraft:purpur_block", "minecraft:end_stone_bricks");
        r(Materia.ORGANICO, 2, 3, "#minecraft:logs", "minecraft:hay_block", "minecraft:dried_kelp_block", "minecraft:pumpkin", "minecraft:melon");
        r(Materia.ORGANICO, 1, 1, "#minecraft:planks", "#minecraft:wool", "#minecraft:saplings", "#minecraft:flowers", "#c:leathers", "#c:bones", "#c:strings", "#c:feathers", "#c:mushrooms", "minecraft:rotten_flesh", "minecraft:spider_eye");
        r(Materia.ORGANICO, 1, 0.6f, "#minecraft:leaves", "#c:seeds", "#c:rods/wooden", "minecraft:short_grass", "minecraft:fern", "minecraft:tall_grass", "minecraft:vine", "minecraft:cactus", "minecraft:sugar_cane", "minecraft:kelp",
                "minecraft:moss_block", "minecraft:moss_carpet", "minecraft:paper", "minecraft:book");
    }

    private Alimento() {
    }

    private static void r(Materia m, int n, float masa, String... q) {
        REGLAS.add(new Regla(List.of(q), new Da(masa, n == 0 ? null : m, n)));
    }

    /** Un metal en todas sus formas, y las cosas hechas de él que valen por un lingote. */
    private static void metal(Materia m, String id, String... mas) {
        float k = m == Materia.NETHERITA ? 6 : m == Materia.ACERO ? 1.5f : 1;
        r(m, 9, 24 * k, "#c:storage_blocks/" + id, "#c:storage_blocks/raw_" + id);
        r(m, 2, 6 * k, "#c:ores/" + id);
        List<String> q = new ArrayList<>(List.of("#c:ingots/" + id, "#c:raw_materials/" + id, "#c:plates/" + id, "#c:dusts/" + id));
        q.addAll(List.of(mas));
        r(m, 1, 3 * k, q.toArray(String[]::new));
        r(m, 0, 0.4f * k, "#c:nuggets/" + id);
    }

    static TagKey<Item> etiqueta(String id) {
        return ETIQUETAS.computeIfAbsent(id, x -> ItemTags.create(ResourceLocation.parse(x)));
    }

    /** Lo que da una unidad de ese objeto; nada si no le sirve. */
    @Nullable
    public static Da de(ItemStack s) {
        return s.isEmpty() ? null : SABIDO.computeIfAbsent(s.getItem(), i -> Optional.ofNullable(calcular(new ItemStack(i)))).orElse(null);
    }

    @Nullable
    private static Da calcular(ItemStack s) {
        for (Regla r : REGLAS)
            if (r.vale(s))
                return r.da();
        var come = s.get(DataComponents.FOOD);
        if (come != null)
            return new Da(1 + come.nutrition() * 1.5f, Materia.ORGANICO, Math.max(1, come.nutrition() / 2));
        if (s.getItem() instanceof TieredItem t)
            return deNivel(t.getTier());
        if (s.getItem() instanceof ArmorItem a)
            return deArmadura(a.getMaterial());
        if (s.getItem() instanceof BlockItem b)
            return deBloque(b.getBlock().defaultBlockState(), BuiltInRegistries.ITEM.getKey(b).getNamespace());
        return null;
    }

    private static Da deNivel(Tier t) {
        return t == Tiers.WOOD ? new Da(2, Materia.ORGANICO, 1) : t == Tiers.STONE ? new Da(3, Materia.PIEDRA, 2) : t == Tiers.GOLD ? new Da(5, Materia.ORO, 2) : t == Tiers.DIAMOND ? new Da(14, Materia.DIAMANTE, 2)
                : t == Tiers.NETHERITE ? new Da(30, Materia.NETHERITA, 1) : new Da(5, Materia.HIERRO, 2);
    }

    private static Da deArmadura(Holder<ArmorMaterial> m) {
        return m.value() == ArmorMaterials.LEATHER.value() ? new Da(4, Materia.ORGANICO, 4) : m.value() == ArmorMaterials.GOLD.value() ? new Da(12, Materia.ORO, 5) : m.value() == ArmorMaterials.DIAMOND.value() ? new Da(40, Materia.DIAMANTE, 5)
                : m.value() == ArmorMaterials.NETHERITE.value() ? new Da(50, Materia.NETHERITA, 1) : new Da(12, Materia.HIERRO, 5);
    }

    @Nullable
    private static Da deBloque(BlockState st, String mod) {
        boolean pico = st.is(BlockTags.MINEABLE_WITH_PICKAXE);
        if (pico && mod.startsWith("voltaje"))
            return new Da(6, Materia.ACERO, 2);
        if (pico && mod.equals("create"))
            return new Da(3, Materia.HIERRO, 1);
        if (pico)
            return new Da(1.5f, Materia.PIEDRA, 1);
        if (st.is(BlockTags.MINEABLE_WITH_SHOVEL))
            return new Da(0.8f, null, 0);
        if (st.is(BlockTags.MINEABLE_WITH_AXE) || st.is(BlockTags.MINEABLE_WITH_HOE))
            return new Da(1, Materia.ORGANICO, 1);
        return null;
    }

    /** Lo que da un bloque puesto en el mundo. Lo que no se sabe qué es, algo de polvo. */
    public static Da de(BlockState st) {
        ItemStack s = new ItemStack(st.getBlock().asItem());
        Da d = s.is(Items.AIR) ? deBloque(st, BuiltInRegistries.BLOCK.getKey(st.getBlock()).getNamespace()) : de(s);
        return d == null ? new Da(0.3f, null, 0) : d;
    }

    @SubscribeEvent
    public static void alCambiarEtiquetas(TagsUpdatedEvent event) {
        SABIDO.clear();
    }
}
