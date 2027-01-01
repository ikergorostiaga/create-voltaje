package com.voltaje.heroe.base;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.heroe.AparatoBlock;
import com.voltaje.heroe.AparatoBlockEntity;
import com.voltaje.heroe.HeroeItems;
import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.Logros;
import com.voltaje.heroe.traje.Garaje;
import com.voltaje.heroe.traje.GuardaTraje;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.ModuloItem;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Guarda hasta cuatro trajes, los carga, los arregla con acero, los pinta y les pone módulos. Y los monta encima de quien se suba. */
public class PlataformaBlockEntity extends AparatoBlockEntity implements GuardaTraje {

    public static final int ELEGIR = 0, PONER = 1, SACAR = 2, COLOR = 3, MODULO = 4, QUITAR = 5, HUECOS = 4, POR_LINGOTE = 20, CABE_ACERO = 64, FE_CHAPA = 400;

    public final NonNullList<ItemStack> trajes = NonNullList.withSize(HUECOS, ItemStack.EMPTY);
    public int elegido = 0;
    /** Los lingotes de acero que tiene, y la chapa que queda del último que ha abierto. */
    public int acero = 0;
    private int resto = 0;
    /** Si los brazos están soldando. */
    public boolean suelda = false;
    /** En las escenas de ayuda, por dónde va el montaje (menos que 0, no hay) y lo que avanza en cada tick. */
    public float demo = -1, demoPaso = 0;

    public PlataformaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 2_000_000, 50_000);
    }

    @Override
    public String nombre() {
        return "Plataforma de montaje";
    }

    @Override
    protected String estado() {
        return suelda ? "Arreglando el traje" : marcha ? "Cargando el traje" : "Lista";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Trajes: " + trajes.stream().filter(s -> !s.isEmpty()).count() + " de " + HUECOS + "   Acero: " + acero).withStyle(ChatFormatting.GRAY));
    }

    public ItemStack traje() {
        return trajes.get(elegido);
    }

    // ------------------------------------------------------------------ guardar y llamar

    @Override
    public ItemStack elTraje() {
        if (vale(traje()))
            return traje();
        return trajes.stream().filter(PlataformaBlockEntity::vale).findFirst().orElse(ItemStack.EMPTY);
    }

    private static boolean vale(ItemStack s) {
        return !s.isEmpty() && TrajeItem.chapa(s) > 0;
    }

    @Override
    public ItemStack sacarTraje() {
        ItemStack s = elTraje();
        for (int i = 0; i < HUECOS; i++)
            if (trajes.get(i) == s && !s.isEmpty()) {
                trajes.set(i, ItemStack.EMPTY);
                avisar();
            }
        return s;
    }

    @Override
    public boolean meterTraje(ItemStack s) {
        int i = traje().isEmpty() ? elegido : hueco();
        if (i < 0)
            return false;
        trajes.set(i, s.copy());
        elegido = i;
        avisar();
        return true;
    }

    /** Si tiene guardado uno de esos. */
    public boolean guardado(Modelo m) {
        return trajes.stream().anyMatch(s -> TrajeItem.modelo(s) == m);
    }

    private int hueco() {
        for (int i = 0; i < HUECOS; i++)
            if (trajes.get(i).isEmpty())
                return i;
        return -1;
    }

    private void avisar() {
        setChanged();
        sendData();
        if (level instanceof ServerLevel l)
            Garaje.de(l).apuntar(worldPosition, trajes.stream().anyMatch(s -> !s.isEmpty()));
    }

    private void sonar(net.minecraft.sounds.SoundEvent s, float tono) {
        level.playSound(null, worldPosition, s, SoundSource.BLOCKS, 0.9f, tono);
    }

    /** Lo que trae en la mano: un traje, un módulo o acero. */
    public void meter(Player p, ItemStack s) {
        if (s.getItem() instanceof TrajeItem) {
            if (meterTraje(s)) {
                s.shrink(1);
                sonar(HeroeRegistro.SON_BRAZO.get(), 1);
            } else
                p.displayClientMessage(Component.literal("La plataforma ya tiene cuatro trajes").withStyle(ChatFormatting.YELLOW), true);
        } else if (s.getItem() instanceof ModuloItem m)
            poner(p, m.modulo);
        else {
            int n = Math.min(s.getCount(), CABE_ACERO - acero);
            if (n > 0) {
                acero += n;
                s.shrink(n);
                sonar(HeroeRegistro.SON_PIEZA.get(), 0.8f);
                avisar();
            }
        }
    }

    // ------------------------------------------------------------------ lo que se pide en la pantalla

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case ELEGIR -> elegido = Math.floorMod(valor, HUECOS);
            case PONER -> montar(p);
            case SACAR -> {
                ItemStack s = traje();
                if (!s.isEmpty()) {
                    trajes.set(elegido, ItemStack.EMPTY);
                    if (!p.getInventory().add(s))
                        p.drop(s, false);
                }
            }
            case COLOR -> {
                if (!traje().isEmpty()) {
                    TrajeItem.color(traje(), Math.clamp(valor >>> 24, 0, 2), valor & 0xFFFFFF);
                    Logros.dar(p, "pintado");
                }
            }
            case MODULO -> {
                if (valor >= 0 && valor < Modulo.TODOS.length)
                    poner(p, Modulo.TODOS[valor]);
            }
            case QUITAR -> {
                if (valor < 0 || valor >= Modulo.TODOS.length || traje().isEmpty() || !TrajeItem.tiene(traje(), Modulo.TODOS[valor]))
                    break;
                TrajeItem.poner(traje(), Modulo.TODOS[valor], false);
                ItemStack m = new ItemStack(HeroeItems.MODULOS.get(Modulo.TODOS[valor]).get());
                if (!p.getInventory().add(m))
                    p.drop(m, false);
                sonar(HeroeRegistro.SON_PIEZA.get(), 0.7f);
            }
            default -> {
            }
        }
        avisar();
    }

    /** Coge el módulo de lo que lleva encima y lo pone en el traje elegido. */
    private void poner(Player p, Modulo m) {
        ItemStack s = traje();
        Modelo mod = TrajeItem.modelo(s);
        String pega = mod == null ? "Antes pon un traje en la plataforma" : TrajeItem.tiene(s, m) ? "Ese módulo ya lo tiene" : TrajeItem.cuantos(s) >= mod.modulos ? "No le caben más módulos: quítale uno" : null;
        if (pega == null) {
            ItemStack hay = ItemStack.EMPTY;
            for (ItemStack x : p.getInventory().items)
                if (x.getItem() instanceof ModuloItem i && i.modulo == m)
                    hay = x;
            if (hay.isEmpty() && !p.isCreative())
                pega = "No llevas encima el " + m.nombre.toLowerCase(java.util.Locale.ROOT);
            else if (!p.isCreative())
                hay.shrink(1);
        }
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        TrajeItem.poner(s, m, true);
        sonar(HeroeRegistro.SON_PIEZA.get(), 1.2f);
        if (TrajeItem.cuantos(s) >= mod.modulos && mod.modulos >= 4)
            Logros.dar(p, "modulos");
        avisar();
    }

    /** Lo sube al centro y los brazos empiezan. */
    private void montar(Player p) {
        if (!(p instanceof ServerPlayer sp) || Puesto.de(p).lleva())
            return;
        ItemStack s = traje();
        if (!vale(s)) {
            p.displayClientMessage(Component.literal(s.isEmpty() ? "No hay ningún traje elegido" : "Está destrozado: échale acero a la plataforma").withStyle(ChatFormatting.YELLOW), true);
            return;
        }
        trajes.set(elegido, ItemStack.EMPTY);
        p.stopRiding();
        float giro = getBlockState().getValue(AparatoBlock.FRENTE).toYRot();
        Vec3 c = arriba();
        if (sp.connection != null)
            sp.connection.teleport(c.x, c.y, c.z, giro, 0);
        else
            sp.moveTo(c.x, c.y, c.z, giro, 0);
        Puesto x = Puesto.de(p);
        x.poner(sp, s, Puesto.PLATAFORMA, c);
        x.casa = worldPosition;
        Logros.dar(p, "plataforma");
    }

    public Vec3 arriba() {
        return new Vec3(worldPosition.getX() + 0.5, worldPosition.getY() + 0.25, worldPosition.getZ() + 0.5);
    }

    /** Quien esté encima poniéndose o quitándose un traje. */
    @Nullable
    public Player encima() {
        if (level == null)
            return null;
        Vec3 c = arriba();
        for (Player p : level.players())
            if (p.distanceToSqr(c) < 2 && Puesto.si(p) != null && Puesto.si(p).lleva() && !Puesto.si(p).listo())
                return p;
        return null;
    }

    // ------------------------------------------------------------------ cargar y arreglar

    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean algo = false, antes = suelda;
        suelda = false;
        for (int i = 0; i < HUECOS; i++) {
            ItemStack s = trajes.get((elegido + i) % HUECOS);
            Modelo m = TrajeItem.modelo(s);
            if (m == null)
                continue;
            int falta = m.capacidad - ObjetoConEnergia.energia(s), da = Math.min(Math.min(falta, 20_000), fe());
            if (da > 0) {
                energia.consume(da);
                ObjetoConEnergia.setEnergia(s, ObjetoConEnergia.energia(s) + da);
                algo = true;
            }
            if (!suelda && TrajeItem.chapa(s) < m.chapa && fe() >= FE_CHAPA) {
                if (resto <= 0 && acero > 0) {
                    acero--;
                    resto = POR_LINGOTE;
                }
                if (resto > 0) {
                    suelda = true;
                    algo = true;
                    if (ticks % 2 == 0) {
                        resto--;
                        gastar(FE_CHAPA);
                        TrajeItem.chapa(s, TrajeItem.chapa(s) + 1);
                    }
                }
            }
        }
        if (suelda && ticks % 5 == 0) {
            Vec3 c = arriba();
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x + (l.random.nextDouble() - 0.5) * 0.7, c.y + 0.4 + l.random.nextDouble() * 1.4, c.z + (l.random.nextDouble() - 0.5) * 0.7, 6, 0.05, 0.05, 0.05, 0.3);
        }
        if (suelda && ticks % 40 == 0)
            sonar(HeroeRegistro.SON_BRAZO.get(), 1.2f);
        if (algo)
            setChanged();
        if (antes != suelda)
            sendData();
        return algo;
    }

    public void alRomper() {
        if (!(level instanceof ServerLevel l))
            return;
        for (ItemStack s : trajes)
            if (!s.isEmpty())
                Block.popResource(l, worldPosition, s);
        if (acero > 0)
            Block.popResource(l, worldPosition, new ItemStack(com.voltaje.VoltajeItems.LINGOTE_ACERO.get(), acero));
        trajes.clear();
        acero = 0;
        Garaje.de(l).apuntar(worldPosition, false);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2, 0, 2).expandTowards(0, 3, 0);
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        for (int i = 0; i < HUECOS; i++)
            if (!trajes.get(i).isEmpty())
                t.put("Traje" + i, trajes.get(i).save(r));
        t.putInt("Elegido", elegido);
        t.putInt("Acero", acero);
        t.putInt("Resto", resto);
        t.putBoolean("Suelda", suelda);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        for (int i = 0; i < HUECOS; i++)
            trajes.set(i, t.contains("Traje" + i) ? ItemStack.parseOptional(r, t.getCompound("Traje" + i)) : ItemStack.EMPTY);
        elegido = Math.floorMod(t.getInt("Elegido"), HUECOS);
        acero = t.getInt("Acero");
        resto = t.getInt("Resto");
        suelda = t.getBoolean("Suelda");
    }
}
