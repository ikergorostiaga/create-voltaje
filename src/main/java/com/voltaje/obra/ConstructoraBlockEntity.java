package com.voltaje.obra;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.utility.BlockHelper;
import com.voltaje.Logros;
import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;
import com.voltaje.red.TerminalRedBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * La Base constructora: con un plano dentro enseña el holograma del edificio delante de ella, y cuatro drones lo levantan con los
 * materiales de sus huecos, de los cofres de alrededor y de la red de almacenamiento. También sabe desmontarlo.
 */
public class ConstructoraBlockEntity extends MaquinaGranja {

    public static final int MATERIALES = 18, DRONES = 4;
    /** Hasta dónde se puede mover el holograma. */
    private static final int LEJOS = 48;
    /** Las que hay cargadas en el juego, para dibujar sus hologramas. */
    public static final Set<ConstructoraBlockEntity> CLIENTE = Collections.newSetFromMap(new WeakHashMap<>());

    /** Un material de la lista: cuántos faltan por poner y cuántos hay a mano. */
    public record Material(ItemStack stack, int faltan, int hay) {
    }

    // lo que elige el jugador
    private int adelante = 2, lado = 0, alto = 0, giro = 0;
    private boolean quita = false, limpia = false, holograma = true, enMarcha = false, gratis = false;

    // la obra (no se guarda: se vuelve a mirar qué falta)
    @Nullable
    private Plano plano;
    private String planoId = "";
    private final ArrayDeque<Integer> cola = new ArrayDeque<>();
    private final Set<Integer> enCurso = new HashSet<>();
    private final DronConstructorEntity[] drones = new DronConstructorEntity[DRONES];
    private boolean mirarOtraVez = true;
    private int repaso = 0, fuera = 0;
    private long mirada = -1000, descanso = 0;
    private Map<BlockPos, IItemHandler> depositos = Map.of();
    private long depositosTick = -1000;

    // lo que se ve en la pantalla
    private int hechos = 0, total = 0, estorban = 0;
    private String estado = "";
    private List<Material> materiales = List.of();
    /** Cambia cada vez que se pone un bloque: el holograma se vuelve a dibujar. */
    private int cambios = 0;

    public ConstructoraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, VoltajeConfig.get(VoltajeConfig.CONSTRUCTORA_CAPACIDAD), 1 + MATERIALES, 0);
    }

    @Override
    protected String nombre() {
        return "Base constructora";
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return slot == 0 ? stack.getItem() instanceof PlanoItem && PlanoItem.ficha(stack) != null : !(stack.getItem() instanceof PlanoItem);
    }

    @Override
    protected boolean exteriorPuedeMeter(int slot) {
        return slot > 0 && slot <= MATERIALES;
    }

    @Override
    protected int limiteHueco(int slot) {
        return slot == 0 ? 1 : 64;
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return true;
    }

    boolean meterPlano(ItemStack s) {
        ItemStack antes = items.getStackInSlot(0).copy();
        items.setStackInSlot(0, s.split(1));
        if (!antes.isEmpty())
            Block.popResourceFromFace(level, worldPosition, Direction.UP, antes);
        sendData();
        return true;
    }

    @Override
    protected void alCambiarHueco(int slot) {
        if (slot == 0) {
            enMarcha = false;
            planoId = "";
        }
    }

    // ------------------------------------------------------------------ dónde va cada bloque

    public Rotation giro() {
        return Rotation.values()[giro];
    }

    public Direction frente() {
        BlockState s = getBlockState();
        return s.hasProperty(ConstructoraBlock.FACING) ? s.getValue(ConstructoraBlock.FACING) : Direction.NORTH;
    }

    /** La esquina de menos x, y, z de la obra. */
    public BlockPos esquina(Plano p) {
        Direction f = frente(), r = f.getClockWise();
        int rx = p.ancho(giro()), rz = p.largo(giro());
        int x = switch (f) {
            case WEST -> worldPosition.getX() - adelante - (rx - 1);
            case EAST -> worldPosition.getX() + adelante;
            default -> worldPosition.getX() - (rx - 1) / 2 + lado * r.getStepX();
        };
        int z = switch (f) {
            case NORTH -> worldPosition.getZ() - adelante - (rz - 1);
            case SOUTH -> worldPosition.getZ() + adelante;
            default -> worldPosition.getZ() - (rz - 1) / 2 + lado * r.getStepZ();
        };
        return new BlockPos(x, worldPosition.getY() + alto, z);
    }

    BlockPos donde(int i) {
        return plano == null ? worldPosition.above(2) : esquina(plano).offset(plano.girado(i, giro()));
    }

    private BlockState quiero(int i) {
        return plano.estado(i).rotate(giro());
    }

    /** Si ese bloque ya está como tiene que estar (puesto, o quitado si se está desmontando). */
    private boolean hecho(int i) {
        return level.getBlockState(donde(i)).is(plano.estado(i).getBlock()) != quita;
    }

    // ------------------------------------------------------------------ trabajar

    public boolean enMarcha() {
        return enMarcha && plano != null && !isRemoved();
    }

    void mirada() {
        if (level != null)
            mirada = level.getGameTime();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            CLIENTE.add(this);
            return;
        }
        ServerLevel server = (ServerLevel) level;
        PlanoItem.Ficha f = PlanoItem.ficha(items.getStackInSlot(0));
        String id = f == null ? "" : f.id();
        if (!id.equals(planoId)) {
            planoId = id;
            plano = id.isEmpty() ? null : ArchivoPlano.leer(server.getServer(), id);
            mirarOtraVez = true;
            if (!id.isEmpty() && plano == null)
                estado = "El plano está roto";
        }
        if (plano == null) {
            enMarcha = false;
            hechos = total = estorban = 0;
            materiales = List.of();
            if (id.isEmpty())
                estado = "Mete un plano escrito";
            return;
        }
        boolean parada = level.hasNeighborSignal(worldPosition);
        boolean mirando = level.getGameTime() - mirada < 10;
        if (mirarOtraVez || --repaso <= 0 && (mirando || enMarcha && cola.isEmpty())) {
            repasar();
            repaso = 40;
        }
        if (!enMarcha)
            return;
        if (parada) {
            estado = "Parada por redstone";
            return;
        }
        for (int d = 0; d < DRONES; d++) {
            if (drones[d] != null && (drones[d].isRemoved() || drones[d].tickCount > 20 * 121)) {
                // se ha perdido por el camino: lo suyo vuelve a la cola
                drones[d] = null;
                mirarOtraVez = true;
            }
            if (drones[d] == null && (level.getGameTime() + d * 7) % 5 == 0)
                despachar(server, d);
        }
        int f2 = 0;
        for (int d = 0; d < DRONES; d++)
            if (drones[d] != null)
                f2 |= 1 << d;
        if (f2 != fuera) {
            fuera = f2;
            sendData();
        }
    }

    @Override
    protected void trabajar(ServerLevel level) {
        // todo se hace en tick(): las mejoras de velocidad son para los drones
        trabajando = enMarcha && plano != null;
    }

    /** Mira qué falta, qué estorba y qué materiales hacen falta, y prepara la cola. */
    private void repasar() {
        mirarOtraVez = false;
        List<Integer> l = new ArrayList<>();
        enCurso.clear();
        for (DronConstructorEntity d : drones)
            if (d != null)
                enCurso.addAll(d.pendientes());
        hechos = total = estorban = 0;
        List<Plano.Necesita> sueltos = new ArrayList<>();
        for (int i = 0; i < plano.bloques.length; i++) {
            if (!plano.cuenta(i))
                continue;
            total++;
            BlockPos p = donde(i);
            if (!level.isLoaded(p) || level.isOutsideBuildHeight(p) || p.equals(worldPosition)) {
                estorban++;
                continue;
            }
            if (hecho(i)) {
                hechos++;
                continue;
            }
            if (!quita) {
                if (estorba(p, level.getBlockState(p))) {
                    estorban++;
                    if (!puedeQuitar(p))
                        continue;
                }
                sueltos.addAll(plano.necesita(i));
            }
            if (!enCurso.contains(i))
                l.add(i);
        }
        // de abajo arriba y por trozos de 4x4; lo que se apoya en otros (antorchas, puertas...) al final. Al desmontar, al revés
        Comparator<Integer> orden = Comparator.<Integer>comparingInt(i -> plano.fragil(i) ? 1 : 0)
                .thenComparingInt(i -> i / (plano.tam.getX() * plano.tam.getZ()))
                .thenComparingInt(i -> i % plano.tam.getX() / 4 * 100 + i / plano.tam.getX() % plano.tam.getZ() / 4);
        l.sort(quita ? orden.reversed() : orden);
        cola.clear();
        cola.addAll(l);
        contarMateriales(sueltos);
        if (enMarcha && cola.isEmpty() && enCurso.isEmpty() && fuera == 0)
            acabar();
        else if (!enMarcha)
            estado = hechos >= total ? quita ? "Ya está desmontado" : "Ya está construido" : estorban > 0 && !limpia && !quita ? "Hay " + estorban + " bloques en medio" : "Lista para empezar";
        sendData();
    }

    private void contarMateriales(List<Plano.Necesita> sueltos) {
        if (quita) {
            materiales = List.of();
            return;
        }
        Map<Item, Integer> faltan = new LinkedHashMap<>(), hay = new HashMap<>();
        Map<Item, ItemStack> muestra = new HashMap<>();
        for (Plano.Necesita n : sueltos) {
            faltan.merge(n.stack().getItem(), n.stack().getCount(), Integer::sum);
            muestra.putIfAbsent(n.stack().getItem(), n.stack());
        }
        for (IItemHandler h : depositos().values())
            for (int s = 0; s < h.getSlots(); s++) {
                ItemStack st = h.getStackInSlot(s);
                if (!st.isEmpty() && faltan.containsKey(st.getItem()))
                    hay.merge(st.getItem(), st.getCount(), Integer::sum);
            }
        List<Material> l = new ArrayList<>();
        faltan.forEach((k, v) -> l.add(new Material(muestra.get(k).copyWithCount(1), v, hay.getOrDefault(k, 0))));
        // primero lo que no hay
        l.sort(Comparator.<Material>comparingInt(x -> x.hay >= x.faltan ? 1 : 0).thenComparingInt(x -> -x.faltan));
        materiales = l.size() > 80 ? new ArrayList<>(l.subList(0, 80)) : l;
    }

    private void acabar() {
        boolean todo = hechos >= total;
        enMarcha = false;
        estado = todo ? quita ? "¡Desmontado!" : "¡Construido!" : estorban > 0 ? "Hecho, menos " + (total - hechos) + " que no se podían" : "Faltan materiales";
        if (!todo && estorban == 0) {
            // solo falta material: sigue en marcha y espera
            enMarcha = true;
            estado = "Faltan materiales";
            return;
        }
        ServerLevel s = (ServerLevel) level;
        s.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.8f, 1.2f);
        BlockPos a = esquina(plano);
        s.sendParticles(ParticleTypes.HAPPY_VILLAGER, a.getX() + plano.ancho(giro()) / 2.0, a.getY() + plano.tam.getY() / 2.0, a.getZ() + plano.largo(giro()) / 2.0,
                120, plano.ancho(giro()) / 2.0, plano.tam.getY() / 2.0, plano.largo(giro()) / 2.0, 0);
        if (todo && !quita)
            for (Player p : s.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(64)))
                if (p instanceof ServerPlayer sp) {
                    Logros.dar(sp, "obra");
                    sp.displayClientMessage(Component.literal("Los drones han terminado la obra").withStyle(ChatFormatting.GREEN), true);
                }
    }

    /** Le da faena a un dron y lo saca. */
    private void despachar(ServerLevel server, int numero) {
        if (cola.isEmpty() || level.getGameTime() < descanso)
            return;
        int coste = VoltajeConfig.get(VoltajeConfig.CONSTRUCTORA_FE);
        if (!tieneEnergia(coste * 4)) {
            estado = "Sin energía";
            return;
        }
        int cuantos = 10 + 4 * mejoras(MejoraItem.Tipo.VELOCIDAD);
        List<Integer> lote = new ArrayList<>();
        List<Integer> luego = new ArrayList<>();
        Map<Item, Integer> hay = new HashMap<>();
        ItemStack carga = ItemStack.EMPTY;
        int mirados = 0;
        while (lote.size() < cuantos && !cola.isEmpty() && mirados++ < 4000) {
            int i = cola.poll();
            if (hecho(i))
                continue;
            if (quita || gratis || hayPara(i, hay)) {
                lote.add(i);
                if (carga.isEmpty() && !quita && !plano.necesita(i).isEmpty())
                    carga = plano.necesita(i).get(0).stack();
            } else
                luego.add(i);
        }
        cola.addAll(luego);
        if (lote.isEmpty()) {
            estado = cola.isEmpty() ? estado : "Faltan materiales";
            descanso = level.getGameTime() + 40;
            return;
        }
        estado = quita ? "Desmontando" : "Construyendo";
        enCurso.addAll(lote);
        DronConstructorEntity d = DronConstructorEntity.crear(server, worldPosition, numero, lote, carga, quita, mejoras(MejoraItem.Tipo.VELOCIDAD));
        server.addFreshEntity(d);
        drones[numero] = d;
        server.playSound(null, worldPosition, SoundEvents.BEEHIVE_EXIT, SoundSource.BLOCKS, 0.6f, 1.4f);
    }

    /** Si hay material para un bloque más, contando lo que ya se ha apartado para este viaje. */
    private boolean hayPara(int i, Map<Item, Integer> hay) {
        for (Plano.Necesita n : plano.necesita(i)) {
            Integer c = hay.get(n.stack().getItem());
            if (c == null) {
                c = 0;
                for (IItemHandler h : depositos().values())
                    for (int s = 0; s < h.getSlots(); s++)
                        if (n.vale(h.getStackInSlot(s)))
                            c += h.getStackInSlot(s).getCount();
                hay.put(n.stack().getItem(), c);
            }
            if (c < n.stack().getCount())
                return false;
        }
        for (Plano.Necesita n : plano.necesita(i))
            hay.merge(n.stack().getItem(), -n.stack().getCount(), Integer::sum);
        return true;
    }

    /** Lo llama el dron al llegar: pone (o quita) el bloque. Devuelve el siguiente que lleva en las pinzas. */
    ItemStack trabajar(int i) {
        enCurso.remove(i);
        if (plano == null || i >= plano.bloques.length || hecho(i))
            return ItemStack.EMPTY;
        ServerLevel server = (ServerLevel) level;
        BlockPos p = donde(i);
        int coste = VoltajeConfig.get(VoltajeConfig.CONSTRUCTORA_FE);
        if (!level.isLoaded(p) || !tieneEnergia(coste))
            return ItemStack.EMPTY;
        BlockState hay = level.getBlockState(p);
        if (quita) {
            gastar(coste);
            recoger(server, p, hay);
            hechos++;
            cambios++;
            return new ItemStack(hay.getBlock());
        }
        if (estorba(p, hay)) {
            if (!puedeQuitar(p) || !gastar(coste))
                return ItemStack.EMPTY;
            recoger(server, p, hay);
        }
        List<Plano.Necesita> n = plano.necesita(i);
        ItemStack usado = n.isEmpty() ? ItemStack.EMPTY : n.get(0).stack().copyWithCount(1);
        if (!gratis) {
            for (Plano.Necesita x : n)
                if (sacar(x, true) < x.stack().getCount())
                    return ItemStack.EMPTY;
            for (Plano.Necesita x : n)
                sacar(x, false);
        }
        gastar(coste);
        BlockState s = quiero(i);
        BlockHelper.placeSchematicBlock(level, s, p, usado, plano.datos(i));
        SoundType st = s.getSoundType(level, p, null);
        server.playSound(null, p, st.getPlaceSound(), SoundSource.BLOCKS, (st.getVolume() + 1) / 3, st.getPitch() * 0.9f);
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.4, 0.4, 0.4, 0.02);
        hechos++;
        cambios++;
        return usado;
    }

    private boolean estorba(BlockPos p, BlockState hay) {
        return !hay.canBeReplaced();
    }

    /** Con "Quitar lo que estorbe": solo bloques normales, nunca cofres, máquinas ni lo irrompible. */
    private boolean puedeQuitar(BlockPos p) {
        return limpia && level.getBlockEntity(p) == null && level.getBlockState(p).getDestroySpeed(level, p) >= 0;
    }

    /** Rompe un bloque y guarda lo que suelta. */
    private void recoger(ServerLevel server, BlockPos p, BlockState s) {
        List<ItemStack> drops = Block.getDrops(s, server, p, level.getBlockEntity(p), null, new ItemStack(Items.DIAMOND_PICKAXE));
        level.destroyBlock(p, false);
        for (ItemStack d : drops) {
            // primero a los cofres; en la base, solo lo que no quepa
            ItemStack resto = d;
            for (Map.Entry<BlockPos, IItemHandler> h : depositos().entrySet())
                if (!h.getKey().equals(worldPosition) && !resto.isEmpty())
                    resto = ItemHandlerHelper.insertItemStacked(h.getValue(), resto, false);
            if (!resto.isEmpty())
                resto = ItemHandlerHelper.insertItemStacked(depositos().get(worldPosition), resto, false);
            if (!resto.isEmpty())
                Block.popResourceFromFace(level, worldPosition, Direction.UP, resto);
        }
    }

    /** Lo que un dron no ha podido hacer vuelve a la cola. */
    void soltar(Collection<Integer> l) {
        enCurso.removeAll(l);
        cola.addAll(l);
    }

    void vuelto(int numero, Collection<Integer> l) {
        soltar(l);
        if (numero >= 0 && numero < DRONES)
            drones[numero] = null;
        fuera &= ~(1 << numero);
        sendData();
    }

    // ------------------------------------------------------------------ materiales

    /** De dónde saca: sus huecos, los cofres de alrededor y la red de almacenamiento si hay una terminal cerca. */
    private Map<BlockPos, IItemHandler> depositos() {
        if (level.getGameTime() - depositosTick < 20)
            return depositos;
        depositosTick = level.getGameTime();
        Map<BlockPos, IItemHandler> m = new LinkedHashMap<>();
        m.put(worldPosition, new Huecos());
        int r = VoltajeConfig.get(VoltajeConfig.CONSTRUCTORA_COFRES) + extraArea();
        for (int cx = worldPosition.getX() - r >> 4; cx <= worldPosition.getX() + r >> 4; cx++)
            for (int cz = worldPosition.getZ() - r >> 4; cz <= worldPosition.getZ() + r >> 4; cz++) {
                if (!level.hasChunk(cx, cz))
                    continue;
                for (Map.Entry<BlockPos, BlockEntity> e : level.getChunk(cx, cz).getBlockEntities().entrySet()) {
                    BlockPos p = e.getKey();
                    if (Math.abs(p.getX() - worldPosition.getX()) > r || Math.abs(p.getY() - worldPosition.getY()) > r || Math.abs(p.getZ() - worldPosition.getZ()) > r
                            || p.equals(worldPosition) || plano != null && dentro(p))
                        continue;
                    if (e.getValue() instanceof TerminalRedBlockEntity t && t.encendida()) {
                        List<IItemHandler> hs = t.inventarios();
                        List<BlockPos> ps = t.posiciones();
                        for (int i = 0; i < hs.size(); i++)
                            m.putIfAbsent(ps.get(i), hs.get(i));
                    } else if (almacen(e.getValue())) {
                        // de un cofre doble, solo una mitad: ya da los dos
                        BlockState s = e.getValue().getBlockState();
                        if (s.hasProperty(ChestBlock.TYPE) && s.getValue(ChestBlock.TYPE) == ChestType.RIGHT)
                            continue;
                        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, p, null);
                        if (h != null)
                            m.putIfAbsent(p.immutable(), h);
                    }
                }
            }
        depositos = m;
        return m;
    }

    /** Si está dentro de la obra: ahí no se cogen materiales. */
    private boolean dentro(BlockPos p) {
        BlockPos a = esquina(plano);
        return p.getX() >= a.getX() && p.getY() >= a.getY() && p.getZ() >= a.getZ() && p.getX() < a.getX() + plano.ancho(giro()) && p.getY() < a.getY() + plano.tam.getY()
                && p.getZ() < a.getZ() + plano.largo(giro());
    }

    private static boolean almacen(BlockEntity be) {
        return be instanceof RandomizableContainerBlockEntity || be instanceof com.voltaje.almacen.AlmacenBlockEntity
                || be instanceof com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
    }

    private int sacar(Plano.Necesita n, boolean probar) {
        int quedan = n.stack().getCount();
        for (IItemHandler h : depositos().values())
            for (int s = 0; s < h.getSlots() && quedan > 0; s++)
                if (n.vale(h.getStackInSlot(s)))
                    quedan -= h.extractItem(s, quedan, probar).getCount();
        return n.stack().getCount() - quedan;
    }

    /** Sus propios huecos, sin el del plano. */
    private final class Huecos implements IItemHandler {
        public int getSlots() {
            return MATERIALES;
        }

        public ItemStack getStackInSlot(int s) {
            return items.getStackInSlot(s + 1);
        }

        public ItemStack insertItem(int s, ItemStack st, boolean probar) {
            return items.insertItem(s + 1, st, probar);
        }

        public ItemStack extractItem(int s, int n, boolean probar) {
            return items.extractItem(s + 1, n, probar);
        }

        public int getSlotLimit(int s) {
            return 64;
        }

        public boolean isItemValid(int s, ItemStack st) {
            return items.isItemValid(s + 1, st);
        }
    }

    // ------------------------------------------------------------------ la pantalla

    public static final int EMPEZAR = 0, ADELANTE = 1, ATRAS = 2, DERECHA = 3, IZQUIERDA = 4, ARRIBA = 5, ABAJO = 6, GIRAR = 7, LIMPIAR = 8, MODO = 9, HOLOGRAMA = 10,
            /** Sumado a los de mover: de cinco en cinco. */
            CINCO = 20;

    @Override
    public void botonGui(Player player, int id) {
        int paso = id >= CINCO ? 5 : 1;
        int que = id % CINCO;
        if (que == EMPEZAR) {
            if (plano == null)
                return;
            enMarcha = !enMarcha;
            gratis = player.isCreative();
            estado = enMarcha ? "Preparando los drones" : "Parada";
            mirarOtraVez = enMarcha;
        } else if (que == HOLOGRAMA)
            holograma = !holograma;
        else {
            // en plena obra no se mueve
            if (enMarcha || fuera != 0) {
                player.displayClientMessage(Component.literal("Para antes la obra"), true);
                return;
            }
            switch (que) {
                case ADELANTE -> adelante = Math.min(LEJOS, adelante + paso);
                case ATRAS -> adelante = Math.max(1, adelante - paso);
                case DERECHA -> lado = Math.min(LEJOS, lado + paso);
                case IZQUIERDA -> lado = Math.max(-LEJOS, lado - paso);
                case ARRIBA -> alto = Math.min(LEJOS, alto + paso);
                case ABAJO -> alto = Math.max(-LEJOS, alto - paso);
                case GIRAR -> giro = (giro + 1) % 4;
                case LIMPIAR -> limpia = !limpia;
                case MODO -> quita = !quita;
                default -> {
                    return;
                }
            }
            mirarOtraVez = true;
            cambios++;
        }
        setChanged();
        sendData();
    }

    public ItemStack planoPuesto() {
        return items.getStackInSlot(0);
    }

    public String planoId() {
        return planoId;
    }

    public boolean conHolograma() {
        return holograma;
    }

    public boolean limpia() {
        return limpia;
    }

    public boolean quita() {
        return quita;
    }

    public boolean marcha() {
        return enMarcha;
    }

    public boolean gratis() {
        return gratis;
    }

    public int hechos() {
        return hechos;
    }

    public int total() {
        return total;
    }

    public String estado() {
        return estado;
    }

    public List<Material> materiales() {
        return materiales;
    }

    public int cambios() {
        return cambios;
    }

    /** Si ese dron está trabajando (y no durmiendo en su esquina). */
    public boolean fuera(int dron) {
        return (fuera & 1 << dron) != 0;
    }

    /** Dónde está el holograma: "2 delante, 0 a la derecha, 1 arriba". */
    public String sitio() {
        return adelante + " delante, " + Math.abs(lado) + (lado < 0 ? " izq." : " der.") + ", " + (alto < 0 ? -alto + " abajo" : alto + " arriba");
    }

    @Override
    protected void info(List<Component> t) {
        if (!estado.isEmpty())
            t.add(Component.literal("    " + estado).withStyle(ChatFormatting.AQUA));
        if (total > 0)
            t.add(Component.literal("    Bloques: " + hechos + " de " + total).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putIntArray("Sitio", new int[] { adelante, lado, alto, giro });
        t.putBoolean("Quita", quita);
        t.putBoolean("Limpia", limpia);
        t.putBoolean("Holograma", holograma);
        t.putBoolean("Marcha", enMarcha);
        t.putBoolean("Gratis", gratis);
        if (!cliente)
            return;
        t.putString("Plano", planoId);
        t.putInt("Hechos", hechos);
        t.putInt("Total", total);
        t.putInt("Fuera", fuera);
        t.putInt("Cambios", cambios);
        t.putString("Estado", estado);
        if (level != null && level.getGameTime() - mirada < 40) {
            ListTag l = new ListTag();
            for (Material m : materiales) {
                CompoundTag c = new CompoundTag();
                c.put("S", m.stack.saveOptional(reg));
                c.putInt("F", m.faltan);
                c.putInt("H", m.hay);
                l.add(c);
            }
            t.put("Materiales", l);
        }
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        int[] s = t.getIntArray("Sitio");
        if (s.length == 4) {
            adelante = s[0];
            lado = s[1];
            alto = s[2];
            giro = Math.floorMod(s[3], 4);
        }
        quita = t.getBoolean("Quita");
        limpia = t.getBoolean("Limpia");
        holograma = !t.contains("Holograma") || t.getBoolean("Holograma");
        enMarcha = t.getBoolean("Marcha");
        gratis = t.getBoolean("Gratis");
        if (!cliente)
            return;
        planoId = t.getString("Plano");
        hechos = t.getInt("Hechos");
        total = t.getInt("Total");
        fuera = t.getInt("Fuera");
        cambios = t.getInt("Cambios");
        estado = t.getString("Estado");
        if (t.contains("Materiales")) {
            List<Material> l = new ArrayList<>();
            for (Tag x : t.getList("Materiales", Tag.TAG_COMPOUND)) {
                CompoundTag c = (CompoundTag) x;
                l.add(new Material(ItemStack.parseOptional(reg, c.getCompound("S")), c.getInt("F"), c.getInt("H")));
            }
            materiales = l;
        }
    }
}
