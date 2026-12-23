package com.voltaje.defensa.cuartel;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.item.MejoraItem;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** El cuartel: con acero, circuitos y energía monta hasta cuatro soldados robot, los repara y les dice qué zona patrullar. */
public class CuartelBlockEntity extends MaquinaGranja {

    public static final int MAXIMO = 4;
    public static final int PATRULLA = 0, GUARDIA = 1, SEGUIR = 2;
    public static final String[] ORDENES = { "Patrullar", "Hacer guardia", "Seguirme" };
    private static final int ACERO = 6, CIRCUITOS = 1, TICKS = 400, FE_POR_TICK = 100, FE_POR_VIDA = 150;

    /** Estados para la pantalla. */
    public static final int LISTO = 0, MONTANDO = 1, FALTA_MATERIAL = 2, SIN_ENERGIA = 3, PARADO = 4;
    public static final String[] ESTADOS = { "Todos en su puesto", "Montando un soldado", "Falta acero o circuitos", "Sin energía", "Parado por redstone" };


    private final List<UUID> soldados = new ArrayList<>();
    private final List<Integer> perdidos = new ArrayList<>();
    private final List<BlockPos> plan = new ArrayList<>();
    private int orden = PATRULLA, progreso = 0, estado = FALTA_MATERIAL;
    @Nullable
    private UUID dueno;

    public CuartelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 200_000, 2, 0);
    }

    @Override
    protected String nombre() {
        return "Cuartel de robots";
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return stack.is(VoltajeItems.LINGOTE_ACERO.get()) || stack.is(VoltajeItems.CIRCUITO.get());
    }

    @Override
    protected boolean valeParaHueco(int slot, ItemStack stack) {
        return stack.is(slot == 0 ? VoltajeItems.LINGOTE_ACERO.get() : VoltajeItems.CIRCUITO.get());
    }

    @Override
    public boolean aceptaMejora(MejoraItem.Tipo tipo) {
        return tipo != MejoraItem.Tipo.AREA;
    }

    public int getOrden() {
        return orden;
    }

    public List<BlockPos> getPlan() {
        return plan;
    }

    void setPlan(List<BlockPos> puntos) {
        plan.clear();
        plan.addAll(puntos);
        orden = PATRULLA;
        setChanged();
        sendData();
    }

    boolean esMio(SoldadoEntity s) {
        return soldados.contains(s.getUUID());
    }

    /** Qué número de soldado es (0 a 3), o -1. */
    int numero(SoldadoEntity s) {
        return soldados.indexOf(s.getUUID());
    }

    boolean puedeReparar() {
        return energy.getEnergyStored() >= FE_POR_VIDA * 10;
    }

    void setDueno(Player p) {
        dueno = p.getUUID();
        setChanged();
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        if (level instanceof ServerLevel server) {
            if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20) == 0)
                repasar(server);
            if (level.hasNeighborSignal(worldPosition))
                estado = PARADO;
        }
    }

    /** Cuenta los soldados, da por perdidos a los que faltan y repara a los que están al lado. */
    private void repasar(ServerLevel server) {
        for (int i = soldados.size() - 1; i >= 0; i--) {
            if (server.getEntity(soldados.get(i)) instanceof SoldadoEntity s && s.isAlive()) {
                perdidos.set(i, 0);
                int cura = (int) Math.min(4, Math.ceil(s.getMaxHealth() - s.getHealth()));
                if (cura > 0 && s.distanceToSqr(worldPosition.getCenter()) < 12 && energy.getEnergyStored() >= cura * FE_POR_VIDA) {
                    energy.consume(cura * FE_POR_VIDA);
                    s.heal(cura);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, s.getX(), s.getY() + 1.1, s.getZ(), 6, 0.3, 0.5, 0.3, 0.05);
                }
            } else {
                // al cargar el mundo pueden tardar en aparecer
                perdidos.set(i, perdidos.get(i) + 1);
                if (perdidos.get(i) > 15) {
                    soldados.remove(i);
                    perdidos.remove(i);
                }
            }
        }
        setChanged();
    }

    @Override
    protected void trabajar(ServerLevel level) {
        trabajando = false;
        if (soldados.size() >= MAXIMO) {
            progreso = 0;
            estado = LISTO;
            return;
        }
        if (items.getStackInSlot(0).getCount() < ACERO || items.getStackInSlot(1).getCount() < CIRCUITOS) {
            progreso = 0;
            estado = FALTA_MATERIAL;
            return;
        }
        if (!gastar(FE_POR_TICK)) {
            estado = SIN_ENERGIA;
            return;
        }
        trabajando = true;
        estado = MONTANDO;
        if (++progreso % 25 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, 8, 0.25, 0.1, 0.25, 0.1);
            level.playSound(null, worldPosition, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        }
        if (progreso < TICKS)
            return;
        progreso = 0;
        BlockPos sitio = salida(level);
        SoldadoEntity s = new SoldadoEntity(DefensaRegistro.SOLDADO.get(), level);
        s.moveTo(sitio.getX() + 0.5, sitio.getY(), sitio.getZ() + 0.5, level.random.nextFloat() * 360, 0);
        s.nacer(worldPosition, dueno);
        if (!level.addFreshEntity(s))
            return;
        items.extractItem(0, ACERO, false);
        items.extractItem(1, CIRCUITOS, false);
        soldados.add(s.getUUID());
        perdidos.add(0);
        level.sendParticles(ParticleTypes.CLOUD, s.getX(), s.getY() + 0.3, s.getZ(), 14, 0.4, 0.1, 0.4, 0.03);
        level.playSound(null, sitio, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7f, 1.6f);
        if (soldados.size() == MAXIMO && dueno != null && level.getPlayerByUUID(dueno) instanceof ServerPlayer sp)
            DefensaLogros.dar(sp, "peloton");
    }

    /** Sale por el lado que esté libre; si no hay ninguno, por arriba. */
    private BlockPos salida(ServerLevel level) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos p = worldPosition.relative(d);
            if (level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty())
                return p;
        }
        return worldPosition.above();
    }

    // ------------------------------------------------------------------ pantalla y datos

    @Override
    public void botonGui(Player player, int id) {
        if (id == 0)
            orden = (orden + 1) % ORDENES.length;
        else if (id == 1)
            plan.clear();
        setChanged();
        sendData();
    }

    @Override
    public int getExtraGui(int i) {
        return switch (i) {
            case 0 -> orden;
            case 1 -> soldados.size();
            case 2 -> plan.size();
            case 3 -> estado;
            default -> 0;
        };
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return TICKS;
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Soldados: " + soldados.size() + " / " + MAXIMO).withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    " + ESTADOS[estado]).withStyle(estado <= MONTANDO ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(Component.literal("    Orden: " + ORDENES[orden].toLowerCase(java.util.Locale.ROOT)
                + (orden != PATRULLA ? "" : plan.isEmpty() ? " (alrededor)" : " (" + plan.size() + " puntos)")).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Orden", orden);
        tag.putInt("Progreso", progreso);
        tag.putInt("Estado", estado);
        tag.putLongArray("Plan", plan.stream().mapToLong(BlockPos::asLong).toArray());
        ListTag l = new ListTag();
        for (UUID id : soldados)
            l.add(NbtUtils.createUUID(id));
        tag.put("Soldados", l);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        orden = Math.floorMod(tag.getInt("Orden"), ORDENES.length);
        progreso = tag.getInt("Progreso");
        estado = Math.floorMod(tag.getInt("Estado"), ESTADOS.length);
        plan.clear();
        for (long p : tag.getLongArray("Plan"))
            plan.add(BlockPos.of(p));
        soldados.clear();
        perdidos.clear();
        for (Tag t : tag.getList("Soldados", Tag.TAG_INT_ARRAY)) {
            soldados.add(NbtUtils.loadUUID(t));
            perdidos.add(0);
        }
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
    }
}
