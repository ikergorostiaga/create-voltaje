package com.voltaje.genetica;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.Logros;
import com.voltaje.VoltajeConfig;
import com.voltaje.gigante.Gigante;
import com.voltaje.gigante.PiezaBlockEntity;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * El laboratorio genético: con dos muestras de ADN, comida y energía hace crecer en su cápsula un bicho con el cuerpo de una y
 * los colores y el poder de la otra. Sale domesticado y es de quien le dio al botón.
 */
public class LaboratorioBlockEntity extends MaquinaGranja implements PiezaBlockEntity.Entradas {

    public static final int CREAR = 0, MASCOTA = 1, MONTURA = 2;
    /** Lo que tarda la cápsula en abrirse y volver a cerrarse cuando ya está. */
    public static final int ABRIR = 50;

    private int comida = 0, progreso = 0, abriendo = 0;
    private boolean montura = false;
    @Nullable
    private EntityType<?> cuerpo, gen;
    @Nullable
    private UUID dueno;
    private String aviso = "";

    // solo para dibujarlo
    public int ticks = 0;
    public float nivel = 0, nivelAntes = 0, tapa = 0, tapaAntes = 0;
    @Nullable
    public QuimeraEntity dentro;

    public LaboratorioBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 500_000, 3, 0);
    }

    // ------------------------------------------------------------------ lo que entra

    @Override
    protected boolean valeParaHueco(int hueco, ItemStack s) {
        return hueco == 2 ? s.has(DataComponents.FOOD) : Adn.bicho(s) != null && !Adn.bicho(s).is(Adn.SIN_ADN);
    }

    @Override
    protected int limiteHueco(int hueco) {
        return hueco == 2 ? 64 : 1;
    }

    @Override
    public IItemHandler objetos() {
        return getItemHandler();
    }

    @Override
    @Nullable
    public IFluidHandler fluidos() {
        return null;
    }

    boolean meterMuestra(ItemStack s, Player p) {
        for (int i = 0; i < 2; i++)
            if (items.getStackInSlot(i).isEmpty()) {
                if (!level.isClientSide) {
                    items.setStackInSlot(i, s.copyWithCount(1));
                    s.consume(1, p);
                    level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.7f, 1.4f);
                    sendData();
                }
                return true;
            }
        return false;
    }

    // ------------------------------------------------------------------ cómo va

    public static int tiempo() {
        return VoltajeConfig.get(VoltajeConfig.LABORATORIO_TICKS);
    }

    public static int comidaPara(boolean montura) {
        return montura ? 80 : 30;
    }

    public int comida() {
        return comida;
    }

    public boolean montura() {
        return montura;
    }

    /** De 0 a 1, lo que lleva crecido. */
    public float hecho() {
        return progreso / (float) Math.max(1, tiempo());
    }

    public boolean creciendo() {
        return cuerpo != null && abriendo == 0;
    }

    public boolean abierto() {
        return abriendo > 0;
    }

    @Nullable
    public EntityType<?> cuerpo() {
        return cuerpo != null ? cuerpo : Adn.bicho(items.getStackInSlot(0));
    }

    @Nullable
    public EntityType<?> gen() {
        return gen != null ? gen : Adn.bicho(items.getStackInSlot(1));
    }

    /** Lo que falta para poder empezar; vacío si está todo. */
    public String falta() {
        if (cuerpo != null)
            return "";
        if (Adn.bicho(items.getStackInSlot(0)) == null || Adn.bicho(items.getStackInSlot(1)) == null)
            return "Faltan muestras de ADN";
        if (comida < comidaPara(montura))
            return "Falta comida";
        return "";
    }

    public String estado() {
        return !aviso.isEmpty() ? aviso : abriendo > 0 ? "¡Listo!" : cuerpo != null ? "Creciendo: " + (int) (hecho() * 100) + " %" : falta().isEmpty() ? "Todo a punto" : falta();
    }

    void boton(Player p, int id) {
        if (id == MASCOTA || id == MONTURA)
            montura = id == MONTURA;
        else if (id == CREAR && cuerpo == null && falta().isEmpty()) {
            cuerpo = Adn.bicho(items.getStackInSlot(0));
            gen = Adn.bicho(items.getStackInSlot(1));
            items.setStackInSlot(0, ItemStack.EMPTY);
            items.setStackInSlot(1, ItemStack.EMPTY);
            comida -= comidaPara(montura);
            progreso = 0;
            dueno = p.getUUID();
            level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, 1.3f);
        }
        setChanged();
        sendData();
    }

    @Override
    protected void trabajar(ServerLevel sl) {
        // la comida se va triturando para tenerla lista
        ItemStack c = items.getStackInSlot(2);
        if (!c.isEmpty() && comida < 160 && sl.getGameTime() % 4 == 0) {
            comida += Math.max(1, c.get(DataComponents.FOOD).nutrition());
            items.extractItem(2, 1, false);
        }
        trabajando = false;
        aviso = "";
        if (cuerpo == null || abriendo > 0)
            return;
        if (!gastar(VoltajeConfig.get(VoltajeConfig.LABORATORIO_FE) / Math.max(1, tiempo()))) {
            aviso = "Falta energía";
            return;
        }
        trabajando = true;
        if (sl.getGameTime() % 30 == 0)
            sl.playSound(null, worldPosition.above(), SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.7f, 0.8f + sl.random.nextFloat() * 0.4f);
        if (++progreso >= tiempo())
            abriendo = ABRIR;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide) {
            ticks++;
            nivelAntes = nivel;
            tapaAntes = tapa;
            nivel = Mth.approach(nivel, creciendo() ? 1 : 0, creciendo() ? 0.012f : 0.05f);
            tapa = Mth.approach(tapa, abriendo > 0 ? 1 : 0, 0.05f);
            return;
        }
        if (abriendo > 0) {
            abriendo--;
            if (abriendo == ABRIR - 1) {
                level.playSound(null, worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1, 0.6f);
                sendData();
            } else if (abriendo == ABRIR / 2)
                soltar((ServerLevel) level);
            else if (abriendo == 0)
                sendData();
        }
    }

    /** Sale por delante. */
    private void soltar(ServerLevel sl) {
        QuimeraEntity q = GeneticaRegistro.QUIMERA.get().create(sl);
        if (q == null || cuerpo == null)
            return;
        q.mezclar(cuerpo, gen, montura);
        Direction f = getBlockState().getValue(Gigante.FRENTE);
        Vec3 s = Vec3.atBottomCenterOf(worldPosition).add(Vec3.atLowerCornerOf(f.getNormal()).scale(1.7 + q.getBbWidth() / 2));
        q.moveTo(s.x, s.y + 0.1, s.z, f.toYRot(), 0);
        q.yBodyRot = q.yHeadRot = f.toYRot();
        q.setOwnerUUID(dueno);
        q.setTame(true, false);
        sl.addFreshEntity(q);
        sl.sendParticles(ParticleTypes.CLOUD, s.x, s.y + 0.8, s.z, 40, 0.8, 0.6, 0.8, 0.05);
        sl.sendParticles(ParticleTypes.HEART, s.x, s.y + q.getBbHeight(), s.z, 6, 0.5, 0.3, 0.5, 0);
        sl.playSound(null, worldPosition, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1, 0.8f);
        if (dueno != null && sl.getPlayerByUUID(dueno) instanceof ServerPlayer p) {
            Logros.dar(p, "quimera");
            if (montura)
                Logros.dar(p, "montura");
        }
        cuerpo = gen = null;
        progreso = 0;
        setChanged();
        sendData();
    }

    /** Lo que había dentro no se pierde: vuelven las muestras. */
    @Override
    public void soltarContenido() {
        super.soltarContenido();
        if (cuerpo != null && level != null) {
            Block.popResource(level, worldPosition.above(), Adn.muestra(cuerpo));
            Block.popResource(level, worldPosition.above(), Adn.muestra(gen));
        }
    }

    /** Para las escenas de Ponder. */
    public void demo(@Nullable EntityType<?> a, @Nullable EntityType<?> b, boolean grande, float cuanto, boolean abre) {
        cuerpo = a;
        gen = b;
        montura = grande;
        progreso = (int) (cuanto * tiempo());
        abriendo = abre ? ABRIR : 0;
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return tiempo();
    }

    @Override
    protected String nombre() {
        return "Laboratorio genético";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + estado()).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (cuerpo() != null && gen() != null)
            t.add(Component.literal("    " + Adn.nombre(cuerpo(), gen()) + (montura ? " (montura)" : " (mascota)")).withStyle(ChatFormatting.AQUA));
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putInt("Comida", comida);
        t.putInt("Progreso", progreso);
        t.putInt("Abriendo", abriendo);
        t.putBoolean("Montura", montura);
        if (cuerpo != null && gen != null) {
            t.putString("Cuerpo", Adn.id(cuerpo));
            t.putString("Gen", Adn.id(gen));
        }
        if (dueno != null)
            t.putUUID("Dueno", dueno);
        if (cliente) {
            t.putString("Aviso", aviso);
            t.put("A", items.getStackInSlot(0).saveOptional(reg));
            t.put("B", items.getStackInSlot(1).saveOptional(reg));
        }
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        comida = t.getInt("Comida");
        progreso = t.getInt("Progreso");
        abriendo = t.getInt("Abriendo");
        montura = t.getBoolean("Montura");
        cuerpo = t.contains("Cuerpo") ? Adn.tipo(t.getString("Cuerpo")) : null;
        gen = t.contains("Gen") ? Adn.tipo(t.getString("Gen")) : null;
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
        if (cliente) {
            aviso = t.getString("Aviso");
            items.setStackInSlot(0, ItemStack.parseOptional(reg, t.getCompound("A")));
            items.setStackInSlot(1, ItemStack.parseOptional(reg, t.getCompound("B")));
        }
    }
}
