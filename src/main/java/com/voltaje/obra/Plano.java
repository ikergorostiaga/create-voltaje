package com.voltaje.obra;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.contraption.BlockMovementChecks;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.utility.BlockHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

/** Un edificio copiado: su tamaño y qué bloque va en cada sitio. */
public final class Plano {

    /** Lo que hace falta para poner un bloque. Exacto: también tiene que tener los mismos dibujos, nombre... (un estandarte) */
    public record Necesita(ItemStack stack, boolean exacto) {
        boolean vale(ItemStack s) {
            return exacto ? ItemStack.isSameItemSameComponents(stack, s) : ItemStack.isSameItem(stack, s);
        }
    }

    public final Vec3i tam;
    /** El 0 siempre es aire. */
    public final List<BlockState> paleta;
    /** Por capas de abajo arriba, y en cada una por filas. */
    public final int[] bloques;
    private final Map<Integer, CompoundTag> datos = new HashMap<>();
    private final Map<Integer, List<Necesita>> aparte = new HashMap<>();
    private final Map<Integer, List<Necesita>> deSiempre = new HashMap<>();
    private final Map<Integer, Boolean> fragiles = new HashMap<>();

    private Plano(Vec3i tam, List<BlockState> paleta, int[] bloques) {
        this.tam = tam;
        this.paleta = paleta;
        this.bloques = bloques;
    }

    public int indice(int x, int y, int z) {
        return (y * tam.getZ() + z) * tam.getX() + x;
    }

    public BlockState estado(int i) {
        return paleta.get(bloques[i]);
    }

    public BlockState estado(int x, int y, int z) {
        return x < 0 || y < 0 || z < 0 || x >= tam.getX() || y >= tam.getY() || z >= tam.getZ() ? Blocks.AIR.defaultBlockState() : estado(indice(x, y, z));
    }

    CompoundTag datos(int i) {
        CompoundTag t = datos.get(i);
        return t == null ? null : t.copy();
    }

    /** La mitad de arriba de una puerta, la cabecera de una cama...: se pone sola con la otra. */
    public static boolean segundo(BlockState s) {
        return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER
                || s.hasProperty(BlockStateProperties.BED_PART) && s.getValue(BlockStateProperties.BED_PART) == BedPart.HEAD || s.getBlock() instanceof PistonHeadBlock;
    }

    /** Si se apoya en otro bloque (antorchas, puertas, raíles...): esos se ponen al final. */
    boolean fragil(int i) {
        return fragiles.computeIfAbsent(bloques[i], k -> BlockMovementChecks.isBrittle(paleta.get(k)));
    }

    /** Si hay que ponerlo (no es aire ni una segunda mitad). */
    public boolean cuenta(int i) {
        return bloques[i] != 0 && !segundo(estado(i));
    }

    public int cuantos() {
        int n = 0;
        for (int i = 0; i < bloques.length; i++)
            if (cuenta(i))
                n++;
        return n;
    }

    List<Necesita> necesita(int i) {
        List<Necesita> l = aparte.get(i);
        return l != null ? l : deSiempre.computeIfAbsent(bloques[i], k -> lista(ItemRequirement.of(paleta.get(k), null)));
    }

    private static List<Necesita> lista(ItemRequirement r) {
        List<Necesita> l = new ArrayList<>();
        if (!r.isInvalid())
            for (ItemRequirement.StackRequirement s : r.getRequiredItems())
                if (s.usage == ItemRequirement.ItemUseType.CONSUME && !s.stack.isEmpty())
                    l.add(new Necesita(s.stack.copy(), s instanceof ItemRequirement.StrictNbtStackRequirement));
        return l;
    }

    // ------------------------------------------------------------------ copiar

    /** Copia lo que hay entre dos esquinas. No copia los líquidos, lo irrompible ni las cintas de Create, y los cofres salen vacíos. */
    static Plano copiar(Level level, BlockPos a, BlockPos b) {
        BlockPos min = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
        Vec3i tam = new Vec3i(Math.abs(a.getX() - b.getX()) + 1, Math.abs(a.getY() - b.getY()) + 1, Math.abs(a.getZ() - b.getZ()) + 1);
        List<BlockState> paleta = new ArrayList<>(List.of(Blocks.AIR.defaultBlockState()));
        Map<BlockState, Integer> sitio = new HashMap<>();
        Plano p = new Plano(tam, paleta, new int[tam.getX() * tam.getY() * tam.getZ()]);
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int y = 0; y < tam.getY(); y++)
            for (int z = 0; z < tam.getZ(); z++)
                for (int x = 0; x < tam.getX(); x++) {
                    m.set(min.getX() + x, min.getY() + y, min.getZ() + z);
                    BlockState s = level.getBlockState(m);
                    if (s.isAir() || s.getBlock() instanceof LiquidBlock || s.is(Blocks.STRUCTURE_VOID) || s.getDestroySpeed(level, m) < 0 || AllBlocks.BELT.has(s))
                        continue;
                    BlockEntity be = level.getBlockEntity(m);
                    ItemRequirement r = ItemRequirement.of(s, be);
                    if (r.isInvalid() && !segundo(s))
                        continue;
                    int i = p.indice(x, y, z);
                    p.bloques[i] = sitio.computeIfAbsent(s, k -> {
                        paleta.add(k);
                        return paleta.size() - 1;
                    });
                    if (be != null && !segundo(s)) {
                        p.aparte.put(i, lista(r));
                        CompoundTag t = BlockHelper.prepareBlockEntityData(level, s, be);
                        if (t != null)
                            p.datos.put(i, t);
                    }
                }
        return p;
    }

    // ------------------------------------------------------------------ guardar

    /** Entero para el servidor; para dibujarlo en el juego basta con los bloques. */
    CompoundTag escribir(HolderLookup.Provider reg, boolean entero) {
        CompoundTag t = new CompoundTag();
        t.putIntArray("Tam", new int[] { tam.getX(), tam.getY(), tam.getZ() });
        ListTag l = new ListTag();
        paleta.forEach(s -> l.add(NbtUtils.writeBlockState(s)));
        t.put("Paleta", l);
        t.putIntArray("Bloques", bloques);
        if (!entero)
            return t;
        ListTag d = new ListTag(), e = new ListTag();
        datos.forEach((i, v) -> {
            CompoundTag c = new CompoundTag();
            c.putInt("I", i);
            c.put("D", v);
            d.add(c);
        });
        aparte.forEach((i, v) -> {
            CompoundTag c = new CompoundTag();
            c.putInt("I", i);
            ListTag n = new ListTag();
            for (Necesita s : v) {
                CompoundTag o = new CompoundTag();
                o.put("S", s.stack.saveOptional(reg));
                o.putBoolean("E", s.exacto);
                n.add(o);
            }
            c.put("N", n);
            e.add(c);
        });
        t.put("Datos", d);
        t.put("Aparte", e);
        return t;
    }

    public static Plano leer(CompoundTag t, HolderLookup.Provider reg) {
        int[] m = t.getIntArray("Tam"), b = t.getIntArray("Bloques");
        if (m.length != 3 || b.length != m[0] * m[1] * m[2])
            return null;
        List<BlockState> paleta = new ArrayList<>();
        for (Tag s : t.getList("Paleta", Tag.TAG_COMPOUND))
            paleta.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) s));
        for (int i : b)
            if (i < 0 || i >= paleta.size())
                return null;
        Plano p = new Plano(new Vec3i(m[0], m[1], m[2]), paleta, b);
        for (Tag x : t.getList("Datos", Tag.TAG_COMPOUND))
            p.datos.put(((CompoundTag) x).getInt("I"), ((CompoundTag) x).getCompound("D"));
        for (Tag x : t.getList("Aparte", Tag.TAG_COMPOUND)) {
            List<Necesita> l = new ArrayList<>();
            for (Tag s : ((CompoundTag) x).getList("N", Tag.TAG_COMPOUND)) {
                ItemStack st = ItemStack.parseOptional(reg, ((CompoundTag) s).getCompound("S"));
                if (!st.isEmpty())
                    l.add(new Necesita(st, ((CompoundTag) s).getBoolean("E")));
            }
            p.aparte.put(((CompoundTag) x).getInt("I"), l);
        }
        return p;
    }

    // ------------------------------------------------------------------ girar

    /** Lo ancho (x) o largo (z) que queda después de girarlo. */
    public int ancho(Rotation g) {
        return g == Rotation.NONE || g == Rotation.CLOCKWISE_180 ? tam.getX() : tam.getZ();
    }

    public int largo(Rotation g) {
        return g == Rotation.NONE || g == Rotation.CLOCKWISE_180 ? tam.getZ() : tam.getX();
    }

    /** Dónde queda un bloque del plano, girado, contando desde la esquina. */
    public BlockPos girado(int i, Rotation g) {
        int x = i % tam.getX(), z = i / tam.getX() % tam.getZ(), y = i / (tam.getX() * tam.getZ()), sx = tam.getX() - 1, sz = tam.getZ() - 1;
        return switch (g) {
            case NONE -> new BlockPos(x, y, z);
            case CLOCKWISE_90 -> new BlockPos(sz - z, y, x);
            case CLOCKWISE_180 -> new BlockPos(sx - x, y, sz - z);
            case COUNTERCLOCKWISE_90 -> new BlockPos(z, y, sx - x);
        };
    }
}
