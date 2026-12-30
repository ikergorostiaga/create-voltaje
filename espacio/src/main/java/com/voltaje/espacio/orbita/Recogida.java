package com.voltaje.espacio.orbita;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nullable;

import com.simibubi.create.AllItems;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.gigante.Gigante;
import com.voltaje.solar.PanelGiganteBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Recoger un módulo de la estación: agachado y con la llave inglesa en su pared, se pliega hacia su puerto y vuelve a ser un objeto, con
 * todo lo que tuviera dentro. No hace falta que esté apuntado en ningún sitio: se reconoce comparándolo con los que trae el mod.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Recogida {

    private static final TagKey<Block> PARED = BlockTags.create(VoltajeEspacio.rl("pared_estacion"));
    private static final String[] MODULOS = { "modulo_nudo", "modulo_vivienda", "modulo_invernadero", "modulo_solar", "modulo_cupula", "modulo_atraque" };
    private static final Set<String> PARTES = Set.of("voltaje:panel_solar_gigante_parte", "voltaje:pieza_gigante");
    private static final int PASO = 4;
    private static final int CALLADO = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

    private static final List<Recogida> EN_MARCHA = new ArrayList<>();

    /** El primer clic pregunta y el segundo lo hace. */
    private record Pregunta(BlockPos boca, long hasta) {
    }

    private static final Map<UUID, Pregunta> PREGUNTAS = new HashMap<>();

    /** Un módulo puesto en el mundo: cuál es, dónde tiene la boca y hacia dónde va. */
    private record Puesto(String cual, StructureTemplate t, Direction hacia, BlockPos boca, StructurePlaceSettings ajustes, BlockPos origen) {
        BlockPos mundo(BlockPos b) {
            return StructureTemplate.calculateRelativePosition(ajustes, b).offset(origen);
        }

        BoundingBox caja() {
            return t.getBoundingBox(ajustes, origen);
        }

        String nombre() {
            return Component.translatable("item.voltaje_espacio." + cual).getString();
        }
    }

    /** Un bloque de una estructura. */
    private record Pieza(BlockPos pos, Block que) {
    }

    private final ServerLevel level;
    private final Puesto puesto;
    private final Set<BlockPos> dentro;
    private final String guardado;
    @Nullable
    private final UUID quien;
    private final int largo;
    private int quedan, espera = 0;

    private Recogida(ServerLevel level, Puesto puesto, Set<BlockPos> dentro, String guardado, @Nullable UUID quien, int largo) {
        this.level = level;
        this.puesto = puesto;
        this.dentro = dentro;
        this.guardado = guardado;
        this.quien = quien;
        this.largo = this.quedan = largo;
    }

    static boolean ocupado(ServerLevel level, BoundingBox caja) {
        for (Recogida r : EN_MARCHA)
            if (r.level == level && r.puesto.caja().intersects(caja))
                return true;
        return false;
    }

    // ------------------------------------------------------------------ encontrarlo

    private static List<Pieza> piezas(StructureTemplate t) {
        CompoundTag tag = t.save(new CompoundTag());
        ListTag paleta = tag.getList("palette", Tag.TAG_COMPOUND);
        List<Pieza> l = new ArrayList<>();
        for (Tag x : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag b = (CompoundTag) x;
            Block que = BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse(paleta.getCompound(b.getInt("state")).getString("Name")));
            ListTag p = b.getList("pos", Tag.TAG_INT);
            if (que != Blocks.AIR)
                l.add(new Pieza(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)), que));
        }
        return l;
    }

    private static boolean esPared(Block b) {
        return b.defaultBlockState().is(PARED) || b == EspacioBlocks.COMPUERTA.get();
    }

    /** El módulo del que forma parte ese bloque, o null. */
    @Nullable
    private static Puesto buscar(ServerLevel level, BlockPos pos) {
        Block tocado = level.getBlockState(pos).getBlock();
        if (!esPared(tocado))
            return null;
        Puesto mejor = null;
        float nota = 0.8f;
        for (String cual : MODULOS) {
            StructureTemplate t = Estacion.plantilla(level, cual);
            if (t == null)
                continue;
            List<Pieza> paredes = piezas(t).stream().filter(p -> esPared(p.que)).toList();
            List<Pieza> puerta = paredes.stream().filter(p -> p.pos.getZ() == 0 && p.que == EspacioBlocks.COMPUERTA.get()).toList();
            if (puerta.isEmpty())
                continue;
            for (Direction hacia : Direction.Plane.HORIZONTAL) {
                StructurePlaceSettings ajustes = new StructurePlaceSettings().setRotation(Estacion.giro(Direction.SOUTH, hacia));
                for (Pieza p : paredes) {
                    if (p.que != tocado)
                        continue;
                    BlockPos origen = pos.subtract(StructureTemplate.calculateRelativePosition(ajustes, p.pos));
                    // primero la puerta, que es lo que lo distingue; y luego todo lo demás
                    if (parecido(level, puerta, ajustes, origen) < 0.6f)
                        continue;
                    float n = parecido(level, paredes, ajustes, origen);
                    if (n > nota) {
                        nota = n;
                        mejor = new Puesto(cual, t, hacia, StructureTemplate.calculateRelativePosition(ajustes, Estacion.boca(t)).offset(origen), ajustes, origen);
                    }
                }
            }
        }
        return mejor;
    }

    private static float parecido(ServerLevel level, List<Pieza> piezas, StructurePlaceSettings ajustes, BlockPos origen) {
        int bien = 0;
        for (Pieza p : piezas)
            if (level.getBlockState(StructureTemplate.calculateRelativePosition(ajustes, p.pos).offset(origen)).is(p.que))
                bien++;
        return bien / (float) piezas.size();
    }

    /** Todo lo que ocupa: sus bloques y el hueco que encierran, en el mundo. Lo de fuera, aunque esté pegado, no es suyo. */
    private static Set<BlockPos> dentro(Puesto m) {
        Set<BlockPos> suyos = new HashSet<>();
        for (Pieza p : piezas(m.t))
            for (int i = 0; i < 9; i++)
                if (i == 4 || p.que instanceof PanelGiganteBlock)
                    suyos.add(PanelGiganteBlock.parte(p.pos, i));
        Vec3i s = m.t.getSize();
        // desde fuera de la caja, lo que se alcanza sin cruzar sus bloques es de fuera
        Set<BlockPos> fuera = new HashSet<>();
        Deque<BlockPos> cola = new ArrayDeque<>();
        cola.add(new BlockPos(-1, -1, -1));
        fuera.add(cola.peek());
        while (!cola.isEmpty()) {
            BlockPos p = cola.poll();
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (q.getX() < -1 || q.getY() < -1 || q.getZ() < -1 || q.getX() > s.getX() || q.getY() > s.getY() || q.getZ() > s.getZ() || suyos.contains(q) || !fuera.add(q))
                    continue;
                cola.add(q);
            }
        }
        Set<BlockPos> r = new HashSet<>();
        for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, s.getX() - 1, s.getY() - 1, s.getZ() - 1))
            if (!fuera.contains(p))
                r.add(m.mundo(p.immutable()).immutable());
        return r;
    }

    // ------------------------------------------------------------------ recogerlo

    /** Empieza a plegar el módulo de ese bloque. Devuelve lo que lo impide, o null si todo va bien. */
    @Nullable
    private static String recoger(ServerLevel level, Puesto m, @Nullable Player p) {
        BoundingBox caja = m.caja();
        if (Estacion.ocupado(level, caja))
            return "Espera a que acabe el otro";
        for (Pieza x : piezas(m.t))
            if (x.que == EspacioBlocks.PUERTO.get()) {
                BlockPos q = m.mundo(x.pos);
                Direction fuera = lado(m, x.pos);
                if (fuera != null && level.getBlockState(q.relative(fuera)).is(EspacioBlocks.COMPUERTA.get()) && !level.getBlockState(q).is(EspacioBlocks.PUERTO.get()))
                    return "Lleva otro módulo enganchado: recoge antes ese";
            }
        Set<BlockPos> dentro = dentro(m);
        for (ServerPlayer j : level.players())
            if (!j.isSpectator() && (dentro.contains(j.blockPosition()) || dentro.contains(BlockPos.containing(j.getEyePosition()))))
                return j == p ? "Sal del módulo para recogerlo" : "Hay alguien dentro del módulo";

        // se guarda tal como está, y solo lo suyo
        BlockPos min = new BlockPos(caja.minX(), caja.minY(), caja.minZ());
        StructureTemplate foto = new StructureTemplate();
        foto.fillFromWorld(level, min, new Vec3i(caja.getXSpan(), caja.getYSpan(), caja.getZSpan()), true, null);
        CompoundTag tag = foto.save(new CompoundTag());
        // las partes de lo que ocupa varios bloques las vuelve a poner él solo, giradas como toque
        ListTag paleta = tag.getList("palette", Tag.TAG_COMPOUND);
        tag.getList("blocks", Tag.TAG_COMPOUND).removeIf(x -> PARTES.contains(paleta.getCompound(((CompoundTag) x).getInt("state")).getString("Name")));
        for (String lista : new String[] { "blocks", "entities" }) {
            boolean bichos = lista.equals("entities");
            ListTag l = tag.getList(lista, Tag.TAG_COMPOUND);
            l.removeIf(x -> {
                ListTag q = ((CompoundTag) x).getList(bichos ? "blockPos" : "pos", Tag.TAG_INT);
                return !dentro.contains(min.offset(q.getInt(0), q.getInt(1), q.getInt(2)));
            });
            tag.put(lista, l);
        }
        CompoundTag g = new CompoundTag();
        g.put("Bloques", tag);
        g.putInt("Mira", m.hacia.get2DDataValue());
        g.putLong("Boca", m.boca.subtract(min).asLong());
        String numero = ModulosGuardados.de(level).poner(g);
        for (Entity e : level.getEntities((Entity) null, AABB.of(caja), x -> !(x instanceof Player) && dentro.contains(x.blockPosition())))
            e.discard();
        // lo que ocupa varios bloques, antes que nada: si se le quita una parte, se rompe y suelta cosas
        for (BlockPos q : dentro) {
            Block b = level.getBlockState(q).getBlock();
            if (b instanceof PanelGiganteBlock || b instanceof Gigante)
                quitar(level, q);
        }
        EN_MARCHA.add(new Recogida(level, m, dentro, numero, p == null ? null : p.getUUID(), m.hacia.getAxis() == Direction.Axis.Z ? caja.getZSpan() : caja.getXSpan()));
        return null;
    }

    /** Hacia dónde mira un puerto de la estructura, ya en el mundo. */
    @Nullable
    private static Direction lado(Puesto m, BlockPos dentro) {
        for (StructureTemplate.StructureBlockInfo b : m.t.filterBlocks(m.origen, m.ajustes, EspacioBlocks.PUERTO.get()))
            if (b.pos().equals(m.mundo(dentro)))
                return b.state().getValue(PuertoBlock.FACING);
        return null;
    }

    /** Lo quita sin que suelte nada: lo que tenía ya está guardado. */
    private static void quitar(ServerLevel level, BlockPos q) {
        if (level.getBlockState(q).isAir())
            return;
        level.removeBlockEntity(q);
        level.setBlock(q, Blocks.AIR.defaultBlockState(), CALLADO);
    }

    /** Quita la siguiente rebanada, de fuera hacia la puerta. Devuelve si era la última. */
    private boolean avanzar() {
        quedan--;
        BlockPos c = puesto.boca.relative(puesto.hacia, quedan);
        boolean x = puesto.hacia.getAxis() == Direction.Axis.X;
        for (BlockPos q : dentro)
            if (x ? q.getX() == c.getX() : q.getZ() == c.getZ())
                quitar(level, q);
        double cx = c.getX() + 0.5, cy = c.getY() + 0.5, cz = c.getZ() + 0.5;
        level.playSound(null, cx, cy, cz, quedan % 2 == 0 ? SoundEvents.PISTON_CONTRACT : SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.4f, 0.6f + 0.6f * quedan / largo);
        for (int i = 0; i < 20; i++) {
            double a = i * Math.PI / 10, r = 3.9;
            level.sendParticles(i % 4 == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CLOUD, cx + (x ? 0 : Math.cos(a) * r), cy + Math.sin(a) * r, cz + (x ? Math.cos(a) * r : 0), 0,
                    x ? 0 : -Math.cos(a), -Math.sin(a), x ? -Math.cos(a) : 0, 0.08);
        }
        if (quedan > 0)
            return false;
        cerrar();
        return true;
    }

    /** Donde estaba el paso vuelve a haber pared y un puerto, y el módulo va a quien lo ha recogido. */
    private void cerrar() {
        BlockPos puerto = puesto.boca.relative(puesto.hacia.getOpposite());
        Direction lado = puesto.hacia.getClockWise();
        BlockState pared = pared(puerto, lado);
        for (int a = -1; a <= 1; a++)
            for (int b = -1; b <= 1; b++) {
                BlockPos q = puerto.relative(lado, a).above(b);
                if (level.getBlockState(q).canBeReplaced())
                    level.setBlock(q, a == 0 && b == 0 ? EspacioBlocks.PUERTO.getDefaultState().setValue(PuertoBlock.FACING, puesto.hacia) : pared, Block.UPDATE_ALL);
            }
        // los cables y demás de la pared, que se enteren de que ya no hay nada al otro lado
        for (BlockPos q : dentro) {
            BlockPos v = q.relative(puesto.hacia.getOpposite());
            if (dentro.contains(v) || level.getBlockState(v).isAir())
                continue;
            BlockState st = level.getBlockState(v);
            Block.updateOrDestroy(st, Block.updateFromNeighbourShapes(st, level, v), level, v, Block.UPDATE_ALL);
            level.updateNeighborsAt(v, Blocks.AIR);
        }
        level.playSound(null, puerto, EspacioRegistro.SON_COMPUERTA.get(), SoundSource.BLOCKS, 1.6f, 0.9f);
        ItemStack s = ModuloItem.con(BuiltInRegistries.ITEM.get(VoltajeEspacio.rl(puesto.cual)), guardado);
        ServerPlayer p = quien == null ? null : level.getServer().getPlayerList().getPlayer(quien);
        if (p != null && p.isAlive() && p.getInventory().add(s))
            return;
        Vec3 v = puerto.relative(puesto.hacia.getOpposite()).getCenter();
        ItemEntity e = new ItemEntity(level, v.x, v.y, v.z, s, 0, 0, 0);
        e.setUnlimitedLifetime();
        level.addFreshEntity(e);
    }

    /** De qué es la pared alrededor del paso: lo que más se repita. */
    private BlockState pared(BlockPos puerto, Direction lado) {
        Map<Block, Integer> n = new HashMap<>();
        for (int a = -2; a <= 2; a++)
            for (int b = -2; b <= 2; b++) {
                BlockState st = level.getBlockState(puerto.relative(lado, a).above(b));
                if (st.is(PARED) && !st.is(EspacioBlocks.PUERTO.get()))
                    n.merge(st.getBlock(), 1, Integer::sum);
            }
        return n.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(EspacioBlocks.CASCO_ESTACION.get()).defaultBlockState();
    }

    // ------------------------------------------------------------------ cuándo

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void alTocar(PlayerInteractEvent.RightClickBlock event) {
        Player p = event.getEntity();
        if (!p.isShiftKeyDown() || !p.mayBuild() || !AllItems.WRENCH.isIn(event.getItemStack()) || !esPared(event.getLevel().getBlockState(event.getPos()).getBlock()))
            return;
        if (event.getLevel() instanceof ServerLevel sl) {
            Puesto m = buscar(sl, event.getPos());
            if (m == null)
                return;
            Pregunta antes = PREGUNTAS.remove(p.getUUID());
            if (antes != null && antes.boca.equals(m.boca) && sl.getGameTime() < antes.hasta) {
                String pega = recoger(sl, m, p);
                p.displayClientMessage(pega != null ? Component.literal(pega).withStyle(ChatFormatting.RED) : Component.literal("Recogiendo " + m.nombre()).withStyle(ChatFormatting.GREEN), true);
            } else {
                PREGUNTAS.put(p.getUUID(), new Pregunta(m.boca, sl.getGameTime() + 120));
                p.displayClientMessage(Component.literal("Otro clic y se recoge entero, con lo que tenga dentro").withStyle(ChatFormatting.GOLD), true);
            }
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (EN_MARCHA.isEmpty() || event.getLevel().isClientSide)
            return;
        for (Iterator<Recogida> it = EN_MARCHA.iterator(); it.hasNext();) {
            Recogida r = it.next();
            if (r.level == event.getLevel() && ++r.espera % PASO == 0 && r.avanzar())
                it.remove();
        }
    }

    /** Si se cierra el mundo a la mitad, se acaban de golpe. */
    @SubscribeEvent
    public static void alCerrar(ServerStoppingEvent event) {
        for (Recogida r : EN_MARCHA)
            while (!r.avanzar()) {
                // hasta la última rebanada
            }
        EN_MARCHA.clear();
        PREGUNTAS.clear();
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeEspacio.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("recoger").then(Commands.argument("pared", BlockPosArgument.blockPos()).executes(c -> {
                    ServerLevel sl = c.getSource().getLevel();
                    Puesto m = buscar(sl, BlockPosArgument.getLoadedBlockPos(c, "pared"));
                    String pega = m == null ? "Ahí no hay ningún módulo" : recoger(sl, m, null);
                    if (pega != null)
                        c.getSource().sendFailure(Component.literal(pega));
                    else
                        c.getSource().sendSuccess(() -> Component.literal("Recogiendo " + m.cual), false);
                    return pega == null ? 1 : 0;
                }))));
    }
}
