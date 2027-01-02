package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.nido.NidoBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** El extractor: su raíz busca las vetas de alrededor y se las trae enteras, dejando roca en su sitio. Cuando no quedan, tira de lo más hondo, que es más lento. */
public class ExtractorBlockEntity extends EdificioBlockEntity {

    public static final int FE = 2_000, FE_HONDO = 4_000, MINERAL = 0;
    private static final int[] TARDA = { 60, 40, 26, 20, 14 };
    private static final int MAXIMO = 400, DESCANSO = 6_000;

    public Mineral mineral = Mineral.TODO, ahora = Mineral.TODO;
    private final List<BlockPos> vetas = new ArrayList<>();
    /** Por dónde va mirando, y cuánto hace que acabó de mirar. */
    private int mira = 0, descanso = 0;
    private boolean entero = false;
    public int avance = 0, cerca = 0;
    public boolean honda = false, lleno = false;

    public ExtractorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Hasta cuántos chunks alrededor llega la raíz. */
    public int radio() {
        return Math.min(3, nivel);
    }

    public int tarda() {
        int t = TARDA[Math.clamp(nivel, 1, TARDA.length) - 1];
        return honda ? Math.max(8, Math.round(t * 2 * Math.max(0.2f, ahora.duro))) : t;
    }

    public int fe() {
        return honda ? Math.round(FE_HONDO * Math.max(0.2f, Math.min(5, ahora.duro))) : FE;
    }

    /** Mira un trozo de chunk cada vez. */
    private void mirar(ServerLevel l) {
        // solo los trozos que tiene por debajo
        int lado = 2 * radio() + 1, pisos = Math.clamp(l.getSectionIndex(worldPosition.getY()) + 1, 1, l.getSectionsCount()), total = lado * lado * pisos;
        if (mira >= total) {
            entero = true;
            descanso = 0;
            vetas.sort(Comparator.comparingDouble(q -> -q.distSqr(worldPosition)));
            return;
        }
        int c = mira / pisos, piso = mira % pisos;
        mira++;
        int y0 = SectionPos.sectionToBlockCoord(l.getSectionYFromSectionIndex(piso));
        if (vetas.size() >= MAXIMO)
            return;
        int cx = SectionPos.blockToSectionCoord(worldPosition.getX()) + c % lado - radio(), cz = SectionPos.blockToSectionCoord(worldPosition.getZ()) + c / lado - radio();
        LevelChunk ch = l.getChunkSource().getChunkNow(cx, cz);
        if (ch == null)
            return;
        LevelChunkSection s = ch.getSection(piso);
        if (s.hasOnlyAir() || !s.maybeHas(mineral::vale))
            return;
        for (int x = 0; x < 16; x++)
            for (int y = 0; y < 16 && y0 + y < worldPosition.getY(); y++)
                for (int z = 0; z < 16; z++)
                    if (mineral.vale(s.getBlockState(x, y, z)) && vetas.size() < MAXIMO)
                        vetas.add(new BlockPos(SectionPos.sectionToBlockCoord(cx) + x, y0 + y, SectionPos.sectionToBlockCoord(cz) + z));
    }

    private void otraVez() {
        vetas.clear();
        mira = 0;
        descanso = 0;
        entero = false;
        avance = 0;
        honda = false;
    }

    /** La veta que toca, si sigue ahí. */
    private BlockPos veta(ServerLevel l) {
        while (!vetas.isEmpty()) {
            BlockPos q = vetas.getLast();
            if (l.isLoaded(q) && mineral.vale(l.getBlockState(q)))
                return q;
            vetas.removeLast();
        }
        return null;
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        if (mineral.donde == null)
            entero = true;
        else if (!entero)
            for (int i = 0; i < 3 && !entero; i++)
                mirar(l);
        else if (vetas.isEmpty() && ++descanso > DESCANSO)
            otraVez();
        cerca = vetas.size();
        if (!entero)
            return false;
        BlockPos q = veta(l);
        cerca = vetas.size();
        honda = q == null;
        if (honda) {
            if (!mineral.hondo(l)) {
                avance = 0;
                return false;
            }
            if (avance == 0)
                ahora = mineral.saca(l, l.random);
        } else
            ahora = Mineral.de(l.getBlockState(q));
        lleno = n.almacen.libre() < 8;
        if (lleno) {
            avance = 0;
            return false;
        }
        // la energía se va gastando según tira
        int t = tarda();
        if (!gastar(n, Math.max(1, fe() / t)))
            return false;
        if (++avance < t)
            return true;
        avance = 0;
        BlockState st = honda ? ahora.bloque().defaultBlockState() : l.getBlockState(q);
        List<ItemStack> cae = ahora == Mineral.PIEDRA ? List.of(new ItemStack(ahora.bloque(), 4)) : Block.getDrops(st, l, honda ? worldPosition.below() : q, null);
        if (!honda) {
            l.setBlock(q, Mineral.roca(l, st), Block.UPDATE_CLIENTS);
            vetas.removeLast();
        }
        for (ItemStack s : cae)
            n.recibe(s);
        bulto(ahora.color, true);
        if (l.random.nextInt(3) == 0)
            l.playSound(null, worldPosition, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.4f, 0.6f);
        setChanged();
        return true;
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        if (que == MINERAL && mineral != Mineral.de(dato)) {
            mineral = Mineral.de(dato);
            ahora = mineral;
            otraVez();
            setChanged();
            sendData();
        }
    }

    @Override
    public Component pega() {
        Component c = super.pega();
        if (c != null)
            return c;
        if (lleno)
            return Component.translatable("edificio.voltaje_enjambre.lleno");
        return entero && !trabaja && cerca == 0 && !mineral.hondo(level) ? Component.translatable("extractor.voltaje_enjambre.no_hay") : null;
    }

    public boolean mirando() {
        return !entero;
    }

    @Override
    public Component informe() {
        return !trabaja ? como() : Component.translatable("extractor.voltaje_enjambre.informe", mineral.texto(), 1_200 / Math.max(1, tarda()));
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(Component.translatable("extractor.voltaje_enjambre.busca", mineral.texto()).withStyle(ChatFormatting.AQUA)));
        if (pega() == null)
            t.add(Component.literal("    ").append(como().copy().withStyle(ChatFormatting.GRAY)));
    }

    /** Qué está haciendo, dicho con palabras. */
    public Component como() {
        return mirando() ? Component.translatable("extractor.voltaje_enjambre.mirando") : honda ? Component.translatable("extractor.voltaje_enjambre.honda") : Component.translatable("extractor.voltaje_enjambre.vetas", cerca >= MAXIMO ? MAXIMO + "+" : "" + cerca);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Mineral", mineral.ordinal());
        t.putInt("Ahora", ahora.ordinal());
        t.putInt("Avance", avance);
        t.putBoolean("Honda", honda);
        if (cliente) {
            t.putInt("Cerca", cerca);
            t.putBoolean("Entero", entero);
            t.putBoolean("Lleno", lleno);
        }
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        mineral = Mineral.de(t.getInt("Mineral"));
        ahora = Mineral.de(t.getInt("Ahora"));
        avance = t.getInt("Avance");
        honda = t.getBoolean("Honda");
        if (cliente) {
            cerca = t.getInt("Cerca");
            entero = t.getBoolean("Entero");
            lleno = t.getBoolean("Lleno");
        }
    }
}
