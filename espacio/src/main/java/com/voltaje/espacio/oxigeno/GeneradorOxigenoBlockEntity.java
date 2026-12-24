package com.voltaje.espacio.oxigeno;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.Zonas;
import com.voltaje.sonido.VoltajeSonidos;

import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Generador de oxígeno: con energía y agua (o hielo) llena de aire la habitación cerrada donde está ({@link Sala}), 200 bloques
 * cada uno. Al aire libre solo hace una burbuja pequeña. Donde hay aire se llenan los trajes y las bombonas.
 */
public class GeneradorOxigenoBlockEntity extends AparatoBlockEntity {

    public static final int TANQUE = 8_000, MIN = 3, MAX = 6, TICKS_MB = 8;
    /** La energía que pide para arrancar, y los ticks que aguanta el aire con una puerta abierta. */
    private static final int ARRANQUE = 600, AGUANTE = 200, CADA = 10;

    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final ItemStackHandler hielo = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack s) {
            return derretir(s) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final IFluidHandler entrada = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int t) { return agua.getFluid(); }
        public int getTankCapacity(int t) { return TANQUE; }
        public boolean isFluidValid(int t, FluidStack f) { return agua.isFluidValid(f); }
        public int fill(FluidStack f, FluidAction a) { return agua.fill(f, a); }
        public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
        public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };
    private int radio = 5;
    /** Si se dibuja la burbuja, o hasta dónde llega el aire. */
    private boolean visible = true;

    /** Si está en una habitación cerrada, cuántos bloques de aire tiene y cuántos generadores la llenan. */
    private boolean cerrada = false;
    private int volumen = 0, activos = 0;
    /** Lo que llena este, con la caja donde cabe. */
    private LongSet celdas = LongSets.EMPTY_SET;
    @Nullable
    private AABB caja;
    /** Los ticks de aire que quedan desde que se ha abierto, y por dónde se escapa. */
    private int escape = 0;
    @Nullable
    private BlockPos fuga;
    /** Solo en el juego de cada jugador: por dónde se acaba el aire (el bloque de dentro y el lado), para dibujarlo. */
    private long[] borde = {};
    private byte[] ladoBorde = {};

    public GeneradorOxigenoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 2_000);
    }

    /** Los mB de agua que da ese hielo al derretirse, o 0 si no es hielo. */
    public static int derretir(ItemStack s) {
        if (s.is(EspacioBlocks.HIELO_LUNAR.asItem()) || s.is(Items.ICE))
            return 1_000;
        return s.is(Items.PACKED_ICE) ? 4_000 : s.is(Items.SNOW_BLOCK) ? 250 : 0;
    }

    public IFluidHandler fluidos() {
        return entrada;
    }

    public IItemHandler objetos() {
        return hielo;
    }

    public int agua() {
        return agua.getFluidAmount();
    }

    public ItemStack hielo() {
        return hielo.getStackInSlot(0);
    }

    public int radio() {
        return radio;
    }

    public boolean visible() {
        return visible;
    }

    public int gasto() {
        return cerrada ? 10 + celdas.size() / 10 : 10 + radio * radio * 3 / 10;
    }

    public boolean cerrada() {
        return cerrada;
    }

    public int volumen() {
        return volumen;
    }

    public int activos() {
        return activos;
    }

    /** Los generadores que hacen falta para llenar toda la habitación. */
    public int hacenFalta() {
        return Sala.hacenFalta(volumen);
    }

    public LongSet celdas() {
        return celdas;
    }

    @Nullable
    public AABB caja() {
        return caja;
    }

    /** Los segundos de aire que quedan si se acaba de abrir, o 0. */
    public int escape() {
        return (escape + 19) / 20;
    }

    @Nullable
    public BlockPos fuga() {
        return fuga;
    }

    /** Está al aire libre, y no en una base con un agujero. */
    public boolean fuera() {
        return fuga != null && fuga.distManhattan(worldPosition) <= 2;
    }

    /** Si tiene agua y energía para trabajar. */
    boolean puede() {
        return !parada() && !agua.isEmpty() && (marcha || fe() >= ARRANQUE);
    }

    /** En las escenas de ayuda no hay servidor que mire la habitación. */
    public void demoSala(boolean cerrada, LongSet celdas) {
        this.cerrada = cerrada;
        poner(celdas);
    }

    private void poner(LongSet nuevas) {
        if (nuevas.equals(celdas))
            return;
        celdas = nuevas;
        caja = Zonas.caja(nuevas);
    }

    /** Mira cómo es la habitación y qué parte le toca. Si se ha abierto, el aire aguanta unos segundos. */
    private void mirar(ServerLevel server) {
        Sala s = Sala.de(server, worldPosition);
        boolean antes = cerrada;
        int habia = celdas.size();
        fuga = s.fuga();
        if (s.cerrada()) {
            cerrada = true;
            escape = 0;
            volumen = s.volumen();
            activos = s.activos();
            poner(s.celdas(worldPosition));
        } else if (cerrada) {
            escape = escape == 0 ? AGUANTE : escape - CADA;
            if (escape <= 0) {
                escape = 0;
                cerrada = false;
                volumen = activos = 0;
                poner(LongSets.EMPTY_SET);
            } else if (marcha)
                silbar(server);
        }
        if (antes != cerrada || habia != celdas.size())
            sendData();
    }

    /** El aire sale a chorro por el agujero. */
    private void silbar(ServerLevel server) {
        if (escape % 20 == 0)
            server.playSound(null, fuga == null ? worldPosition : fuga, EspacioRegistro.SON_AIRE.get(), SoundSource.BLOCKS, 0.9f, 1.7f);
        if (fuga == null)
            return;
        Vec3 c = fuga.getCenter(), hacia = c.subtract(worldPosition.getCenter()).normalize();
        for (int i = 0; i < 6; i++)
            server.sendParticles(ParticleTypes.CLOUD, c.x + (server.random.nextDouble() - 0.5) * 0.7, c.y + (server.random.nextDouble() - 0.5) * 0.7,
                    c.z + (server.random.nextDouble() - 0.5) * 0.7, 0, hacia.x, hacia.y + 0.15, hacia.z, 0.25 + server.random.nextDouble() * 0.25);
    }

    private boolean llega(Player p) {
        return cerrada ? celdas.contains(BlockPos.containing(p.getEyePosition()).asLong()) : p.position().distanceToSqr(worldPosition.getCenter()) < radio * radio;
    }

    @Override
    protected boolean trabajar(ServerLevel server) {
        int mb = derretir(hielo());
        if (mb > 0 && agua.getSpace() >= mb) {
            hielo.extractItem(0, 1, false);
            agua.fill(new FluidStack(Fluids.WATER, mb), IFluidHandler.FluidAction.EXECUTE);
            server.playSound(null, worldPosition, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 0.3f, 1.6f);
        }
        // una fuente de agua pegada lo mantiene lleno
        if (agua.getSpace() > 0 && ticks % 20 == 0)
            for (Direction d : Direction.values())
                if (server.getFluidState(worldPosition.relative(d)).isSourceOfType(Fluids.WATER))
                    agua.fill(new FluidStack(Fluids.WATER, 200), IFluidHandler.FluidAction.EXECUTE);
        if (!puede() || !gastar(gasto()))
            return false;
        if (ticks % TICKS_MB == 0)
            agua.drain(1, IFluidHandler.FluidAction.EXECUTE);
        VoltajeSonidos.cada(server, worldPosition, EspacioRegistro.SON_AIRE, 100, 0.25f, 0.8f);
        if (ticks % 10 == 0)
            for (Player p : server.getEntitiesOfClass(Player.class, !cerrada ? new AABB(worldPosition).inflate(radio) : caja == null ? new AABB(worldPosition) : caja))
                if (llega(p) && Oxigeno.rellenar(p, 5) && ticks % 40 == 0)
                    server.playSound(null, p.getX(), p.getY(), p.getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.3f, 1.5f);
        return true;
    }

    @Override
    public void tick() {
        if (level instanceof ServerLevel server && ticks % CADA == 0)
            mirar(server);
        super.tick();
        if (level == null || !marcha)
            return;
        if (cerrada)
            Oxigeno.ZONAS.apuntar(level, worldPosition, celdas, caja, 1);
        else
            Oxigeno.ZONAS.apuntar(level, worldPosition, radio + 0.5, 1);
        if (level.isClientSide)
            adornar();
    }

    /** Los sitios por donde el aire podría seguir y no sigue: una puerta abierta, o la parte sin llenar. */
    private void mirarBorde() {
        LongArrayList b = new LongArrayList();
        ByteArrayList l = new ByteArrayList();
        BlockPos.MutableBlockPos de = new BlockPos.MutableBlockPos(), a = new BlockPos.MutableBlockPos();
        for (LongIterator it = celdas.iterator(); it.hasNext();) {
            long c = it.nextLong();
            de.set(c);
            for (Direction d : Direction.values())
                if (!celdas.contains(BlockPos.offset(c, d)) && Sala.pasa(level, de, a.setWithOffset(de, d), d) && !Oxigeno.ZONAS.conBloque(level, a.asLong())) {
                    b.add(c);
                    l.add((byte) d.ordinal());
                }
        }
        borde = b.toLongArray();
        ladoBorde = l.toByteArray();
    }

    public long[] borde() {
        return borde;
    }

    public byte[] ladoBorde() {
        return ladoBorde;
    }

    /** El aire que se ve: sale por el ventilador, flota por la habitación y se va por el agujero que quede. */
    private void adornar() {
        RandomSource azar = level.random;
        if (cerrada && visible && ticks % 10 == 0)
            mirarBorde();
        if (ticks % 12 == 0)
            level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.3 + azar.nextDouble() * 0.4, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.3 + azar.nextDouble() * 0.4,
                    (azar.nextDouble() - 0.5) * 0.04, 0.06, (azar.nextDouble() - 0.5) * 0.04);
        if (cerrada && visible && caja != null)
            for (int i = 0; i < 6; i++) {
                double x = Mth.lerp(azar.nextDouble(), caja.minX, caja.maxX), y = Mth.lerp(azar.nextDouble(), caja.minY, caja.maxY), z = Mth.lerp(azar.nextDouble(), caja.minZ, caja.maxZ);
                if (celdas.contains(BlockPos.asLong(Mth.floor(x), Mth.floor(y), Mth.floor(z))))
                    level.addParticle(ParticleTypes.WHITE_ASH, x, y, z, 0, 0, 0);
            }
        if (!cerrada && fuga != null && !fuera() && azar.nextInt(4) == 0) {
            Vec3 hacia = fuga.getCenter().subtract(worldPosition.getCenter()).normalize().scale(0.12);
            level.addParticle(ParticleTypes.CLOUD, fuga.getX() + azar.nextDouble(), fuga.getY() + azar.nextDouble(), fuga.getZ() + azar.nextDouble(), hacia.x, hacia.y + 0.03, hacia.z);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide)
            Sala.olvidar(level);
    }

    @Override
    protected void alCambiar(boolean encendida) {
        level.playSound(null, worldPosition, EspacioRegistro.SON_AIRE.get(), SoundSource.BLOCKS, 1, encendida ? 0.7f : 0.45f);
        if (!encendida)
            Oxigeno.ZONAS.quitar(level, worldPosition);
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            visible = valor != 0;
        else
            radio = Mth.clamp(valor, MIN, MAX);
        setChanged();
        sendData();
    }

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack stack) {
        if (derretir(stack) > 0) {
            if (!level.isClientSide) {
                ItemStack resto = hielo.insertItem(0, stack.copy(), false);
                if (!p.isCreative())
                    p.setItemInHand(mano, resto);
                sendData();
            }
            return true;
        }
        if (FluidUtil.getFluidHandler(stack.copyWithCount(1)).isPresent()) {
            if (!level.isClientSide && FluidUtil.interactWithFluidHandler(p, mano, entrada))
                sendData();
            return true;
        }
        return false;
    }

    @Override
    public void alRomper() {
        Oxigeno.ZONAS.quitar(level, worldPosition);
        if (!level.isClientSide)
            Sala.olvidar(level);
        Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), hielo());
    }

    @Override
    public String nombre() {
        return "Generador de oxígeno";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Agua: " + agua() + " / " + TANQUE + " mB   Hielo: " + hielo().getCount()).withStyle(ChatFormatting.BLUE));
        if (!cerrada)
            t.add(Component.literal("    " + (fuera() ? "Al aire libre" : fuga == null ? "Sin cerrar" : "Se escapa por " + fuga.toShortString()) + ": burbuja de " + radio + " bloques")
                    .withStyle(fuera() ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        else {
            t.add(Component.literal("    Habitación: " + volumen + " bloques").withStyle(ChatFormatting.GRAY));
            t.add(escape > 0 ? Component.literal("    ¡Se escapa el aire! Quedan " + escape() + " s").withStyle(ChatFormatting.RED)
                    : Component.literal("    Generadores: " + activos + " de " + hacenFalta()).withStyle(activos < hacenFalta() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        }
        t.add(Component.literal("    Gasta " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Hielo", hielo.serializeNBT(registries));
        tag.putInt("Radio", radio);
        tag.putBoolean("Oculta", !visible);
        tag.putBoolean("Cerrada", cerrada);
        tag.putInt("Volumen", volumen);
        tag.putInt("Activos", activos);
        tag.putInt("Llena", celdas.size());
        if (!clientPacket)
            return;
        tag.putInt("Escape", escape);
        if (fuga != null)
            tag.putLong("Fuga", fuga.asLong());
        tag.putLongArray("Celdas", tiras());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        if (tag.contains("Hielo"))
            hielo.deserializeNBT(registries, tag.getCompound("Hielo"));
        if (tag.contains("Radio"))
            radio = Mth.clamp(tag.getInt("Radio"), MIN, MAX);
        visible = !tag.getBoolean("Oculta");
        if (!clientPacket)
            return;
        cerrada = tag.getBoolean("Cerrada");
        volumen = tag.getInt("Volumen");
        activos = tag.getInt("Activos");
        escape = tag.getInt("Escape");
        fuga = tag.contains("Fuga") ? BlockPos.of(tag.getLong("Fuga")) : null;
        if (tag.contains("Celdas"))
            poner(deTiras(tag.getLongArray("Celdas")));
    }

    /** Los bloques en tiras de oeste a este, para mandarlos con pocos números: donde empieza cada una y lo que mide. */
    private long[] tiras() {
        LongArrayList l = new LongArrayList();
        for (LongIterator it = celdas.iterator(); it.hasNext();) {
            long c = it.nextLong();
            if (celdas.contains(BlockPos.offset(c, Direction.WEST)))
                continue;
            int n = 1;
            for (long v = BlockPos.offset(c, Direction.EAST); celdas.contains(v); v = BlockPos.offset(v, Direction.EAST))
                n++;
            l.add(c);
            l.add(n);
        }
        return l.toLongArray();
    }

    private static LongSet deTiras(long[] t) {
        LongOpenHashSet s = new LongOpenHashSet();
        for (int i = 0; i + 1 < t.length; i += 2) {
            long c = t[i];
            for (long n = Math.min(t[i + 1], Sala.POR_GENERADOR); n > 0; n--) {
                s.add(c);
                c = BlockPos.offset(c, Direction.EAST);
            }
        }
        return s;
    }
}
