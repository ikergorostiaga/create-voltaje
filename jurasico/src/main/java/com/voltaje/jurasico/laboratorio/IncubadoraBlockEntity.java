package com.voltaje.jurasico.laboratorio;

import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.gigante.Gigante;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.LogrosJurasico;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.HuevoItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Tres nidos calentitos. Si se queda sin corriente se enfrían y los huevos dejan de crecer hasta que vuelva el calor. */
public class IncubadoraBlockEntity extends MaquinaJurasica {

    public static final int NIDOS = 3, TARDA = 4800, GASTA = 30;
    private static final List<Hueco> HUECOS = List.of(new Hueco(44, 62, false), new Hueco(108, 62, false), new Hueco(172, 62, false));

    private final int[] lleva = new int[NIDOS];
    private int calor = 0;
    private boolean montada = false;
    @Nullable
    private UUID dueno;

    public IncubadoraBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState st) {
        super(t, p, st, 300_000, NIDOS, 0);
    }

    @Override
    public List<Hueco> huecos() {
        return HUECOS;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack s) {
        return HuevoItem.especie(s) != null;
    }

    @Override
    protected int limiteHueco(int i) {
        return 1;
    }

    @Override
    protected void alCambiarHueco(int i) {
        if (items.getStackInSlot(i).isEmpty() && level != null && !level.isClientSide)
            lleva[i] = 0;
        super.alCambiarHueco(i);
    }

    @Override
    public void alAbrir(Player p) {
        dueno = p.getUUID();
        setChanged();
    }

    /** De 0 a 100. */
    public int calor() {
        return calor;
    }

    public float hecho(int nido) {
        return lleva[nido] / (float) TARDA;
    }

    private boolean hayHuevos() {
        for (int i = 0; i < NIDOS; i++)
            if (!items.getStackInSlot(i).isEmpty())
                return true;
        return false;
    }

    @Override
    protected void trabajar(ServerLevel sl) {
        if (!montada) {
            montada = true;
            // la de una estructura solo trae este bloque: el resto lo pone ella
            if (getBlockState().getBlock() instanceof Gigante g && !sl.getBlockState(worldPosition.above()).is(com.voltaje.VoltajeBlocks.PIEZA_GIGANTE.get()))
                g.montar(sl, worldPosition, getBlockState());
        }
        boolean hay = hayHuevos();
        trabajando = hay && gastar(GASTA);
        if (sl.getGameTime() % 4 == 0)
            calor = Mth.clamp(calor + (trabajando ? 1 : -1), 0, 100);
        if (!trabajando || calor < 60)
            return;
        for (int i = 0; i < NIDOS; i++)
            if (!items.getStackInSlot(i).isEmpty() && ++lleva[i] >= TARDA)
                nacer(sl, i);
    }

    private void nacer(ServerLevel sl, int nido) {
        ItemStack huevo = items.getStackInSlot(nido);
        Especie e = HuevoItem.especie(huevo);
        DinoEntity d = e == null ? null : e.tipo().create(sl);
        if (d == null)
            return;
        Direction f = getBlockState().getValue(Gigante.FRENTE);
        Vec3 s = Vec3.atBottomCenterOf(worldPosition).add(Vec3.atLowerCornerOf(f.getNormal()).scale(2.2)).add(Vec3.atLowerCornerOf(f.getClockWise().getNormal()).scale(nido - 1));
        d.moveTo(s.x, s.y + 0.1, s.z, f.toYRot(), 0);
        d.ponerTono(HuevoItem.tono(huevo));
        d.ponerCrecido(0);
        d.ponerSaciado(60);
        Player p = dueno == null ? null : sl.getPlayerByUUID(dueno);
        if (p == null)
            p = sl.getNearestPlayer(s.x, s.y, s.z, 24, false);
        UUID suyo = p != null ? p.getUUID() : dueno;
        if (suyo != null) {
            d.setOwnerUUID(suyo);
            d.setTame(true, false);
            d.ordenar(DinoEntity.SEGUIR);
        }
        d.setHealth(d.getMaxHealth());
        sl.addFreshEntity(d);
        sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, huevo), s.x, s.y + 0.5, s.z, 40, 0.3, 0.3, 0.3, 0.12);
        sl.sendParticles(ParticleTypes.HEART, s.x, s.y + 1, s.z, 6, 0.4, 0.3, 0.4, 0);
        sl.playSound(null, worldPosition, JurasicoRegistro.SON_CASCARA.get(), SoundSource.BLOCKS, 1.4f, 1);
        items.setStackInSlot(nido, ItemStack.EMPTY);
        lleva[nido] = 0;
        if (p instanceof ServerPlayer sp) {
            LogrosJurasico.dar(sp, "nacer");
            p.displayClientMessage(Component.literal("¡Ha nacido un ").append(e.nombre()).append("!").withStyle(ChatFormatting.GREEN), true);
        }
        setChanged();
        sendData();
    }

    @Override
    public float hecho() {
        float m = 0;
        for (int i = 0; i < NIDOS; i++)
            m = Math.max(m, hecho(i));
        return m;
    }

    @Override
    public String estado() {
        return !hayHuevos() ? "Pon un huevo de dinosaurio" : !trabajando ? "Falta energía" : calor < 60 ? "Calentando" : "Incubando";
    }

    @Override
    protected String nombre() {
        return "Incubadora";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + estado()).withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Calor: " + (15 + calor * 23 / 100) + " ºC").withStyle(calor < 60 ? ChatFormatting.BLUE : ChatFormatting.GOLD));
        for (int i = 0; i < NIDOS; i++)
            if (HuevoItem.especie(items.getStackInSlot(i)) != null)
                t.add(Component.literal("    ").append(HuevoItem.especie(items.getStackInSlot(i)).nombre()).append(": " + (int) (hecho(i) * 100) + " %").withStyle(ChatFormatting.GREEN));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo t) {
        return t != com.voltaje.item.MejoraItem.Tipo.AREA;
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.write(t, reg, cliente);
        t.putIntArray("Lleva", lleva);
        t.putInt("Calor", calor);
        if (dueno != null)
            t.putUUID("Dueno", dueno);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider reg, boolean cliente) {
        super.read(t, reg, cliente);
        int[] l = t.getIntArray("Lleva");
        for (int i = 0; i < Math.min(NIDOS, l.length); i++)
            lleva[i] = l[i];
        calor = t.getInt("Calor");
        dueno = t.hasUUID("Dueno") ? t.getUUID("Dueno") : null;
    }

    public void demo(int nido, ItemStack huevo, float cuanto) {
        items.setStackInSlot(nido, huevo);
        lleva[nido] = (int) (cuanto * TARDA);
        calor = 100;
        trabajando = true;
    }
}
