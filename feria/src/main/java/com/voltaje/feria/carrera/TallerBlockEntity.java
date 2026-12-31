package com.voltaje.feria.carrera;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeItems;
import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.LogrosFeria;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.vehiculo.Mejorable.Mejora;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** El taller: con un vehículo aparcado delante, sus dos brazos le cambian el motor, el turbo, las ruedas o la batería por otros mejores. */
public class TallerBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 200_000, ENTRA = 4_000, GASTO = 200, TARDA = 90;

    /** El vehículo que tiene delante, para la pantalla y los brazos. */
    private int vehiculo = -1;
    /** La mejora que está poniendo, o -1. */
    private int pone = -1;
    public int avance = 0;
    @Nullable
    private java.util.UUID para;

    public TallerBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
    }

    /** Lo que cuesta subir una mejora a ese nivel (1, 2 o 3). */
    public static List<ItemStack> precio(Mejora m, int nivel) {
        ItemStack bobina = VoltajeItems.BOBINA_COBRE.asStack(), circuito = VoltajeItems.CIRCUITO.asStack(), acero = VoltajeItems.LINGOTE_ACERO.asStack(), goma = VoltajeItems.PLASTICO.asStack(), litio = VoltajeItems.LINGOTE_LITIO.asStack();
        return switch (m) {
            case MOTOR -> nivel == 1 ? List.of(bobina.copyWithCount(4), circuito.copyWithCount(1)) : nivel == 2 ? List.of(bobina.copyWithCount(8), circuito.copyWithCount(2), acero.copyWithCount(4))
                    : List.of(bobina.copyWithCount(12), circuito.copyWithCount(4), VoltajeItems.MEJORA_VELOCIDAD.asStack());
            case TURBO -> nivel == 1 ? List.of(acero.copyWithCount(4), new ItemStack(Items.BLAZE_POWDER, 4)) : nivel == 2 ? List.of(acero.copyWithCount(8), new ItemStack(Items.BLAZE_POWDER, 8), circuito.copyWithCount(2))
                    : List.of(acero.copyWithCount(12), new ItemStack(Items.BLAZE_POWDER, 16), VoltajeItems.MEJORA_VELOCIDAD.asStack());
            case RUEDAS -> nivel == 1 ? List.of(goma.copyWithCount(4), acero.copyWithCount(2)) : nivel == 2 ? List.of(goma.copyWithCount(8), acero.copyWithCount(4), new ItemStack(Items.SLIME_BALL, 4))
                    : List.of(goma.copyWithCount(16), acero.copyWithCount(8), VoltajeItems.MEJORA_EFICIENCIA.asStack());
            case BATERIA -> nivel == 1 ? List.of(litio.copyWithCount(4), bobina.copyWithCount(2)) : nivel == 2 ? List.of(litio.copyWithCount(8), bobina.copyWithCount(4), circuito.copyWithCount(2))
                    : List.of(litio.copyWithCount(16), circuito.copyWithCount(4), VoltajeItems.MEJORA_EFICIENCIA.asStack());
        };
    }

    public static int tiene(Player p, ItemStack s) {
        return p.getInventory().items.stream().filter(i -> ItemStack.isSameItem(i, s)).mapToInt(ItemStack::getCount).sum();
    }

    // ------------------------------------------------------------------ el vehículo

    /** Donde hay que aparcar: los bloques de delante. */
    public AABB plaza() {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        Vec3 c = worldPosition.getBottomCenter().add(d.getStepX() * 3.2, 0, d.getStepZ() * 3.2);
        return new AABB(c, c).inflate(2.6, 0, 2.6).expandTowards(0, 2.5, 0).expandTowards(0, -1, 0);
    }

    @Nullable
    private Entity buscar() {
        if (level == null)
            return null;
        Vec3 c = plaza().getCenter();
        Entity mejor = null;
        for (Entity e : level.getEntities((Entity) null, plaza(), e -> e instanceof Mejorable && !(e instanceof BolidoEntity b && b.rival())))
            if (mejor == null || e.distanceToSqr(c) < mejor.distanceToSqr(c))
                mejor = e;
        return mejor;
    }

    @Nullable
    public Entity vehiculo() {
        Entity e = level == null || vehiculo < 0 ? null : level.getEntity(vehiculo);
        return e instanceof Mejorable && !e.isRemoved() ? e : null;
    }

    public int pone() {
        return pone;
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int INSTALAR = 0, PINTAR = 1, DORSAL = 2;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        Entity e = vehiculo();
        if (!(e instanceof Mejorable m)) {
            p.displayClientMessage(Component.literal("Aparca un vehículo delante del taller").withStyle(ChatFormatting.GOLD), true);
            return;
        }
        switch (campo) {
            case INSTALAR -> {
                if (pone >= 0 || valor < 0 || valor > 3)
                    return;
                Mejora q = Mejora.values()[valor];
                int n = m.nivel(q) + 1;
                if (n > Mejorable.MAXIMO)
                    return;
                if (fe() < GASTO * TARDA) {
                    p.displayClientMessage(Component.literal("Hacen falta " + GASTO * TARDA / 1000 + ".000 FE").withStyle(ChatFormatting.GOLD), true);
                    return;
                }
                List<ItemStack> cuesta = precio(q, n);
                if (!p.hasInfiniteMaterials()) {
                    if (cuesta.stream().anyMatch(s -> tiene(p, s) < s.getCount())) {
                        p.displayClientMessage(Component.literal("Te faltan materiales").withStyle(ChatFormatting.GOLD), true);
                        return;
                    }
                    for (ItemStack s : cuesta)
                        p.getInventory().clearOrCountMatchingItems(i -> ItemStack.isSameItem(i, s), s.getCount(), p.inventoryMenu.getCraftSlots());
                }
                pone = valor;
                avance = 0;
                para = p.getUUID();
            }
            case PINTAR -> {
                if (e instanceof BolidoEntity b)
                    b.pintar(valor);
            }
            case DORSAL -> {
                if (e instanceof BolidoEntity b)
                    b.dorsal(Math.floorMod(valor, 100));
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (pone < 0) {
            if (ticks % 5 == 0) {
                Entity e = buscar();
                int id = e == null ? -1 : e.getId();
                if (id != vehiculo) {
                    vehiculo = id;
                    sendData();
                }
            }
            return false;
        }
        Entity e = vehiculo();
        if (e == null || !plaza().inflate(1.5).contains(e.position()) || !gastar(GASTO)) {
            // se ha ido a medias: no se pierde nada
            Player p = para == null ? null : l.getPlayerByUUID(para);
            for (ItemStack s : precio(Mejora.values()[pone], e instanceof Mejorable m ? Math.min(3, m.nivel(Mejora.values()[pone]) + 1) : 1))
                if (p != null && !p.hasInfiniteMaterials())
                    p.getInventory().placeItemBackInInventory(s.copy());
            pone = -1;
            sendData();
            return false;
        }
        avance++;
        if (avance % 6 == 0) {
            Vec3 c = e.position().add((l.random.nextDouble() - 0.5) * e.getBbWidth(), 0.3 + l.random.nextDouble() * 0.5, (l.random.nextDouble() - 0.5) * e.getBbWidth());
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 6, 0.08, 0.08, 0.08, 0.25);
        }
        if (avance % 18 == 1)
            l.playSound(null, worldPosition, FeriaRegistro.SON_LLAVE.get(), SoundSource.BLOCKS, 0.8f, 0.9f + l.random.nextFloat() * 0.2f);
        if (avance >= TARDA) {
            Mejorable m = (Mejorable) e;
            Mejora q = Mejora.values()[pone];
            m.nivel(q, Math.min(3, m.nivel(q) + 1));
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + 0.8, e.getZ(), 14, 0.9, 0.4, 0.9, 0);
            l.playSound(null, worldPosition, FeriaRegistro.SON_SEMAFORO.get(), SoundSource.BLOCKS, 1, 1.6f);
            if (para != null && l.getPlayerByUUID(para) instanceof ServerPlayer p) {
                LogrosFeria.dar(p, "taller");
                p.displayClientMessage(Component.literal(q.nombre + " " + "I".repeat(m.nivel(q)) + " en su sitio").withStyle(ChatFormatting.AQUA), true);
                boolean todo = true;
                for (Mejora x : Mejora.values())
                    todo &= m.nivel(x) >= Mejorable.MAXIMO;
                if (todo)
                    LogrosFeria.dar(p, "tuneado");
            }
            pone = -1;
            sendData();
        }
        return true;
    }

    /** Para las escenas de ayuda. */
    public void demo(int mejora, int avance) {
        demo(mejora >= 0);
        pone = mejora;
        this.avance = avance;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && pone >= 0 && avance < TARDA)
            avance++;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public String nombre() {
        return "Taller de carreras";
    }

    @Override
    protected String estado() {
        return pone >= 0 ? "Instalando: " + Mejora.values()[pone].nombre : vehiculo >= 0 ? "Listo" : "Sin vehículo";
    }

    @Override
    protected void info(List<Component> t) {
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        if (clientPacket) {
            tag.putInt("Vehiculo", vehiculo);
            tag.putInt("Pone", pone);
            tag.putInt("Avance", avance);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        if (clientPacket && tag.contains("Vehiculo")) {
            vehiculo = tag.getInt("Vehiculo");
            pone = tag.getInt("Pone");
            avance = tag.getInt("Avance");
        }
    }
}
