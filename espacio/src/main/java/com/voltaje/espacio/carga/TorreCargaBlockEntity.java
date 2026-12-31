package com.voltaje.espacio.carga;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.Nombrable;
import com.voltaje.espacio.cohete.CoheteLunarEntity;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.mundo.Astro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * La torre de carga: lo que se le mete va al cohete de la plataforma de al lado, y cuando está listo lo manda a otra torre, que lo
 * descarga y se lo deja a los cables y tuberías. Cuatro maneras de salir, y con un pulso de redstone sale en cualquiera de ellas.
 */
public class TorreCargaBlockEntity extends AparatoBlockEntity implements MenuProvider, Nombrable {

    /** Cuándo sale el cohete. */
    public enum Salida {
        MANO("A mano", "Sale con el botón o con redstone"),
        CARGA("Con algo", "Sale 10 segundos después de cargar lo último"),
        LLENO("Lleno", "Espera a que se llene del todo"),
        SIEMPRE("Siempre", "Va y viene sin parar, aunque vaya vacío");

        public final String nombre, ayuda;

        Salida(String nombre, String ayuda) {
            this.nombre = nombre;
            this.ayuda = ayuda;
        }
    }

    public static final int MAX_NOMBRE = 20, POR_MONTON = 200, ESPERA = 200;
    private static final String[] NOMBRES = { "Base", "Colonia", "Mina", "Terminal", "Fábrica" };

    private UUID id = UUID.randomUUID();
    private String torre = "Torre";
    private Salida salida = Salida.MANO;
    @Nullable
    private UUID destino;
    @Nullable
    private BlockPos plataforma;
    @Nullable
    private CoheteCargaEntity cohete;
    /** Ticks que lleva el cohete aquí sin que le entre ni le salga nada. */
    private int quieto = 0, mirar = 0;
    private boolean senal = false, forzado = false;
    /** Para la pantalla: cómo va, adónde manda y lo que lleva el cohete. */
    private String estado = "", destinoNombre = "";
    private int destinos = 0, gasolina = -1, llenos = 0;
    /** Lo estirado que está el brazo, de 0 a 1 (solo para dibujarlo). */
    public float brazo = 0, brazoAntes = 0;

    private final ItemStackHandler entrada = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final ItemStackHandler llegadas = new ItemStackHandler(27) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** Por fuera se mete en la salida y se saca de las llegadas. */
    private final IItemHandler fuera = new IItemHandler() {
        public int getSlots() { return 54; }
        public ItemStack getStackInSlot(int i) { return i < 27 ? entrada.getStackInSlot(i) : llegadas.getStackInSlot(i - 27); }
        public ItemStack insertItem(int i, ItemStack s, boolean simular) { return i < 27 ? entrada.insertItem(i, s, simular) : s; }
        public ItemStack extractItem(int i, int n, boolean simular) { return i < 27 ? ItemStack.EMPTY : llegadas.extractItem(i - 27, n, simular); }
        public int getSlotLimit(int i) { return 64; }
        public boolean isItemValid(int i, ItemStack s) { return i < 27; }
    };

    public TorreCargaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 5_000);
    }

    public ItemStackHandler entrada() {
        return entrada;
    }

    public ItemStackHandler llegadas() {
        return llegadas;
    }

    public IItemHandler objetos() {
        return fuera;
    }

    // ------------------------------------------------------------------ para la pantalla

    public String torre() {
        return torre;
    }

    public Salida salida() {
        return salida;
    }

    public String estado() {
        return estado;
    }

    /** Si lo que mueve ahora es lo que ha traído el cohete. */
    public boolean descarga() {
        return estado.startsWith("Desc");
    }

    public String destinoNombre() {
        return destinoNombre;
    }

    public int destinos() {
        return destinos;
    }

    /** La gasolina del cohete, o -1 si no hay cohete. */
    public int gasolina() {
        return gasolina;
    }

    public int llenos() {
        return llenos;
    }

    @Override
    public String nombre() {
        return "Torre de carga: " + torre;
    }

    /** La redstone no la para: es para mandar el cohete. */
    @Override
    public boolean parada() {
        return false;
    }

    // ------------------------------------------------------------------ ajustes

    void nombrePorDefecto(ItemStack s) {
        Component c = s.get(DataComponents.CUSTOM_NAME);
        String donde = Astro.de(level) == Astro.LUNA ? " lunar" : Astro.de(level) == Astro.MARTE ? " marciana" : Astro.de(level) == Astro.ORBITA ? " orbital" : Astro.de(level) == Astro.EUROPA ? " europea" : Astro.de(level) == Astro.VENUS ? " venusiana" : Astro.de(level) == Astro.ASTEROIDES ? " del cinturón" : " terrestre";
        nombrar(c != null ? c.getString() : NOMBRES[level.random.nextInt(NOMBRES.length)] + donde);
        mirarSenal();
    }

    @Override
    public void nombrar(String n) {
        n = n.replaceAll("[\\p{Cntrl}§]", "").strip();
        torre = n.isEmpty() ? "Torre" : n.length() > MAX_NOMBRE ? n.substring(0, MAX_NOMBRE) : n;
        mirar = 0;
        setChanged();
        sendData();
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (!(level instanceof ServerLevel server))
            return;
        switch (campo) {
            case 0 -> salida = Salida.values()[Math.floorMod(valor, Salida.values().length)];
            case 1 -> {
                String pega = lanzar(server);
                if (pega != null)
                    p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.RED), true);
                else if (p instanceof ServerPlayer sp)
                    Logro.dar(sp, "carga");
            }
            case 2 -> {
                List<RegistroCarga.Torre> l = RegistroCarga.de(server.getServer()).destinos(id);
                if (!l.isEmpty()) {
                    int i = 0;
                    for (int k = 0; k < l.size(); k++)
                        if (l.get(k).id.equals(destino))
                            i = k + valor;
                    destino = l.get(Math.floorMod(i, l.size())).id;
                }
            }
            default -> {
            }
        }
        mirar = 0;
        setChanged();
    }

    public void mirarSenal() {
        boolean hay = false;
        for (int i = 0; i < TorreCargaBlock.ALTO; i++)
            hay |= level.hasNeighborSignal(worldPosition.above(i));
        if (hay && !senal && level instanceof ServerLevel server)
            lanzar(server);
        senal = hay;
    }

    // ------------------------------------------------------------------ el trabajo

    @Override
    protected boolean trabajar(ServerLevel server) {
        if (--mirar <= 0) {
            mirar = 20;
            buscar(server);
        }
        CoheteCargaEntity c = cohete;
        if (c == null || c.isRemoved() || c.estado() != CoheteLunarEntity.TIERRA)
            return false;
        quieto++;
        boolean mueve = false;
        if (server.getGameTime() % 5 == 0)
            mueve = c.porDescargar() ? descargar(server, c) : cargar(server, c);
        if (mueve)
            quieto = 0;
        if (server.getGameTime() % 10 == 0 && !c.porDescargar() && quieto > 20 && toca(c)) {
            String pega = lanzar(server);
            if (pega != null)
                estado = pega;
        }
        return quieto < 12;
    }

    /** Si según el modo elegido ya tiene que salir. */
    private boolean toca(CoheteCargaEntity c) {
        return switch (salida) {
            case MANO -> false;
            case CARGA -> c.llenos() > 0 && quieto >= ESPERA || c.llenos() == CoheteCargaEntity.HUECOS;
            case LLENO -> c.llenos() == CoheteCargaEntity.HUECOS && quieto >= 40;
            case SIEMPRE -> quieto >= ESPERA;
        };
    }

    private boolean cargar(ServerLevel server, CoheteCargaEntity c) {
        if (energia.getEnergyStored() < POR_MONTON)
            return false;
        for (int i = 0; i < entrada.getSlots(); i++) {
            ItemStack s = entrada.getStackInSlot(i);
            ItemStack queda = s.isEmpty() ? s : c.meter(s);
            if (queda.getCount() == s.getCount())
                continue;
            gastar(POR_MONTON);
            entrada.setStackInSlot(i, queda);
            sonar(server, 1);
            return true;
        }
        return false;
    }

    private boolean descargar(ServerLevel server, CoheteCargaEntity c) {
        ItemStack s = c.primero();
        if (s.isEmpty() || energia.getEnergyStored() < POR_MONTON)
            return false;
        ItemStack queda = ItemHandlerHelper.insertItemStacked(llegadas, s.copy(), false);
        if (queda.getCount() == s.getCount())
            return false;
        gastar(POR_MONTON);
        c.sacar(s, queda);
        sonar(server, 0.7f);
        return true;
    }

    private void sonar(ServerLevel server, float tono) {
        server.playSound(null, worldPosition.above(2), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.BLOCKS, 0.5f, tono);
    }

    /** Intenta mandar el cohete. Devuelve lo que se lo impide, o null si ya sale. */
    @Nullable
    private String lanzar(ServerLevel server) {
        CoheteCargaEntity c = cohete;
        if (plataforma == null)
            return "Falta la plataforma de lanzamiento al lado";
        if (c == null || c.isRemoved())
            return "No hay cohete de carga en la plataforma";
        if (c.estado() != CoheteLunarEntity.TIERRA)
            return "Ya está saliendo";
        if (c.porDescargar())
            return "Aún se está descargando";
        RegistroCarga r = RegistroCarga.de(server.getServer());
        RegistroCarga.Torre t = r.torre(destino);
        if (t == null || t.plataforma == null)
            return destinos > 0 ? "Elige un destino" : "Elige un destino: hace falta otra torre";
        long hora = server.getServer().overworld().getGameTime();
        if (r.ocupada(t, hora))
            return "Hay otro cohete en " + t.nombre;
        ServerLevel d = server.getServer().getLevel(t.mundo);
        Astro aqui = Astro.de(server), alla = Astro.de(d);
        int pide = CoheteCargaEntity.coste(aqui, alla) * (alla == Astro.TIERRA ? 1 : 2);
        if (c.getGasolina() < pide)
            return "Le falta gasolina: " + c.getGasolina() + " / " + pide + " mB";
        if (!server.canSeeSky(BlockPos.containing(c.getX(), c.getY() + c.getBbHeight() + 1, c.getZ())))
            return "Encima tiene que verse el cielo";
        r.pedir(t.id, hora + 20 * 40);
        c.mandar(t.id);
        quieto = 0;
        estado = "Despegando hacia " + t.nombre;
        sendData();
        return null;
    }

    /** Cada segundo: la plataforma, el cohete que hay encima y lo que saben las demás torres. */
    private void buscar(ServerLevel server) {
        BlockPos antes = plataforma;
        plataforma = null;
        for (Direction d : Direction.Plane.HORIZONTAL)
            if (plataforma == null)
                plataforma = TorreCargaBlock.junto(server, worldPosition, d);
        if (antes != null && !antes.equals(plataforma))
            soltar(server, antes);
        cohete = null;
        boolean ocupada = false;
        String e = plataforma == null ? "Ponla al lado de una plataforma" : "Esperando un cohete";
        if (plataforma != null) {
            // también los que bajan hacia ella
            for (CoheteLunarEntity c : server.getEntitiesOfClass(CoheteLunarEntity.class, new AABB(plataforma).inflate(0.4, 0, 0.4).expandTowards(0, 260, 0))) {
                ocupada = true;
                if (c instanceof CoheteCargaEntity g && (cohete == null || g.getY() < cohete.getY()))
                    cohete = g;
            }
            if (ocupada && cohete == null)
                e = "La ocupa otro cohete";
        }
        RegistroCarga r = RegistroCarga.de(server.getServer());
        r.apuntar(id, server, worldPosition, plataforma, torre, ocupada);
        RegistroCarga.Torre t = r.torre(destino);
        if (t != null && t.plataforma == null)
            t = null;
        List<RegistroCarga.Torre> todas = r.destinos(id);
        // si no tenía destino, o su torre ya no existe y solo queda otra, va a esa
        if (t == null && (destino == null && !todas.isEmpty() || r.torre(destino) == null && todas.size() == 1))
            destino = (t = todas.get(0)).id;
        destinos = todas.size();
        destinoNombre = t == null ? "" : t.nombre;
        CoheteCargaEntity c = cohete;
        gasolina = c == null ? -1 : c.getGasolina();
        llenos = c == null ? 0 : c.llenos();
        if (c != null)
            e = switch (c.estado()) {
                case CoheteLunarEntity.CUENTA, CoheteLunarEntity.SUBIENDO -> "Despegando hacia " + destinoNombre;
                case CoheteLunarEntity.BAJANDO -> "Aterrizando";
                default -> fe() < POR_MONTON ? "Sin energía para mover la carga" : c.porDescargar() ? quieto > 40 ? "Llegadas llenas: vacíalas" : "Descargando" : quieto < 20 ? "Cargando"
                        : salida == Salida.MANO ? "Listo para salir" : toca(c) ? estado : salida == Salida.LLENO ? "Esperando a llenarse" : "Listo: esperando carga";
            };
        else if (r.vieneAlguien(id, server.getServer().overworld().getGameTime()))
            e = "Un cohete viene de camino";
        estado = e;
        // mientras haya trabajo, el sitio sigue cargado aunque no quede nadie en este mundo
        boolean quiere = plataforma != null && (c != null && (c.estado() != CoheteLunarEntity.TIERRA || c.porDescargar() || salida != Salida.MANO || quieto < ESPERA)
                || r.vieneAlguien(id, server.getServer().overworld().getGameTime()));
        if (plataforma != null && (quiere || forzado)) {
            RegistroCarga.CONTROLADOR.forceChunk(server, plataforma, plataforma.getX() >> 4, plataforma.getZ() >> 4, quiere, true);
            forzado = quiere;
        }
        setChanged();
    }

    private static void soltar(ServerLevel server, BlockPos p) {
        RegistroCarga.CONTROLADOR.forceChunk(server, p, p.getX() >> 4, p.getZ() >> 4, false, true);
    }

    // ------------------------------------------------------------------ dibujo y sonido

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide)
            return;
        brazoAntes = brazo;
        // se acerca al cohete cuando está posado, y se aparta en cuanto va a salir
        boolean cerca = gasolina >= 0 && !estado.startsWith("Desp") && !estado.startsWith("Aterr");
        brazo = Mth.clamp(brazo + (cerca ? 0.04f : -0.06f), 0, 1);
    }

    /** Para las escenas de ayuda. */
    public void demo(boolean conCohete, boolean trabajando, String como) {
        gasolina = conCohete ? 8_000 : -1;
        estado = como;
        marcha = trabajando;
    }

    // ------------------------------------------------------------------ manos, menú y roturas

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        return false;
    }

    @Override
    public void alRomper() {
        if (!(level instanceof ServerLevel server))
            return;
        for (ItemStackHandler h : new ItemStackHandler[] { entrada, llegadas })
            for (int i = 0; i < h.getSlots(); i++)
                Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, h.getStackInSlot(i));
        RegistroCarga.de(server.getServer()).borrar(id);
        if (plataforma != null)
            soltar(server, plataforma);
    }

    @Override
    public Component getDisplayName() {
        return Component.literal("Torre de carga");
    }

    @Override
    public AbstractContainerMenu createMenu(int n, Inventory inv, Player p) {
        return new TorreCargaMenu(n, inv, this);
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + estado).withStyle(ChatFormatting.GREEN));
        if (!destinoNombre.isEmpty())
            t.add(Component.literal("    Manda a: " + destinoNombre).withStyle(ChatFormatting.GRAY));
        if (gasolina >= 0)
            t.add(Component.literal("    Cohete: " + llenos + " / 27 huecos, " + gasolina + " mB").withStyle(ChatFormatting.GRAY));
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Torre", torre);
        tag.putInt("Salida", salida.ordinal());
        if (clientPacket) {
            tag.putString("Estado", estado);
            tag.putString("DestinoNombre", destinoNombre);
            tag.putInt("Destinos", destinos);
            tag.putInt("Gasolina", gasolina);
            tag.putInt("Llenos", llenos);
            return;
        }
        tag.putUUID("Id", id);
        if (destino != null)
            tag.putUUID("Destino", destino);
        tag.put("Entrada", entrada.serializeNBT(registries));
        tag.put("Llegadas", llegadas.serializeNBT(registries));
        tag.putBoolean("Senal", senal);
        tag.putBoolean("Forzado", forzado);
        if (plataforma != null)
            tag.putLong("Plataforma", plataforma.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        torre = tag.contains("Torre") ? tag.getString("Torre") : "Torre";
        salida = Salida.values()[Math.floorMod(tag.getInt("Salida"), Salida.values().length)];
        if (clientPacket) {
            estado = tag.getString("Estado");
            destinoNombre = tag.getString("DestinoNombre");
            destinos = tag.getInt("Destinos");
            gasolina = tag.getInt("Gasolina");
            llenos = tag.getInt("Llenos");
            return;
        }
        if (tag.hasUUID("Id"))
            id = tag.getUUID("Id");
        destino = tag.hasUUID("Destino") ? tag.getUUID("Destino") : null;
        if (tag.contains("Entrada"))
            entrada.deserializeNBT(registries, tag.getCompound("Entrada"));
        if (tag.contains("Llegadas"))
            llegadas.deserializeNBT(registries, tag.getCompound("Llegadas"));
        senal = tag.getBoolean("Senal");
        forzado = tag.getBoolean("Forzado");
        plataforma = tag.contains("Plataforma") ? BlockPos.of(tag.getLong("Plataforma")) : null;
    }
}
