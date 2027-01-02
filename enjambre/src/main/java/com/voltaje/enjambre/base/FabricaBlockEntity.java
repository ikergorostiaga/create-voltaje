package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.base.Recetario.Modo;
import com.voltaje.enjambre.base.Recetario.Pide;
import com.voltaje.enjambre.base.Recetario.PideLiquido;
import com.voltaje.enjambre.base.Recetario.Receta;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** La fábrica viva: se le pide una cosa y la hace entera, con todos los pasos de en medio, con lo que haya en la despensa del nido. */
public class FabricaBlockEntity extends EdificioBlockEntity {

    public static final int HACER = 0, MANTENER = 1, QUITAR = 2, MAXIMO = 6;
    private static final int[] LOTE = { 4, 8, 16, 32, 64 };

    /** Cómo va un encargo. */
    public static final int ESPERA = 0, HACIENDO = 1, FALTA = 2, CUMPLIDO = 3;

    public static final class Encargo {
        public final Item que;
        public int cuantos, hechos = 0, estado = ESPERA;
        public final boolean mantiene;
        public final List<ItemStack> falta = new ArrayList<>();

        Encargo(Item que, int cuantos, boolean mantiene) {
            this.que = que;
            this.cuantos = cuantos;
            this.mantiene = mantiene;
        }
    }

    /** Un paso, tal como lo ve la pantalla. */
    public record Vista(ItemStack sale, int veces, Modo modo) {
    }

    public final List<Encargo> encargos = new ArrayList<>();
    private Plan plan;
    private Encargo actual;
    private int vuelta = 0, salido = 0;
    public int paso = 0, avance = 0, tarda = 1;
    public final List<Vista> pasos = new ArrayList<>();
    /** Lo que se ve en la mesa: lo que entra y lo que sale. */
    public final List<ItemStack> mesa = new ArrayList<>();
    public boolean espera = false, lleno = false;

    public FabricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int lote() {
        return LOTE[Math.clamp(nivel, 1, LOTE.length) - 1];
    }

    private static Map<Item, Integer> hay(NidoBlockEntity n) {
        Map<Item, Integer> m = new HashMap<>();
        for (int i = 0; i < n.almacen.tipos(); i++)
            if (Almacen.normal(n.almacen.que(i)))
                m.merge(n.almacen.que(i).getItem(), n.almacen.cuanto(i), Integer::sum);
        return m;
    }

    private static Set<Fluid> liquidos(NidoBlockEntity n) {
        Set<Fluid> l = new HashSet<>();
        for (EdificioBlockEntity e : n.colonia.edificios)
            if (e instanceof ManantialBlockEntity m && m.listo() && !m.isRemoved() && m.nivel >= m.liquido.nivel)
                l.add(m.liquido.fluido());
        return l;
    }

    private void dejarlo() {
        plan = null;
        actual = null;
        paso = vuelta = avance = salido = 0;
        pasos.clear();
        mesa.clear();
        espera = false;
    }

    /** Mira qué encargo se puede hacer ahora. */
    private void buscar(ServerLevel l, NidoBlockEntity n) {
        Recetario r = Recetario.de(l);
        Map<Item, Integer> hay = hay(n);
        Set<Fluid> liq = liquidos(n);
        Map<Item, Integer> medida = null;
        for (Encargo e : List.copyOf(encargos)) {
            int q = e.mantiene ? e.cuantos - hay.getOrDefault(e.que, 0) : e.cuantos - e.hechos;
            e.falta.clear();
            if (q <= 0) {
                e.estado = CUMPLIDO;
                if (!e.mantiene)
                    encargos.remove(e);
                continue;
            }
            q = Math.min(q, 64);
            Map<Item, Integer> m = medida;
            if (hay.getOrDefault(e.que, 0) > 0)
                m = Plan.medida(r, hay, liq, e.que);
            else if (m == null)
                m = medida = Plan.medida(r, hay, liq, null);
            Plan p = Plan.para(r, hay, liq, m, e.que, q), x = p;
            if (!x.sale && q > 4)
                x = Plan.para(r, hay, liq, m, e.que, q / 4);
            if (!x.sale && q > 1)
                x = Plan.para(r, hay, liq, m, e.que, 1);
            if (x.sale && !x.pasos.isEmpty()) {
                dejarlo();
                plan = x;
                actual = e;
                e.estado = HACIENDO;
                for (Plan.Paso s : x.pasos)
                    pasos.add(new Vista(s.receta().sale().copy(), s.veces(), s.receta().modo()));
                bulto(0xFFFFFF, false);
                return;
            }
            e.estado = FALTA;
            p.falta.forEach((i, c) -> e.falta.add(new ItemStack(i, Math.min(c, 9_999))));
            for (Fluid f : p.faltaLiquido)
                e.falta.add(new ItemStack(f.getBucket() == Items.AIR ? Items.BUCKET : f.getBucket()));
        }
    }

    /** ¿Hay en la despensa para esas vueltas? Si toca, lo coge. */
    private boolean coger(NidoBlockEntity n, Receta r, int veces, boolean coge) {
        Map<Item, Integer> usado = new HashMap<>();
        for (Pide p : r.pide()) {
            int falta = p.cuanto() * veces;
            for (Item i : p.vale()) {
                int q = Math.min(falta, n.almacen.cuenta(i) - (coge ? 0 : usado.getOrDefault(i, 0)));
                if (q > 0) {
                    if (coge)
                        n.almacen.saca(x -> x.is(i) && Almacen.normal(x), q, false);
                    usado.merge(i, q, Integer::sum);
                    falta -= q;
                }
                if (falta <= 0)
                    break;
            }
            if (falta > 0)
                return false;
        }
        return true;
    }

    /** ¿Hay líquido en los manantiales de la red? Si toca, se lo bebe. */
    private boolean beber(NidoBlockEntity n, Receta r, int veces, boolean bebe) {
        for (PideLiquido p : r.liquidos()) {
            int falta = p.cuanto() * veces;
            for (EdificioBlockEntity e : n.colonia.edificios)
                if (falta > 0 && e instanceof ManantialBlockEntity m && p.vale().contains(m.tanque.getFluid().getFluid())) {
                    FluidStack q = m.tanque.drain(falta, bebe ? IFluidHandler.FluidAction.EXECUTE : IFluidHandler.FluidAction.SIMULATE);
                    falta -= q.getAmount();
                    if (bebe && !q.isEmpty())
                        m.bulto(m.liquido.color, true);
                }
            if (falta > 0)
                return false;
        }
        return true;
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        lleno = n.almacen.libre() < 64;
        if (encargos.isEmpty() || lleno) {
            if (plan != null)
                dejarlo();
            sinEnergia = false;
            return false;
        }
        if (plan == null) {
            if (ticks % 20 == 0)
                buscar(l, n);
            if (plan == null)
                return false;
        }
        Plan.Paso s = plan.pasos.get(paso);
        Receta r = s.receta();
        int veces = Math.min(lote(), s.veces() - vuelta);
        for (PideLiquido q : r.liquidos())
            veces = Math.clamp(ManantialBlockEntity.CABE / Math.max(1, q.cuanto()), 1, veces);
        if (avance == 0) {
            if (!coger(n, r, veces, false)) {
                // alguien se lo ha llevado: a pensarlo otra vez
                dejarlo();
                return false;
            }
            espera = !beber(n, r, veces, false);
            if (espera)
                return false;
            tarda = r.modo().tarda;
            mesa.clear();
            mesa.add(r.sale().copyWithCount(1));
            for (Pide p : r.pide())
                for (Item i : p.vale())
                    if (mesa.size() < 7 && n.almacen.cuenta(i) > 0) {
                        mesa.add(new ItemStack(i));
                        break;
                    }
            sendData();
        }
        if (!gastar(n, Math.max(1, r.fe() * veces / tarda)))
            return false;
        if (++avance < tarda)
            return true;
        avance = 0;
        if (!coger(n, r, veces, false) || !beber(n, r, veces, false)) {
            dejarlo();
            return false;
        }
        coger(n, r, veces, true);
        beber(n, r, veces, true);
        int salen = veces;
        if (r.suerte() < 1) {
            salen = 0;
            for (int i = 0; i < veces; i++)
                if (l.random.nextFloat() < r.suerte())
                    salen++;
                else if (!r.sobras().isEmpty())
                    n.almacen.mete(r.sobras().get(l.random.nextInt(r.sobras().size())).getStack().copy(), false);
        }
        int hecho = salen * r.sale().getCount();
        for (int q = hecho; q > 0; q -= 64)
            n.almacen.mete(r.sale().copyWithCount(Math.min(64, q)), false);
        for (ItemStack x : r.devuelve())
            for (int i = 0; i < veces; i++)
                n.almacen.mete(x.copy(), false);
        for (ItemStack x : r.echa(l.random, veces))
            n.almacen.mete(x, false);
        if (r.modo().dibujo == 2)
            l.playSound(null, worldPosition, EnjambreRegistro.SON_PINCHO.get(), SoundSource.BLOCKS, 0.35f, 1.3f);
        vuelta += veces;
        salido += hecho;
        if (vuelta < s.veces())
            return true;
        vuelta = 0;
        paso++;
        if (paso >= plan.pasos.size()) {
            acabar(l);
            return true;
        }
        salido = 0;
        return true;
    }

    private void acabar(ServerLevel l) {
        Encargo e = actual;
        // en los montajes en serie alguno sale mal: se cuenta lo que de verdad ha salido
        e.hechos += salido;
        bulto(Cuerpo.COLORES[0], true);
        l.playSound(null, worldPosition, EnjambreRegistro.SON_ABSORBER.get(), SoundSource.BLOCKS, 0.6f, 1.5f);
        if (dueno != null && l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p) {
            Logros.dar(p, "fabricar");
            if (plan.pasos.size() >= 5)
                Logros.dar(p, "fabricar_mucho");
            if (!e.mantiene && e.hechos >= e.cuantos)
                Cuerpo.decir(p, "La fábrica ha terminado: " + e.cuantos + " x " + new ItemStack(e.que).getHoverName().getString());
        }
        if (!e.mantiene && e.hechos >= e.cuantos)
            encargos.remove(e);
        dejarlo();
        setChanged();
        sendData();
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        switch (que) {
            case HACER, MANTENER -> encargar(cosa.getItem(), dato, que == MANTENER);
            case QUITAR -> {
                if (dato >= 0 && dato < encargos.size())
                    if (encargos.remove(dato) == actual)
                        dejarlo();
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    /** Apunta un encargo. Si ya había uno igual, se suma; pedir que se mantengan cero lo quita. */
    public boolean encargar(Item i, int n, boolean mantiene) {
        if (i == Items.AIR || Recetario.de(level).para(i).isEmpty())
            return false;
        n = Math.clamp(n, mantiene ? 0 : 1, 9_999);
        for (Encargo e : encargos)
            if (e.que == i && e.mantiene == mantiene) {
                e.cuantos = mantiene ? n : Math.min(9_999, e.cuantos + n);
                if (e.cuantos == 0) {
                    encargos.remove(e);
                    if (e == actual)
                        dejarlo();
                }
                return true;
            }
        if (encargos.size() >= MAXIMO || n == 0)
            return false;
        encargos.add(new Encargo(i, n, mantiene));
        return true;
    }

    public int dibujo() {
        return paso < pasos.size() ? pasos.get(paso).modo().dibujo : 0;
    }

    @Override
    public Component pega() {
        Component c = super.pega();
        if (c != null)
            return c;
        return lleno ? Component.translatable("edificio.voltaje_enjambre.lleno") : espera ? Component.translatable("fabrica.voltaje_enjambre.espera") : null;
    }

    @Override
    public Component informe() {
        for (Encargo e : encargos)
            if (e.estado == HACIENDO)
                return Component.translatable("fabrica.voltaje_enjambre.haciendo", new ItemStack(e.que).getHoverName());
        return Component.translatable(encargos.isEmpty() ? "fabrica.voltaje_enjambre.nada" : "fabrica.voltaje_enjambre.esperando");
    }

    @Override
    protected void gafas(List<Component> t) {
        if (encargos.isEmpty()) {
            t.add(Component.literal("    ").append(Component.translatable("fabrica.voltaje_enjambre.nada").withStyle(ChatFormatting.GRAY)));
            return;
        }
        for (Encargo e : encargos) {
            t.add(Component.literal("    " + (e.mantiene ? "= " : "") + e.cuantos + " x ").append(new ItemStack(e.que).getHoverName()).withStyle(e.estado == FALTA ? ChatFormatting.RED : e.estado == HACIENDO ? ChatFormatting.GREEN : ChatFormatting.GRAY));
            if (e.estado == FALTA)
                for (int i = 0; i < Math.min(4, e.falta.size()); i++)
                    t.add(Component.literal("       " + e.falta.get(i).getCount() + " x ").append(e.falta.get(i).getHoverName()).withStyle(ChatFormatting.DARK_RED));
        }
    }

    // ------------------------------------------------------------------ guardar

    private static String id(Item i) {
        return BuiltInRegistries.ITEM.getKey(i).toString();
    }

    private static ItemStack pila(CompoundTag t) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(t.getString("Que"))), Math.max(1, t.getInt("N")));
    }

    private static CompoundTag apunta(ItemStack s) {
        CompoundTag t = new CompoundTag();
        t.putString("Que", id(s.getItem()));
        t.putInt("N", s.getCount());
        return t;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        ListTag l = new ListTag();
        for (Encargo e : encargos) {
            CompoundTag q = new CompoundTag();
            q.putString("Que", id(e.que));
            q.putInt("N", e.cuantos);
            q.putInt("Hechos", e.hechos);
            q.putBoolean("Mantiene", e.mantiene);
            if (cliente) {
                q.putInt("Estado", e.estado);
                ListTag f = new ListTag();
                for (int i = 0; i < Math.min(12, e.falta.size()); i++)
                    f.add(apunta(e.falta.get(i)));
                q.put("Falta", f);
            }
            l.add(q);
        }
        t.put("Encargos", l);
        if (!cliente)
            return;
        ListTag v = new ListTag(), m = new ListTag();
        for (int i = 0; i < Math.min(30, pasos.size()); i++) {
            CompoundTag q = apunta(pasos.get(i).sale);
            q.putInt("Veces", pasos.get(i).veces);
            q.putInt("Modo", pasos.get(i).modo.ordinal());
            v.add(q);
        }
        for (ItemStack s : mesa)
            m.add(apunta(s));
        t.put("Pasos", v);
        t.put("Mesa", m);
        t.putInt("Paso", paso);
        t.putInt("Avance", avance);
        t.putInt("Tarda", tarda);
        t.putBoolean("Espera", espera);
        t.putBoolean("Lleno", lleno);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        encargos.clear();
        for (Tag x : t.getList("Encargos", Tag.TAG_COMPOUND)) {
            CompoundTag q = (CompoundTag) x;
            ItemStack s = pila(q);
            if (s.isEmpty())
                continue;
            Encargo e = new Encargo(s.getItem(), q.getInt("N"), q.getBoolean("Mantiene"));
            e.hechos = q.getInt("Hechos");
            e.estado = q.getInt("Estado");
            for (Tag f : q.getList("Falta", Tag.TAG_COMPOUND))
                e.falta.add(pila((CompoundTag) f));
            encargos.add(e);
        }
        if (!cliente)
            return;
        pasos.clear();
        mesa.clear();
        for (Tag x : t.getList("Pasos", Tag.TAG_COMPOUND))
            pasos.add(new Vista(pila((CompoundTag) x), ((CompoundTag) x).getInt("Veces"), Modo.values()[Math.clamp(((CompoundTag) x).getInt("Modo"), 0, Modo.values().length - 1)]));
        for (Tag x : t.getList("Mesa", Tag.TAG_COMPOUND))
            mesa.add(pila((CompoundTag) x));
        paso = t.getInt("Paso");
        avance = t.getInt("Avance");
        tarda = Math.max(1, t.getInt("Tarda"));
        espera = t.getBoolean("Espera");
        lleno = t.getBoolean("Lleno");
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide && trabaja && avance < tarda)
            avance++;
    }
}
