package com.voltaje.enjambre.nido;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.base.Almacen;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.colmena.Colmena;
import com.voltaje.enjambre.red.Red;
import com.voltaje.enjambre.ser.Absorber;
import com.voltaje.enjambre.ser.Ataques;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Habilidad.Coste;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** El nido: guarda masa, la fabrica con energía, refina minerales, recarga a su dueño, se defiende y crece. */
public class NidoBlockEntity extends SmartBlockEntity implements BloqueConBE.Usable, TieneEnergia, IHaveGoggleInformation {

    public static final int NIVELES = 5, HUECOS = 6, FE_REFINAR = 1_200;
    private static final int[] CABE = { 200, 400, 800, 1_600, 3_200 }, TARDA = { 100, 60, 35, 22, 14 };
    private static final float[] SACA = { 2, 2.5f, 3, 3, 3.5f };
    /** Lo que cuesta pasar a cada nivel desde el anterior: la masa del nido y las materias del dueño. */
    public static final int[] MASA_CRECER = { 120, 300, 600, 1_200 };
    public static final List<List<Coste>> CRECER = List.of(List.of(new Coste(Materia.HIERRO, 32), new Coste(Materia.CRISTAL, 16)), List.of(new Coste(Materia.ACERO, 24), new Coste(Materia.DIAMANTE, 6), new Coste(Materia.ENDER, 4)),
            List.of(new Coste(Materia.OBSIDIANA, 16), new Coste(Materia.ORO, 24), new Coste(Materia.DIAMANTE, 10)), List.of(new Coste(Materia.NETHERITA, 4), new Coste(Materia.ACERO, 48), new Coste(Materia.CRISTAL, 48)));
    /** Lo que se le puede pedir desde su pantalla. */
    public static final int DAR = 0, COGER = 1, METER = 2, SACAR = 3, SUBIR = 4, BUSCAR = 5, LEVANTAR = 6;
    /** Desde qué nivel nota dónde está la otra colmena. */
    public static final int NOTA = 3;
    private static final Map<Level, Set<NidoBlockEntity>> VIVOS = new WeakHashMap<>();

    private final MotorEnergyStorage energia = new MotorEnergyStorage(200_000, 8_000);
    public final ItemStackHandler entra = new ItemStackHandler(HUECOS) {
        @Override
        public boolean isItemValid(int i, ItemStack s) {
            return refina(s);
        }

        @Override
        protected void onContentsChanged(int i) {
            setChanged();
        }
    }, sale = new ItemStackHandler(HUECOS) {
        @Override
        protected void onContentsChanged(int i) {
            setChanged();
        }
    };
    private static final int[] GUARDA_CABE = { 2_000, 8_000, 24_000, 64_000, 160_000 };
    /** Lo que se puede encender y apagar: refinar lo que trae el extractor, guardar lo refinado, dejar que los tubos saquen de la despensa, extenderse y sacar púas del manto. */
    public static final int REFINA = 1, GUARDA = 2, ABIERTO = 4, CRECE = 8, PUAS = 16, TODOS = 31;
    public int ajustes = TODOS;
    public final Almacen almacen = new Almacen(() -> GUARDA_CABE[Math.clamp(this.nivel, 1, NIVELES) - 1], this::setChanged);
    public final Colonia colonia = new Colonia(this);
    public final com.voltaje.enjambre.colmena.Guerra guerra = new com.voltaje.enjambre.colmena.Guerra(this);
    /** Los muros y las puertas que tiene apuntados: dónde, y de qué clase (0 muro, 1 y 2 puerta según hacia dónde se cruza). */
    private final it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap muros = new it.unimi.dsi.fastutil.longs.Long2ByteLinkedOpenHashMap();
    private static final int MUROS = 6_000;
    /** Lo que está levantando (o recogiendo), por qué pieza va, y si ya tiene su cúpula y su muralla. */
    public int plano = Plano.NADA, radioMuralla = 20, muralla = 0, hecho = 0, piezas = 0;
    public boolean cupula = false, retira = false, obraSinMasa = false;
    @Nullable
    private List<Plano.Pieza> lista;
    /** Dónde estaba plantado cuando levantó lo que tiene. */
    private BlockPos antes = BlockPos.ZERO;
    /** Cuántas constructoras le están echando una mano en este momento. */
    private int ayudas = 0;
    /** Por los tubos entra mineral y salen lingotes, y detrás va la despensa. */
    public final IItemHandler tubos = new IItemHandler() {
        @Override
        public int getSlots() {
            return HUECOS * 2 + almacen.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int i) {
            return i < HUECOS ? entra.getStackInSlot(i) : i < HUECOS * 2 ? sale.getStackInSlot(i - HUECOS) : ajuste(ABIERTO) ? almacen.getStackInSlot(i - HUECOS * 2) : ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int i, ItemStack s, boolean prueba) {
            return i < HUECOS ? entra.insertItem(i, s, prueba) : i < HUECOS * 2 || ajuste(REFINA) && refina(s) ? s : almacen.mete(s, prueba);
        }

        @Override
        public ItemStack extractItem(int i, int n, boolean prueba) {
            return i < HUECOS ? ItemStack.EMPTY : i < HUECOS * 2 ? sale.extractItem(i - HUECOS, n, prueba) : ajuste(ABIERTO) ? almacen.extractItem(i - HUECOS * 2, n, prueba) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int i) {
            return 64;
        }

        @Override
        public boolean isItemValid(int i, ItemStack s) {
            return i < HUECOS ? refina(s) : i >= HUECOS * 2 && !(ajuste(REFINA) && refina(s));
        }
    };
    @Nullable
    public UUID dueno;
    public String nombre = "";
    public int nivel = 1, color = Cuerpo.COLORES[0], avance = 0, ticks = 0;
    public float masa = 30;
    /** Lo que se ve de crecido, que va poco a poco (solo para el dibujo). */
    public float crecido = 0, crecidoAntes = 0;

    public NidoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> l) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    // ------------------------------------------------------------------ encontrarlo

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide)
            VIVOS.computeIfAbsent(level, x -> Collections.newSetFromMap(new WeakHashMap<>())).add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        // (en el juego de cada uno no se apunta ninguno: ahí no hay lista de la que quitarlo)
        Set<NidoBlockEntity> s = level == null ? null : VIVOS.get(level);
        if (s != null)
            s.remove(this);
        guerra.cerrar();
    }

    private static Iterable<NidoBlockEntity> vivos(Level l) {
        return List.copyOf(VIVOS.getOrDefault(l, Set.of()));
    }

    public static boolean hay(Level l, BlockPos q, double lejos) {
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.worldPosition.distSqr(q) < lejos * lejos)
                return true;
        return false;
    }

    /** El nido que tiene ese sitio en su red, o que toca su manto. */
    @Nullable
    public static NidoBlockEntity de(Level l, BlockPos q) {
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.colonia.toca(q))
                return n;
        return null;
    }

    /** El nido de ese jugador que llega hasta ahí. */
    @Nullable
    public static NidoBlockEntity alcanza(Level l, BlockPos q, Player p) {
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.es(p) && n.colonia.cabe(q))
                return n;
        return null;
    }

    /** El nido que tiene apuntado ese muro. */
    @Nullable
    public static NidoBlockEntity recuerda(Level l, BlockPos q) {
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.muros.containsKey(q.asLong()))
                return n;
        return null;
    }

    /** El edificio de ese jugador más cercano que valga. */
    @Nullable
    public static <T extends com.voltaje.enjambre.base.EdificioBlockEntity> T edificio(ServerLevel l, Player p, Class<T> clase, BlockPos q, java.util.function.Predicate<T> vale) {
        T mejor = null;
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.es(p))
                for (var e : n.colonia.edificios)
                    if (clase.isInstance(e) && !e.isRemoved() && e.listo() && vale.test(clase.cast(e)) && (mejor == null || e.getBlockPos().distSqr(q) < mejor.getBlockPos().distSqr(q)))
                        mejor = clase.cast(e);
        return mejor;
    }

    public void recordar(BlockPos q, BlockState st, ServerPlayer p) {
        if (muros.size() >= MUROS)
            return;
        muros.put(q.asLong(), st.getBlock() instanceof com.voltaje.enjambre.base.MembranaBlock ? Plano.MEMBRANA : (byte) (st.getBlock() instanceof com.voltaje.enjambre.base.PuertaBlock ? st.getValue(com.voltaje.enjambre.base.PuertaBlock.EJE) == net.minecraft.core.Direction.Axis.X ? 1 : 2 : 0));
        setChanged();
        if (muros.size() == 20)
            Logros.dar(p, "muro");
    }

    public void olvidar(BlockPos q) {
        muros.remove(q.asLong());
        setChanged();
    }

    public int muros() {
        return muros.size();
    }

    /** Repasa los muros, unos cuantos cada vez, y hace brotar los que falten. */
    private void curar(ServerLevel l) {
        for (int i = Math.min(80, muros.size()), brotan = 0; i > 0 && brotan < 4; i--) {
            long k = muros.firstLongKey();
            byte que = muros.getAndMoveToLast(k);
            BlockPos q = BlockPos.of(k);
            if (!l.isLoaded(q))
                continue;
            BlockState st = l.getBlockState(q);
            if (st.getBlock() instanceof com.voltaje.enjambre.base.MuroBlock || st.getBlock() instanceof com.voltaje.enjambre.base.PuertaBlock || !st.canBeReplaced())
                continue;
            BlockState nuevo = que == Plano.MEMBRANA ? Plano.estado(que) : que == 0 ? com.voltaje.enjambre.EnjambreBlocks.MURO.getDefaultState().setValue(com.voltaje.enjambre.base.MuroBlock.BROTE, 0)
                    : com.voltaje.enjambre.EnjambreBlocks.PUERTA.getDefaultState().setValue(com.voltaje.enjambre.base.PuertaBlock.EJE, que == 1 ? net.minecraft.core.Direction.Axis.X : net.minecraft.core.Direction.Axis.Z);
            if (masa < 2 || !l.isUnobstructed(nuevo, q, net.minecraft.world.phys.shapes.CollisionContext.empty()))
                continue;
            masa -= 1;
            brotan++;
            l.setBlockAndUpdate(q, nuevo);
            if ((que == 1 || que == 2) && l.getBlockEntity(q) instanceof com.voltaje.enjambre.base.PuertaBlockEntity e) {
                e.dueno = dueno;
                e.color = color;
                e.sendData();
            }
            if (brotan == 1) {
                l.playSound(null, q, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.6f, 0.9f + l.random.nextFloat() * 0.3f);
                l.sendParticles(EnjambreRegistro.CHISPA.get(), q.getX() + 0.5, q.getY() + 0.4, q.getZ() + 0.5, 12, 0.3, 0.2, 0.3, 0.02);
                setChanged();
                if (dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p)
                    Logros.dar(p, "curar");
            }
        }
    }

    // ------------------------------------------------------------------ las obras: la cúpula y la muralla

    /** Empieza a levantarla o, si ya está, a recogerla. */
    public boolean obra(int que, int radio) {
        if (plano != Plano.NADA || !(level instanceof ServerLevel))
            return false;
        retira = que == Plano.CUPULA ? cupula : muralla > 0;
        plano = que;
        if (que == Plano.MURALLA && !retira)
            radioMuralla = Math.clamp(radio, Plano.MIN, Math.min(Plano.MAX, colonia.lejos()));
        lista = null;
        planear();
        hecho = retira ? lista.size() : 0;
        setChanged();
        sendData();
        return true;
    }

    private void planear() {
        if (lista == null)
            lista = plano == Plano.CUPULA ? Plano.cupula(worldPosition) : Plano.muralla(level, worldPosition, radioMuralla);
        piezas = lista.size();
    }

    /** La pieza por la que va, para que las constructoras sepan dónde ponerse. */
    @Nullable
    public BlockPos obrando() {
        return plano == Plano.NADA || lista == null || lista.isEmpty() ? null : lista.get(Math.clamp(hecho, 0, lista.size() - 1)).sitio();
    }

    public void ayudar() {
        ayudas++;
    }

    private void construir(ServerLevel l) {
        int ritmo = 1 + Math.min(6, ayudas);
        ayudas = 0;
        if (plano == Plano.NADA)
            return;
        planear();
        boolean seca = !retira && masa < 25;
        if (seca != obraSinMasa) {
            obraSinMasa = seca;
            sendData();
        }
        if (seca)
            return;
        // las que ya están bien no cuentan
        for (int puestas = 0, vistas = 0; puestas < ritmo && vistas < 80; vistas++) {
            if (retira ? hecho <= 0 : hecho >= lista.size()) {
                acabar(l);
                return;
            }
            Plano.Pieza z = lista.get(retira ? --hecho : hecho++);
            BlockPos q = z.sitio();
            if (!l.isLoaded(q)) {
                hecho += retira ? 1 : -1;
                return;
            }
            BlockState st = l.getBlockState(q);
            if (retira) {
                if (z.que() == Plano.HUECO || !Plano.puesta(st, z.que()))
                    continue;
                olvidar(q);
                l.removeBlock(q, false);
                masa = Math.min(cabe(), masa + 0.1f);
            } else if (z.que() == Plano.HUECO) {
                // lo de dentro: la tierra y la piedra, a la despensa. Lo demás no se toca
                if (st.isAir() || st.is(com.voltaje.enjambre.EnjambreBlocks.MANTO.get()) || !Plano.natural(st))
                    continue;
                if (!st.canBeReplaced())
                    for (ItemStack s : net.minecraft.world.level.block.Block.getDrops(st, l, q, null))
                        almacen.mete(s, false);
                l.removeBlock(q, false);
            } else {
                if (Plano.puesta(st, z.que())) {
                    muros.put(q.asLong(), z.que());
                    continue;
                }
                if (!Plano.natural(st) && !st.canBeReplaced() || !l.getEntitiesOfClass(Player.class, new AABB(q)).isEmpty())
                    continue;
                poner(l, q, z.que());
                masa -= 0.25f;
            }
            puestas++;
            if (ticks % 6 == 0 && puestas == 1) {
                l.playSound(null, q, retira ? EnjambreRegistro.SON_ABSORBER.get() : EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.5f, 0.8f + l.random.nextFloat() * 0.4f);
                l.sendParticles(EnjambreRegistro.CHISPA.get(), q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 8, 0.4, 0.3, 0.4, 0.03);
            }
        }
        setChanged();
    }

    /** La obra que tenga a medias, acabada ya: para las órdenes y las fotos. */
    public void deGolpe() {
        for (int i = 0; i < 20_000 && plano != Plano.NADA && level instanceof ServerLevel l; i++) {
            masa = Math.max(masa, 100);
            construir(l);
        }
    }

    private void poner(ServerLevel l, BlockPos q, byte que) {
        l.setBlockAndUpdate(q, Plano.estado(que));
        muros.put(q.asLong(), que);
        if (l.getBlockEntity(q) instanceof com.voltaje.enjambre.base.PuertaBlockEntity e) {
            e.dueno = dueno;
            e.color = color;
            e.sendData();
        }
    }

    private void acabar(ServerLevel l) {
        ServerPlayer p = dueno == null ? null : l.getServer().getPlayerList().getPlayer(dueno);
        if (plano == Plano.CUPULA)
            cupula = !retira;
        else
            muralla = retira ? 0 : radioMuralla;
        if (p != null && !retira) {
            Cuerpo.decir(p, plano == Plano.CUPULA ? "La colmena está en pie. Entra" : "La muralla está cerrada");
            Logros.dar(p, plano == Plano.CUPULA ? "cupula" : "muralla");
        }
        if (!retira) {
            l.playSound(null, worldPosition, EnjambreRegistro.SON_TITAN.get(), SoundSource.BLOCKS, 2, 0.8f);
            Red.efecto(l, Red.ONDA, p, worldPosition.getBottomCenter(), plano == Plano.CUPULA ? Plano.RADIO : 8, color);
        }
        plano = Plano.NADA;
        lista = null;
        hecho = piezas = 0;
        setChanged();
        sendData();
    }

    /** Púas: cualquier enemigo que pise el manto, esté donde esté, se lleva un pinchazo. */
    private void pinchar(ServerLevel l) {
        int r = colonia.lejos(), n = 0;
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r, Math.min(r, 24), r), x -> x instanceof Enemy && x.isAlive() && !x.isInvulnerable() && x.getY() - Math.floor(x.getY()) < 0.3)) {
            if (masa < 8 || n >= 6)
                return;
            if (Cuerpo.alien(v) != null || !l.getBlockState(v.blockPosition()).is(com.voltaje.enjambre.EnjambreBlocks.MANTO.get()) || !colonia.tiene(v.blockPosition()))
                continue;
            masa -= 0.5f;
            n++;
            Red.efecto(l, Red.PINCHO, v, v.position(), 0.7f, color);
            v.invulnerableTime = 0;
            v.hurt(l.damageSources().stalagmite(), 2 + 1.5f * nivel);
            l.playSound(null, v.blockPosition(), EnjambreRegistro.SON_PINCHO.get(), SoundSource.BLOCKS, 0.5f, 1.2f);
        }
    }

    /** Energía que le llega por dentro, de sus propios edificios. */
    public void meter(int fe) {
        energia.setEnergy(Math.min(energia.getMaxEnergyStored(), energia.getEnergyStored() + fe));
        setChanged();
    }

    public boolean ajuste(int cual) {
        return (ajustes & cual) != 0;
    }

    /** Gasta esa energía si la hay. */
    public boolean gastar(int fe) {
        if (energia.getEnergyStored() < fe)
            return false;
        energia.consume(fe);
        setChanged();
        return true;
    }

    /** Lo que traen sus edificios: el mineral, a refinar si puede, y lo demás a la despensa. */
    public void recibe(ItemStack s) {
        if (ajuste(REFINA) && refina(s))
            s = ItemHandlerHelper.insertItemStacked(entra, s, false);
        almacen.mete(s, false);
    }

    /** El nido de ese jugador, si está a menos de esa distancia. */
    @Nullable
    public static NidoBlockEntity cerca(Level l, BlockPos q, Player p, double lejos) {
        for (NidoBlockEntity n : vivos(l))
            if (!n.isRemoved() && n.es(p) && n.worldPosition.distSqr(q) < lejos * lejos)
                return n;
        return null;
    }

    /** Su nido, si está cargado. */
    @Nullable
    public static NidoBlockEntity suyo(ServerPlayer p, Cuerpo c) {
        if (c.hogar == null)
            return null;
        ServerLevel l = p.server.getLevel(c.hogar.dimension());
        if (l == null || !l.isLoaded(c.hogar.pos()))
            return null;
        if (l.getBlockEntity(c.hogar.pos()) instanceof NidoBlockEntity n && n.es(p))
            return n;
        // ya no está: se lo han roto
        c.hogar = null;
        c.nido = 0;
        c.avisar();
        return null;
    }

    public boolean es(Player p) {
        return p.getUUID().equals(dueno);
    }

    public int cabe() {
        return CABE[Math.clamp(nivel, 1, NIVELES) - 1];
    }

    public int tarda() {
        return TARDA[Math.clamp(nivel, 1, NIVELES) - 1];
    }

    public float saca() {
        return SACA[Math.clamp(nivel, 1, NIVELES) - 1];
    }

    public int radio() {
        return 4 + 2 * nivel;
    }

    public void ganar(float n) {
        masa = Math.clamp(masa + n, 0, cabe());
        setChanged();
    }

    void plantar(ServerPlayer p) {
        Cuerpo c = Cuerpo.alien(p);
        if (c == null) {
            p.displayClientMessage(Component.literal("Se queda quieto. Solo obedece a un enjambre").withStyle(ChatFormatting.DARK_AQUA), true);
            return;
        }
        // si viene de otro sitio, lo que dejó levantado allí ya no es cosa suya
        muros.keySet().removeIf(k -> !colonia.cabe(BlockPos.of(k)));
        if (!worldPosition.equals(antes)) {
            plano = Plano.NADA;
            cupula = false;
            muralla = 0;
        }
        antes = worldPosition;
        dueno = p.getUUID();
        nombre = p.getGameProfile().getName();
        color = c.color;
        c.hogar = GlobalPos.of(level.dimension(), worldPosition);
        c.nido = nivel;
        c.avisar();
        level.playSound(null, worldPosition, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 1, 1);
        Cuerpo.decir(p, "Este es nuestro hogar. Dale energía y crecerá con nosotros");
        Logros.dar(p, "nido");
        sendData();
    }

    @Override
    public void usar(Player p, boolean agachado) {
        if (!(p instanceof ServerPlayer sp))
            return;
        if (Cuerpo.alien(p) == null) {
            p.displayClientMessage(Component.literal("El nido se encoge al tocarlo. No parece para humanos").withStyle(ChatFormatting.DARK_AQUA), true);
            return;
        }
        if (dueno == null)
            plantar(sp);
        sendData();
        Red.nido(sp, worldPosition);
    }

    // ------------------------------------------------------------------ refinar

    public static boolean refina(ItemStack s) {
        return s.is(Tags.Items.ORES) || s.is(Tags.Items.RAW_MATERIALS);
    }

    /** Lo que sale de uno: lo del horno, multiplicado. */
    public static ItemStack refinado(Level l, ItemStack s, float saca) {
        if (!refina(s))
            return ItemStack.EMPTY;
        var r = l.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(s.copyWithCount(1)), l);
        ItemStack q = r.map(x -> x.value().getResultItem(l.registryAccess()).copy()).orElse(ItemStack.EMPTY);
        if (q.isEmpty())
            return q;
        // las menas que sueltan a puñados, a puñados
        float k = s.is(Tags.Items.ORES) && (q.is(Tags.Items.DUSTS) || q.is(net.minecraft.world.item.Items.LAPIS_LAZULI)) ? 3 : 1;
        q.setCount(Math.max(1, (int) Math.floor(q.getCount() * saca * k + (l.random.nextBoolean() ? 0.5f : 0))));
        return q;
    }

    private void refinar() {
        int i = 0;
        while (i < HUECOS && entra.getStackInSlot(i).isEmpty())
            i++;
        if (i == HUECOS || energia.getEnergyStored() < FE_REFINAR) {
            avance = 0;
            return;
        }
        if (++avance < tarda())
            return;
        avance = 0;
        ItemStack q = refinado(level, entra.getStackInSlot(i), saca());
        if (q.isEmpty() || !ItemHandlerHelper.insertItemStacked(sale, q, true).isEmpty())
            return;
        entra.extractItem(i, 1, false);
        ItemHandlerHelper.insertItemStacked(sale, q, false);
        energia.consume(FE_REFINAR);
        level.playSound(null, worldPosition, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.35f, 1.5f);
        if (level instanceof ServerLevel l && dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p)
            Logros.dar(p, "refinar");
        sendData();
    }

    /** El mineral que está deshaciendo ahora, para dibujarlo. */
    public ItemStack dentro() {
        for (int i = 0; i < HUECOS; i++)
            if (!entra.getStackInSlot(i).isEmpty())
                return entra.getStackInSlot(i);
        return ItemStack.EMPTY;
    }

    public boolean trabaja() {
        return avance > 0;
    }

    // ------------------------------------------------------------------ vivir

    @Override
    public void tick() {
        super.tick();
        ticks++;
        if (level.isClientSide) {
            crecidoAntes = crecido;
            crecido = net.minecraft.util.Mth.approach(crecido, nivel, 0.02f);
            if (avance > 0 && avance < tarda())
                avance++;
            return;
        }
        ServerLevel l = (ServerLevel) level;
        refinar();
        // la energía se vuelve masa
        if (ticks % 4 == 0 && masa < cabe() && energia.getEnergyStored() >= Absorber.FE) {
            int n = Math.min(nivel, energia.getEnergyStored() / Absorber.FE);
            energia.consume(n * Absorber.FE);
            ganar(n);
        }
        if (ticks % 5 == 0)
            recargar(l);
        if (nivel >= 2 && ticks % 25 == 0)
            defender(l);
        if (ajuste(PUAS) && ticks % 20 == 7)
            pinchar(l);
        if (ticks % 5 == 0 && !muros.isEmpty())
            curar(l);
        construir(l);
        colonia.tick(l);
        if (ticks % 20 == 11)
            guerra.tick(l);
        if (ticks % 10 == 0)
            ordenar();
        if (ticks % 20 == 0)
            sendData();
    }

    /** Va encima de la base andante, no en el suelo. */
    boolean suelto = false;

    /** Lo que sigue haciendo mientras anda: refinar y guardar. La energía no la vuelve masa, que hace falta para las patas. */
    void andar() {
        ticks++;
        refinar();
        if (ticks % 10 == 0)
            ordenar();
    }

    private void recargar(ServerLevel l) {
        for (Player p : l.players())
            recargar(l, p);
    }

    public void recargar(ServerLevel l, Player p) {
        Cuerpo c = Cuerpo.alien(p);
        if (c == null || masa < 1 || !es(p) || !p.isAlive() || c.nucleo > 0 || p.distanceToSqr(worldPosition.getCenter()) > radio() * radio() || c.masa >= c.max() - 0.5f)
            return;
        float n = Math.min(Math.min(nivel, masa), c.max() - c.masa);
        masa -= n;
        c.ganar(n);
        if (ticks % 10 == 0)
            Red.efecto(l, Red.TRAGA, p, worldPosition.getCenter().add(0, 0.6, 0), 0.35f, color);
        if (ticks % 30 == 0)
            l.playSound(null, worldPosition, EnjambreRegistro.SON_ABSORBER.get(), SoundSource.BLOCKS, 0.3f, 0.8f);
    }

    private void defender(ServerLevel l) {
        if (masa < 5 || dueno == null)
            return;
        LivingEntity v = null;
        double mejor = radio() * radio();
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(radio(), 4, radio()), x -> x instanceof Enemy && x.isAlive() && !x.isInvulnerable() && x.getY() - Math.floor(x.getY()) < 0.3))
            if (x.distanceToSqr(worldPosition.getCenter()) < mejor) {
                mejor = x.distanceToSqr(worldPosition.getCenter());
                v = x;
            }
        if (v == null)
            return;
        masa -= 2;
        Red.efecto(l, Red.PINCHO, v, v.position(), 0.9f + 0.15f * nivel, color);
        v.invulnerableTime = 0;
        v.hurt(l.damageSources().stalagmite(), nivel >= 3 ? 12 : 7);
        v.setDeltaMovement(v.getDeltaMovement().add(0, 0.45, 0));
        l.playSound(null, v.blockPosition(), EnjambreRegistro.SON_PINCHO.get(), SoundSource.BLOCKS, 0.8f, 1);
    }

    /** Con edificios a su cargo, guarda lo refinado en la despensa, y lo que quedó sin refinar vuelve a la cola. */
    private void ordenar() {
        if (ajuste(GUARDA) && (suelto || !colonia.edificios.isEmpty()))
            for (int i = 0; i < HUECOS; i++)
                if (!sale.getStackInSlot(i).isEmpty())
                    sale.setStackInSlot(i, almacen.mete(sale.getStackInSlot(i), false));
        if (ajuste(REFINA) && almacen.tipos() > 0 && entra.getStackInSlot(0).isEmpty() && energia.getEnergyStored() > FE_REFINAR * 4)
            entra.setStackInSlot(0, almacen.saca(x -> refina(x) && !refinado(level, x, 1).isEmpty(), 16, false));
    }

    // ------------------------------------------------------------------ lo que se le pide

    public boolean alcanza(Cuerpo c) {
        if (nivel >= NIVELES || masa < MASA_CRECER[nivel - 1])
            return false;
        for (Coste k : CRECER.get(nivel - 1))
            if (c.tiene(k.materia()) < k.cuanto())
                return false;
        return true;
    }

    public void pedir(ServerPlayer p, Cuerpo c, int que) {
        if (!es(p) || p.distanceToSqr(worldPosition.getCenter()) > 10 * 10)
            return;
        switch (que) {
            case DAR -> {
                float n = Math.min(Math.min(25, c.masa - 10), cabe() - masa);
                if (n > 0) {
                    c.masa -= n;
                    ganar(n);
                    Red.efecto((ServerLevel) level, Red.SALPICA, p, worldPosition.getCenter(), 0.5f, color);
                }
            }
            case COGER -> {
                float n = Math.min(Math.min(50, masa), c.max() - c.masa);
                if (n > 0) {
                    masa -= n;
                    c.ganar(n);
                    Red.efecto((ServerLevel) level, Red.TRAGA, p, worldPosition.getCenter(), 0.6f, color);
                }
            }
            case METER -> {
                for (int i = 0; i < p.getInventory().items.size(); i++) {
                    ItemStack s = p.getInventory().items.get(i);
                    if (refina(s) && !refinado(level, s, 1).isEmpty())
                        p.getInventory().items.set(i, ItemHandlerHelper.insertItemStacked(entra, s, false));
                }
            }
            case SACAR -> {
                for (int i = 0; i < HUECOS; i++) {
                    ItemStack s = sale.getStackInSlot(i).copy();
                    if (s.isEmpty())
                        continue;
                    com.voltaje.enjambre.ser.CuerpoEventos.guardar(p, s);
                    sale.setStackInSlot(i, s);
                }
            }
            case SUBIR -> {
                if (nivel >= NIVELES || !alcanza(c) && !p.hasInfiniteMaterials())
                    return;
                if (!p.hasInfiniteMaterials()) {
                    masa -= MASA_CRECER[nivel - 1];
                    for (Coste k : CRECER.get(nivel - 1))
                        c.materias[k.materia().ordinal()] -= k.cuanto();
                }
                nivel++;
                c.nido = nivel;
                level.playSound(null, worldPosition, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 1.3f, 0.8f);
                Red.efecto((ServerLevel) level, Red.ONDA, p, worldPosition.getBottomCenter(), 5, color);
                Cuerpo.decir(p, switch (nivel) {
                    case 2 -> "El nido crece. Ahora también nos defiende, y volveremos aquí si morimos";
                    case 3 -> "La aguja está entera. Desde aquí notamos a otra colmena. Y no es amiga";
                    case 4 -> "Ya no es un nido. La base puede levantarse y andar";
                    default -> "Somos la colmena. Levantemos la cúpula";
                });
                if (nivel == NOTA)
                    Logros.dar(p, "nido_grande");
                if (nivel == NIVELES)
                    Logros.dar(p, "nido_gigante");
            }
            case LEVANTAR -> {
                AndanteEntity.levantar((ServerLevel) level, this, p);
                return;
            }
            case BUSCAR -> {
                if (nivel >= NOTA)
                    Colmena.buscar(p, c);
            }
            default -> {
            }
        }
        c.avisar();
        setChanged();
        sendData();
    }

    public static final int VER = 0, COMPRAR = 1, TOMAR = 2, GUARDAR = 3, AJUSTE = 4;

    /** ¿Le llega para levantar eso? */
    public boolean alcanza(Cuerpo c, Edificio e) {
        if (nivel < e.nivel || masa < e.masa)
            return false;
        for (Coste k : e.cuesta)
            if (c.tiene(k.materia()) < k.cuanto())
                return false;
        return true;
    }

    /** ¿Lleva encima, o hay en la despensa, el núcleo de una reina? */
    public static boolean lleva(Player p) {
        return p.getInventory().hasAnyMatching(s -> s.is(com.voltaje.enjambre.EnjambreItems.NUCLEO_REINA.get()));
    }

    /** Si eso es una obra y ya está hecha, el botón la recoge. */
    public boolean hecha(Edificio e) {
        return e == Edificio.CUPULA ? cupula : e == Edificio.MURALLA && muralla > 0;
    }

    /** Lo que se le pide de sus edificios y de su despensa. */
    public void pedir(ServerPlayer p, Cuerpo c, int que, int dato, ItemStack cosa) {
        if (!es(p) || p.distanceToSqr(worldPosition.getCenter()) > 10 * 10)
            return;
        switch (que) {
            case COMPRAR -> {
                // en las obras, el número lleva detrás el radio
                Edificio e = Edificio.TODOS[Math.floorMod(dato, 100) % Edificio.TODOS.length];
                if (e.obra() && (plano != Plano.NADA || nivel < e.nivel))
                    return;
                if (hecha(e)) {
                    obra(e == Edificio.CUPULA ? Plano.CUPULA : Plano.MURALLA, 0);
                    break;
                }
                if (e.nucleo() && !p.hasInfiniteMaterials() && !lleva(p))
                    return;
                if (!p.hasInfiniteMaterials()) {
                    if (!alcanza(c, e))
                        return;
                    masa -= e.masa;
                    for (Coste k : e.cuesta)
                        c.materias[k.materia().ordinal()] -= k.cuanto();
                    if (e.nucleo())
                        p.getInventory().clearOrCountMatchingItems(s -> s.is(com.voltaje.enjambre.EnjambreItems.NUCLEO_REINA.get()), 1, p.inventoryMenu.getCraftSlots());
                    c.avisar();
                }
                level.playSound(null, worldPosition, EnjambreRegistro.SON_NIDO.get(), SoundSource.BLOCKS, 0.8f, 1.4f);
                Red.efecto((ServerLevel) level, Red.TRAGA, p, worldPosition.getCenter().add(0, 0.6, 0), 0.6f, color);
                if (e.obra())
                    obra(e == Edificio.CUPULA ? Plano.CUPULA : Plano.MURALLA, dato / 100);
                else
                    com.voltaje.enjambre.ser.CuerpoEventos.dar(p, e.pila());
            }
            case TOMAR -> {
                ItemStack s = almacen.saca(x -> ItemStack.isSameItemSameComponents(x, cosa), Math.clamp(dato, 1, 64), false);
                while (!s.isEmpty()) {
                    ItemStack q = s.split(s.getMaxStackSize());
                    com.voltaje.enjambre.ser.CuerpoEventos.guardar(p, q);
                    if (!q.isEmpty())
                        almacen.mete(q, false);
                }
            }
            case GUARDAR -> {
                // -1, todo menos lo de la barra; si no, esa casilla
                var l = p.getInventory().items;
                for (int i = dato < 0 ? 9 : Math.min(dato, l.size() - 1); i < (dato < 0 ? l.size() : Math.min(dato, l.size() - 1) + 1); i++)
                    l.set(i, almacen.mete(l.get(i), false));
            }
            case AJUSTE -> ajustes ^= dato & TODOS;
            default -> {
            }
        }
        setChanged();
        if (que != VER)
            sendData();
        contar(p);
    }

    /** Le cuenta a su pantalla lo que hay en la despensa y en la red. */
    public void contar(ServerPlayer p) {
        List<ItemStack> cosas = new java.util.ArrayList<>();
        List<Integer> cuantas = new java.util.ArrayList<>();
        for (int i = 0; i < almacen.tipos(); i++) {
            cosas.add(almacen.que(i));
            cuantas.add(almacen.cuanto(i));
        }
        Red.base(p, worldPosition, resumen(), cosas, cuantas);
    }

    /** Lo que tiene alrededor: su manto, sus edificios, dónde está cada uno y cuántos muros cuida. */
    public CompoundTag resumen() {
        CompoundTag t = new CompoundTag();
        t.putInt("Cabe", almacen.cabe());
        t.putInt("Baldosas", colonia.baldosas());
        t.putInt("Lejos", colonia.lejos());
        t.putIntArray("Edificios", colonia.edificios.stream().mapToInt(x -> x.que().ordinal()).toArray());
        t.putLongArray("Sitios", colonia.edificios.stream().mapToLong(x -> x.getBlockPos().asLong()).toArray());
        t.putInt("Muros", muros.size());
        return t;
    }

    /** Dónde vuelve a nacer su dueño: el primer sitio libre de alrededor. */
    @Nullable
    public Vec3 sitio(ServerPlayer p) {
        for (int r = 2; r <= 4; r++)
            for (int i = 0; i < 12; i++) {
                double a = i * Math.PI / 6;
                BlockPos q = worldPosition.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r));
                for (int y = 2; y >= -2; y--) {
                    Vec3 v = q.above(y).getBottomCenter();
                    if (level.getBlockState(q.above(y - 1)).isFaceSturdy(level, q.above(y - 1), net.minecraft.core.Direction.UP) && level.noCollision(p.getDimensions(net.minecraft.world.entity.Pose.STANDING).makeBoundingBox(v)))
                        return v;
                }
            }
        return null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Nido de nanites").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    Nivel " + nivel + (nombre.isEmpty() ? "" : ", de " + nombre)).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Masa: " + Math.round(masa) + " / " + cabe()).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Energía: " + energia.getEnergyStored() + " / " + energia.getMaxEnergyStored() + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    public int fe() {
        return energia.getEnergyStored();
    }

    public int feMax() {
        return energia.getMaxEnergyStored();
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(4, 7, 4);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.putInt("Energia", energia.getEnergyStored());
        t.putFloat("Masa", masa);
        t.putInt("Nivel", nivel);
        t.putInt("Color", color);
        t.putInt("Avance", avance);
        t.putString("Nombre", nombre);
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        t.put("Entra", entra.serializeNBT(r));
        t.put("Sale", sale.serializeNBT(r));
        t.putInt("Ajustes", ajustes);
        t.putInt("Plano", plano);
        t.putInt("Hecho", hecho);
        t.putInt("Piezas", piezas);
        t.putInt("RadioMuralla", radioMuralla);
        t.putInt("Muralla", muralla);
        t.putBoolean("Cupula", cupula);
        t.putBoolean("Retira", retira);
        t.putLong("Antes", antes.asLong());
        t.put("Guerra", guerra.guardar());
        if (cliente) {
            t.putBoolean("ObraSeca", obraSinMasa);
            return;
        }
        t.put("Despensa", almacen.guardar(r));
        t.putLongArray("Muros", muros.keySet().toLongArray());
        t.putByteArray("MurosQue", muros.values().toByteArray());
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        energia.setEnergy(t.getInt("Energia"));
        masa = t.contains("Masa") ? t.getFloat("Masa") : 30;
        nivel = Math.clamp(t.getInt("Nivel"), 1, NIVELES);
        color = t.contains("Color") ? t.getInt("Color") : Cuerpo.COLORES[0];
        avance = t.getInt("Avance");
        nombre = t.getString("Nombre");
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        entra.deserializeNBT(r, t.getCompound("Entra"));
        sale.deserializeNBT(r, t.getCompound("Sale"));
        ajustes = t.contains("Ajustes") ? t.getInt("Ajustes") : TODOS;
        plano = t.getInt("Plano");
        hecho = t.getInt("Hecho");
        piezas = t.getInt("Piezas");
        radioMuralla = t.contains("RadioMuralla") ? t.getInt("RadioMuralla") : 20;
        muralla = t.getInt("Muralla");
        cupula = t.getBoolean("Cupula");
        retira = t.getBoolean("Retira");
        antes = BlockPos.of(t.getLong("Antes"));
        guerra.leer(t.getCompound("Guerra"));
        obraSinMasa = t.getBoolean("ObraSeca");
        if (cliente)
            return;
        almacen.leer(r, t.getList("Despensa", net.minecraft.nbt.Tag.TAG_COMPOUND));
        muros.clear();
        long[] donde = t.getLongArray("Muros");
        byte[] que = t.getByteArray("MurosQue");
        for (int i = 0; i < Math.min(donde.length, que.length); i++)
            muros.put(donde[i], que[i]);
    }
}
