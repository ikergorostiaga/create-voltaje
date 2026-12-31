package com.voltaje.planeta.estacion;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.voltaje.planeta.AparatoBlockEntity;
import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** El sismógrafo: dibuja en su tambor lo que tiembla el suelo, sea un terremoto lejano o una explosión. El comparador lee cuánto. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID)
public class SismografoBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 20_000, GASTO = 8;
    private static final Map<ResourceKey<Level>, Set<BlockPos>> TODOS = new HashMap<>();

    /** Lo que tiembla ahora, de 0 a 100. */
    private float temblor = 0;
    private int leido = 0;
    /** La línea que va quedando en el papel, para dibujarla: lo último, lo más nuevo. */
    public final float[] trazo = new float[96];
    private float aguja = 0, agujaAntes = 0, visto = 0;

    public SismografoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 1000);
    }

    @Override
    public String nombre() {
        return "Sismógrafo";
    }

    /** Algo ha temblado ahí con esa fuerza (de 0 a 100): lo notan todos los que estén en marcha hasta esa distancia. */
    public static void sentir(ServerLevel l, Vec3 donde, float cuanto, double alcance) {
        for (BlockPos p : List.copyOf(TODOS.getOrDefault(l.dimension(), Set.of()))) {
            double d = Math.sqrt(p.distToCenterSqr(donde));
            if (d < alcance && l.isLoaded(p) && l.getBlockEntity(p) instanceof SismografoBlockEntity s && s.marcha)
                s.temblor = Math.min(100, Math.max(s.temblor, cuanto * (float) (1 - d / alcance * 0.7)));
        }
    }

    /** Si hay alguno en marcha a esos bloques. */
    public static boolean cerca(ServerLevel l, BlockPos p, int radio) {
        for (BlockPos q : TODOS.getOrDefault(l.dimension(), Set.of()))
            if (q.distSqr(p) <= radio * radio && l.isLoaded(q) && l.getBlockEntity(q) instanceof SismografoBlockEntity s && s.marcha)
                return true;
        return false;
    }

    @SubscribeEvent
    public static void explosion(ExplosionEvent.Detonate event) {
        if (event.getLevel() instanceof ServerLevel l)
            sentir(l, event.getExplosion().center(), Math.min(70, 10 + event.getExplosion().radius() * 8), 90);
    }

    @SubscribeEvent
    public static void alCerrar(ServerStoppedEvent event) {
        TODOS.clear();
    }

    public float temblor() {
        return temblor;
    }

    /** Para el comparador. */
    public int nivel() {
        return leido;
    }

    /** Lo mismo, en el juego del jugador. */
    public int nivelVisto() {
        return !marcha || temblor < 1 ? 0 : Mth.clamp(Mth.ceil(temblor * 15 / 100), 1, 15);
    }

    public void temblorDemo(float t) {
        temblor = t;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean va = gastar(GASTO);
        Set<BlockPos> s = TODOS.computeIfAbsent(l.dimension(), k -> new HashSet<>());
        if (va)
            s.add(worldPosition.immutable());
        else
            s.remove(worldPosition);
        temblor = va ? Math.max(0, temblor * 0.965f - 0.12f) : 0;
        int n = temblor < 1 ? 0 : Mth.clamp(Mth.ceil(temblor * 15 / 100), 1, 15);
        if (n != leido) {
            leido = n;
            l.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
        if (l.getGameTime() % 4 == 0 && temblor > 0)
            sendData();
        return va;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        // la aguja va y viene según lo que tiembla; con todo tranquilo casi no se mueve
        agujaAntes = aguja;
        visto += ((marcha ? temblor : 0) - visto) * 0.3f;
        float ruido = level.random.nextFloat() * 2 - 1;
        aguja = marcha ? Mth.clamp(ruido * (0.03f + visto / 100f) * (ticks % 2 == 0 ? 1 : 0.4f), -1, 1) : 0;
        if (marcha) {
            System.arraycopy(trazo, 1, trazo, 0, trazo.length - 1);
            trazo[trazo.length - 1] = aguja;
        }
    }

    public float aguja(float pt) {
        return Mth.lerp(pt, agujaAntes, aguja);
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal(temblor < 2 ? "    El suelo está quieto" : temblor < 25 ? "    Se nota un temblor lejano" : temblor < 60 ? "    ¡Tiembla el suelo!" : "    ¡Tiembla muchísimo!")
                .withStyle(temblor < 2 ? ChatFormatting.GRAY : temblor < 25 ? ChatFormatting.YELLOW : ChatFormatting.RED));
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null && !level.isClientSide)
            TODOS.getOrDefault(level.dimension(), new HashSet<>()).remove(worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Temblor", temblor);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        temblor = tag.getFloat("Temblor");
    }
}
