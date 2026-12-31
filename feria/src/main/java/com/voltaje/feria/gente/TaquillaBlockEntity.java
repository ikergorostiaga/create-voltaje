package com.voltaje.feria.gente;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La taquilla: mientras está abierta viene gente, paga su entrada y se reparte por las atracciones. Cuanto mejor es el parque, más vienen. */
public class TaquillaBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 50_000, ENTRA = 1_000, GASTO = 8, RADIO = 80, MAXIMO = 14, CAJA = 1_000, CARO = 16;

    private boolean quiero = true;
    public int precio = 2;
    private int caja = 0, dentro = 0;
    private float estrellas = 0, opina = 3;
    /** Lo que hay, para la pantalla: el nombre de cada atracción y cómo está. */
    private List<String> lista = new ArrayList<>();
    private final List<String> dicen = new ArrayList<>();

    public TaquillaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    public List<Atraccion> atracciones() {
        return Parque.cerca(level, worldPosition, RADIO);
    }

    public Vec3 cola() {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.6, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.6);
    }

    public boolean abierta() {
        return marcha;
    }

    public boolean quiero() {
        return quiero;
    }

    public int caja() {
        return caja;
    }

    public int dentro() {
        return dentro;
    }

    /** De 0 a 5. */
    public float estrellas() {
        return estrellas;
    }

    public List<String> lista() {
        return lista;
    }

    public List<String> dicen() {
        return dicen;
    }

    /** Lo que la gente está dispuesta a pagar por entrar. */
    public int justo() {
        return 1 + Math.round(estrellas * 2.2f);
    }

    /** Para las escenas de ayuda. */
    public void demo(float estrellas) {
        demo(true);
        this.estrellas = estrellas;
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int ABRIR = 0, PRECIO = 1, RECOGER = 2;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case ABRIR -> quiero = valor != 0;
            case PRECIO -> precio = Mth.clamp(valor, 1, CARO);
            case RECOGER -> {
                if (p instanceof ServerPlayer s && caja >= 50)
                    LogrosFeria.dar(s, "negocio");
                while (caja > 0) {
                    int n = Math.min(64, caja);
                    p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, n));
                    caja -= n;
                }
                level.playSound(null, worldPosition, FeriaRegistro.SON_CAJA.get(), SoundSource.BLOCKS, 1, 1);
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    /** Un visitante llega a la ventanilla. Si le parece caro, se va. */
    boolean cobrar(VisitanteEntity v) {
        if (precio > justo() + level.random.nextInt(3))
            return false;
        caja = Math.min(CAJA, caja + precio);
        level.playSound(null, worldPosition, FeriaRegistro.SON_CAJA.get(), SoundSource.BLOCKS, 0.8f, 1.1f);
        setChanged();
        return true;
    }

    /** Un puesto ha vendido algo. */
    public void vender(int n) {
        caja = Math.min(CAJA, caja + n);
        setChanged();
    }

    void opinar(float estrella, String que) {
        dicen.add(0, que);
        while (dicen.size() > 4)
            dicen.remove(dicen.size() - 1);
        opina += (Mth.clamp(estrella, 0, 5) - opina) * 0.15f;
        sendData();
    }

    void despedir(float nota) {
        opina += (Mth.clamp(nota / 2, 0, 5) - opina) * 0.2f;
    }

    // ------------------------------------------------------------------ el parque

    private void puntuar(ServerLevel l) {
        List<Atraccion> hay = atracciones();
        Map<Atraccion.Clase, Float> mejor = new EnumMap<>(Atraccion.Clase.class);
        List<String> nueva = new ArrayList<>();
        for (Atraccion a : hay) {
            boolean va = a.funciona();
            if (va)
                mejor.merge(a.clase(), a.gusta(), Math::max);
            if (nueva.size() < 9)
                nueva.add((va ? "+" : "-") + (a instanceof AparatoBlockEntity b ? b.nombre() : a.clase().nombre));
        }
        // la mitad por tener de todo, un poco por lo buenas que son, otro poco por lo bonito que está, y lo que diga la gente
        float todo = mejor.size() * 0.45f, buenas = (float) mejor.values().stream().mapToDouble(x -> x).max().orElse(0) / 10 * 1.2f;
        int bonito = 0;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-20, -3, -20), worldPosition.offset(20, 6, 20)))
            if (l.getBlockState(p).is(FeriaBlocks.POSTE.get()))
                bonito++;
        estrellas = mejor.isEmpty() ? 0 : Mth.clamp(todo + buenas + Math.min(0.6f, bonito * 0.06f) + (opina / 5) * 0.95f, 0, 5);
        lista = nueva;
        if (estrellas >= 4)
            for (ServerPlayer p : l.getPlayers(q -> q.blockPosition().distSqr(worldPosition) < 400))
                LogrosFeria.dar(p, "estrellas");
    }

    private void traer(ServerLevel l) {
        List<VisitanteEntity> hay = l.getEntitiesOfClass(VisitanteEntity.class, new AABB(worldPosition).inflate(RADIO + 20), VisitanteEntity::isAlive);
        dentro = hay.size();
        int quieren = estrellas <= 0 ? 0 : Math.min(MAXIMO, 1 + Math.round(estrellas * 2.6f));
        if (dentro >= quieren || l.random.nextInt(3) == 0 || l.getNearestPlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 90, false) == null)
            return;
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        for (int i = 0; i < 12; i++) {
            // vienen por delante de la ventanilla
            float g = d.toYRot() + (l.random.nextFloat() - 0.5f) * 130;
            Vec3 v = Vec3.directionFromRotation(0, g).scale(13 + l.random.nextInt(9)).add(worldPosition.getCenter());
            BlockPos p = BlockPos.containing(v.x, 0, v.z);
            if (!l.isLoaded(p))
                continue;
            p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            if (Math.abs(p.getY() - worldPosition.getY()) > 6 || !l.getFluidState(p.below()).isEmpty() || !l.getBlockState(p).getCollisionShape(l, p).isEmpty())
                continue;
            VisitanteEntity e = FeriaRegistro.VISITANTE.get().create(l);
            e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, g + 180, 0);
            e.de(worldPosition);
            l.addFreshEntity(e);
            return;
        }
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (ticks % 60 == 1)
            puntuar(l);
        boolean va = quiero && gastar(GASTO);
        if (va && ticks % 70 == 5)
            traer(l);
        return va;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public String nombre() {
        return "Taquilla";
    }

    @Override
    protected String estado() {
        return !quiero ? "Cerrada" : marcha ? "Abierta" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + "★".repeat(Math.round(estrellas)) + "☆".repeat(5 - Math.round(estrellas))).withStyle(ChatFormatting.GOLD));
        t.add(Component.literal("    Dentro hay " + dentro + (dentro == 1 ? " visitante" : " visitantes")).withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("    En la caja: " + caja + " esmeraldas").withStyle(ChatFormatting.GREEN));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putBoolean("Quiero", quiero);
        tag.putInt("Precio", precio);
        tag.putInt("Caja", caja);
        tag.putFloat("Opina", opina);
        tag.putFloat("Estrellas", estrellas);
        ListTag d = new ListTag();
        dicen.forEach(s -> d.add(StringTag.valueOf(s)));
        tag.put("Dicen", d);
        if (clientPacket) {
            tag.putInt("Dentro", dentro);
            ListTag l = new ListTag();
            lista.forEach(s -> l.add(StringTag.valueOf(s)));
            tag.put("Lista", l);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        if (tag.contains("Precio")) {
            quiero = tag.getBoolean("Quiero");
            precio = Mth.clamp(tag.getInt("Precio"), 1, CARO);
            opina = tag.getFloat("Opina");
        }
        caja = tag.getInt("Caja");
        estrellas = tag.getFloat("Estrellas");
        dicen.clear();
        for (Tag t : tag.getList("Dicen", Tag.TAG_STRING))
            dicen.add(t.getAsString());
        if (clientPacket) {
            dentro = tag.getInt("Dentro");
            lista = new ArrayList<>();
            for (Tag t : tag.getList("Lista", Tag.TAG_STRING))
                lista.add(t.getAsString());
        }
    }
}
