package com.voltaje.cromo.sillon;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.red.EfectoPayload;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** El sillón: tumba al paciente, le carga la batería del cuerpo y le cambia las piezas con sus dos brazos. */
public class SillonBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACIDAD = 500_000, ENTRADA = 10_000, FE_OPERACION = 10_000, DURACION = 100, CARGA = 2_500;

    private final MotorEnergyStorage energia = new MotorEnergyStorage(CAPACIDAD, ENTRADA);
    /** Los ticks que faltan de operación (0 si no hay), en qué hueco, y la pieza nueva (vacía si solo quita la que hay). */
    private int opera = 0;
    @Nullable
    private Hueco hueco;
    private ItemStack pieza = ItemStack.EMPTY;
    private boolean ocupado = false;
    private int reloj = 0, contado = -1;
    @Nullable
    private AsientoSillonEntity asiento;

    /** Para el dibujo: el reloj, y lo metidos que están los brazos (de 0, recogidos, a 1). */
    public int ticks = 0;
    public float brazos = 0, brazosAntes = 0;

    public SillonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energia;
    }

    public int fe() {
        return energia.getEnergyStored();
    }

    /** De los pies a la cabecera. */
    public Direction hacia() {
        return getBlockState().getValue(SillonBlock.FACING);
    }

    public int opera() {
        return opera;
    }

    public boolean ocupado() {
        return ocupado;
    }

    @Nullable
    public Hueco hueco() {
        return hueco;
    }

    public ItemStack pieza() {
        return pieza;
    }

    // ------------------------------------------------------------------ el paciente

    /** Donde van las caderas del paciente. */
    public Vec3 sitio() {
        Direction d = hacia();
        return Vec3.atBottomCenterOf(worldPosition).add(d.getStepX() * 0.55, 0.62, d.getStepZ() * 0.55);
    }

    public void tumbar(LivingEntity quien) {
        if (!(level instanceof ServerLevel server))
            return;
        if (paciente() != null) {
            if (quien instanceof Player p)
                p.displayClientMessage(Component.literal("El sillón está ocupado").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        AsientoSillonEntity a = CromoRegistro.ASIENTO.get().create(server);
        if (a == null)
            return;
        Vec3 v = sitio();
        float yaw = hacia().getOpposite().toYRot();
        a.moveTo(v.x, v.y, v.z, yaw, 0);
        a.en(worldPosition);
        server.addFreshEntity(a);
        quien.setYRot(yaw);
        quien.setXRot(0);
        quien.setYHeadRot(yaw);
        if (quien.startRiding(a, true)) {
            asiento = a;
            ocupado = true;
            sendData();
        } else
            a.discard();
    }

    /** Quien está tumbado. */
    @Nullable
    public LivingEntity paciente() {
        if (level == null)
            return null;
        if (asiento == null || asiento.isRemoved()) {
            List<AsientoSillonEntity> l = level.getEntitiesOfClass(AsientoSillonEntity.class, new AABB(sitio(), sitio()).inflate(0.4), Entity::isAlive);
            asiento = l.isEmpty() ? null : l.get(0);
        }
        return asiento != null && asiento.getFirstPassenger() instanceof LivingEntity e ? e : null;
    }

    // ------------------------------------------------------------------ operar

    private boolean puede(Player p) {
        if (opera > 0)
            return false;
        if (energia.getEnergyStored() < FE_OPERACION) {
            p.displayClientMessage(Component.literal("Al sillón le falta energía: " + FE_OPERACION + " FE por operación").withStyle(ChatFormatting.RED), true);
            return false;
        }
        return true;
    }

    /** Mete en ese hueco el implante de esa casilla del inventario. */
    public void instalar(Player p, Hueco h, int casilla) {
        if (casilla < 0 || casilla >= p.getInventory().getContainerSize() || !puede(p))
            return;
        ItemStack s = p.getInventory().getItem(casilla);
        if (!(s.getItem() instanceof ImplanteItem x) || !Cuerpo.de(p).cabe(h, x.implante))
            return;
        pieza = s.split(1);
        empezar(p, h);
    }

    public void quitar(Player p, Hueco h) {
        if (Cuerpo.de(p).en(h) == null || !puede(p))
            return;
        pieza = ItemStack.EMPTY;
        empezar(p, h);
    }

    /** Lo mismo sin pantalla, para la orden de los operadores: a quien ya esté tumbado. */
    public boolean operar(LivingEntity e, Hueco h, ItemStack s) {
        if (opera > 0 || energia.getEnergyStored() < FE_OPERACION || paciente() != e || !(s.getItem() instanceof ImplanteItem x) || !Cuerpo.de(e).cabe(h, x.implante))
            return false;
        pieza = s;
        empezar(e, h);
        return true;
    }

    private void empezar(LivingEntity p, Hueco h) {
        energia.consume(FE_OPERACION);
        hueco = h;
        opera = DURACION;
        p.level().playSound(null, worldPosition, CromoRegistro.SON_OPERACION.get(), SoundSource.BLOCKS, 0.9f, 1);
        notifyUpdate();
    }

    private void terminar(ServerLevel server, LivingEntity e) {
        Cuerpo c = Cuerpo.de(e);
        Hueco h = hueco;
        ItemStack nueva = pieza;
        pieza = ItemStack.EMPTY;
        hueco = null;
        if (h == null)
            return;
        Cuerpo.Puesto puesto = nueva.getItem() instanceof ImplanteItem x ? new Cuerpo.Puesto(x.implante, ImplanteItem.calidad(nueva)) : null;
        Cuerpo.Puesto antes = c.poner(h, puesto);
        CuerpoEventos.repasar(e, c);
        if (antes != null)
            devolver(e, ImplanteItem.con(antes));
        if (puesto != null) {
            EfectoPayload.enviar(e, EfectoPayload.ARRANQUE, puesto.implante.ordinal());
            server.playSound(null, e.blockPosition(), CromoRegistro.SON_ARRANQUE.get(), SoundSource.PLAYERS, 0.8f, 1);
            if (e instanceof net.minecraft.server.level.ServerPlayer p)
                logros(p, c, puesto);
        }
    }

    private static void logros(net.minecraft.server.level.ServerPlayer p, Cuerpo c, Cuerpo.Puesto puesto) {
        com.voltaje.cromo.LogrosCromo.dar(p, "primer_implante");
        if (puesto.calidad == Calidad.LEGENDARIO)
            com.voltaje.cromo.LogrosCromo.dar(p, "legendario");
        if (puesto.implante.tipo == com.voltaje.cromo.cuerpo.Tipo.BRAZOS)
            com.voltaje.cromo.LogrosCromo.dar(p, "brazos_nuevos");
        if (c.puestos().size() == Hueco.values().length)
            com.voltaje.cromo.LogrosCromo.dar(p, "todo_cromo");
        if (c.donde(Implante.OJO_NOCTURNO) != null && c.donde(Implante.OJO_TACTICO) != null)
            com.voltaje.cromo.LogrosCromo.dar(p, "ojos_nuevos");
    }

    private void devolver(LivingEntity e, ItemStack s) {
        if (e instanceof Player p && p.addItem(s))
            return;
        Containers.dropItemStack(e.level(), e.getX(), e.getY() + 0.5, e.getZ(), s);
    }

    /** Si el paciente se levanta a medias, la pieza no se pierde. */
    private void suspender() {
        if (!pieza.isEmpty() && level != null)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, pieza);
        pieza = ItemStack.EMPTY;
        hueco = null;
        opera = 0;
        notifyUpdate();
    }

    public void alRomper() {
        if (opera > 0)
            suspender();
        if (asiento != null)
            asiento.discard();
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        ticks++;
        brazosAntes = brazos;
        brazos = Math.clamp(brazos + (opera > 12 ? 0.07f : -0.07f), 0, 1);
        if (!(level instanceof ServerLevel server)) {
            if (opera > 0)
                opera--;
            return;
        }
        LivingEntity e = paciente();
        if (e != null != ocupado) {
            ocupado = e != null;
            sendData();
        }
        if (e == null) {
            if (opera > 0)
                suspender();
        } else {
            if (opera > 0 && --opera == 0) {
                terminar(server, e);
                notifyUpdate();
            }
            Cuerpo c = Cuerpo.si(e);
            if (c != null) {
                int entra = c.cargar(Math.min(CARGA, energia.getEnergyStored()), false);
                energia.consume(entra);
            }
        }
        if (++reloj % 10 == 0 && contado != fe()) {
            contado = fe();
            setChanged();
            sendData();
        }
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(2);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        t.add(Component.literal("    Sillón de operaciones").withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    " + (opera > 0 ? "Operando" : ocupado ? "Con un paciente" : "Libre")).withStyle(opera > 0 ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        t.add(Component.literal("    Energía: " + fe() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("    Cada operación: " + FE_OPERACION + " FE").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registros, boolean cliente) {
        super.write(tag, registros, cliente);
        tag.putInt("Energia", fe());
        tag.putInt("Opera", opera);
        tag.putInt("Hueco", hueco == null ? -1 : hueco.ordinal());
        if (!pieza.isEmpty())
            tag.put("Pieza", pieza.save(registros));
        if (cliente)
            tag.putBoolean("Ocupado", ocupado);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registros, boolean cliente) {
        super.read(tag, registros, cliente);
        energia.setEnergy(tag.getInt("Energia"));
        opera = tag.getInt("Opera");
        hueco = Hueco.de(tag.getInt("Hueco"));
        pieza = tag.contains("Pieza") ? ItemStack.parseOptional(registros, tag.getCompound("Pieza")) : ItemStack.EMPTY;
        if (cliente)
            ocupado = tag.getBoolean("Ocupado");
    }

    /** Para las escenas de ayuda, donde no hay servidor. */
    public void demo(int ticks, @Nullable Hueco h, ItemStack s) {
        opera = ticks;
        hueco = h;
        pieza = s;
        ocupado = true;
    }
}
