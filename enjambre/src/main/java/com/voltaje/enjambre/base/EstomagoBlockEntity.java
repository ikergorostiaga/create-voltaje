package com.voltaje.enjambre.base;

import java.util.List;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.Logros;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Alimento;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** El estómago: se traga lo que le echen, lo deshace y saca masa y energía para el nido y materias para su dueño. También muerde. */
public class EstomagoBlockEntity extends EdificioBlockEntity {

    public static final int HUECOS = 9, TRAGA = 1, MUERDE = 2, AJUSTE = 0;
    private static final int[] TARDA = { 20, 14, 10, 8, 6 }, BOCADO = { 4, 8, 16, 24, 32 };

    public final ItemStackHandler entra = new ItemStackHandler(HUECOS) {
        @Override
        protected void onContentsChanged(int i) {
            setChanged();
        }
    };
    public int ajustes = TRAGA | MUERDE, avance = 0, mordiscos = 0;
    /** Las materias que espera su dueño, si no está. */
    private final int[] guardadas = new int[Materia.TODAS.length];
    /** Solo para el dibujo: por dónde va el último mordisco. */
    public int muerde = 99;
    private int vistos = -1;

    public EstomagoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public int tarda() {
        return TARDA[Math.clamp(nivel, 1, TARDA.length) - 1];
    }

    /** De cuántas en cuántas se las come. */
    public int bocado() {
        return BOCADO[Math.clamp(nivel, 1, BOCADO.length) - 1];
    }

    public boolean ajuste(int cual) {
        return (ajustes & cual) != 0;
    }

    /** Lo que se está comiendo. */
    public ItemStack ahora() {
        for (int i = 0; i < HUECOS; i++)
            if (!entra.getStackInSlot(i).isEmpty())
                return entra.getStackInSlot(i);
        return ItemStack.EMPTY;
    }

    /** La energía que da una cosa: mucha si arde. */
    public static int fe(ItemStack s) {
        return Math.max(150, s.getBurnTime(null) * 6);
    }

    private Vec3 boca() {
        return worldPosition.getBottomCenter().add(0, 1.5, 0);
    }

    private boolean cabe(ItemStack s) {
        return ItemHandlerHelper.insertItem(entra, s, true).getCount() < s.getCount();
    }

    private void tragar(ServerLevel l) {
        Vec3 b = boca();
        for (ItemEntity x : l.getEntitiesOfClass(ItemEntity.class, new AABB(worldPosition).inflate(4, 3, 4), e -> e.isAlive() && e.tickCount > 10)) {
            if (!cabe(x.getItem()))
                continue;
            Vec3 d = b.subtract(x.position());
            double plano = d.horizontalDistance();
            // a la que se queda dando vueltas por el borde la acaba atrapando
            if (plano < 0.75 && Math.abs(d.y) < 1.2 || plano < 2.6 && ticks % 60 == 0) {
                ItemStack r = ItemHandlerHelper.insertItem(entra, x.getItem().copy(), false);
                l.playSound(null, worldPosition, EnjambreRegistro.SON_ABSORBER.get(), SoundSource.BLOCKS, 0.4f, 0.7f);
                mordiscos++;
                if (r.isEmpty())
                    x.discard();
                else
                    x.setItem(r);
                sendData();
                continue;
            }
            // un salto por encima del borde y para dentro
            double sube = plano > 1.5 ? 0.02 : 0.09;
            x.setDeltaMovement(x.getDeltaMovement().scale(0.8).add(d.multiply(1, 0, 1).normalize().scale(0.055)).add(0, d.y > -0.2 ? sube + 0.03 : 0, 0));
            x.hasImpulse = true;
        }
    }

    private void morder(ServerLevel l, NidoBlockEntity n) {
        for (LivingEntity v : l.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(1.3, 2, 1.3), v -> v instanceof Enemy && v.isAlive() && !v.isInvulnerable() && Cuerpo.alien(v) == null)) {
            v.invulnerableTime = 0;
            v.hurt(l.damageSources().stalagmite(), 6 + 3 * nivel);
            v.setDeltaMovement(worldPosition.getBottomCenter().subtract(v.position()).multiply(0.12, 0, 0.12).add(0, 0.25, 0));
            v.hurtMarked = true;
            mordiscos++;
            l.playSound(null, worldPosition, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 1, 0.8f);
            if (!v.isAlive()) {
                n.ganar(8);
                dar(Materia.ORGANICO, 2);
                bulto(0xC2504A, true);
            }
            sendData();
            return;
        }
    }

    private void dar(Materia m, int n) {
        guardadas[m.ordinal()] += n;
        setChanged();
    }

    private void repartir(ServerLevel l) {
        if (dueno == null || !(l.getServer().getPlayerList().getPlayer(dueno) instanceof ServerPlayer p))
            return;
        Cuerpo c = Cuerpo.alien(p);
        if (c == null)
            return;
        for (Materia m : Materia.TODAS)
            if (guardadas[m.ordinal()] > 0) {
                int n = guardadas[m.ordinal()];
                guardadas[m.ordinal()] = 0;
                Evolucion.recibir(p, c, new Alimento.Da(0, m, n), 1);
                Logros.dar(p, "digerir");
            }
    }

    @Override
    protected boolean trabajar(ServerLevel l, NidoBlockEntity n) {
        if (ajuste(TRAGA))
            tragar(l);
        if (ajuste(MUERDE) && ticks % 10 == 0)
            morder(l, n);
        if (ticks % 40 == 0)
            repartir(l);
        ItemStack s = ahora();
        if (s.isEmpty()) {
            avance = 0;
            return false;
        }
        if (++avance < tarda())
            return true;
        avance = 0;
        int k = Math.min(bocado(), s.getCount());
        Alimento.Da d = Alimento.de(s);
        int fe = fe(s) * k;
        ItemStack resto = s.getCraftingRemainingItem();
        for (int i = 0; i < HUECOS; i++)
            if (entra.getStackInSlot(i) == s) {
                entra.extractItem(i, k, false);
                break;
            }
        if (!resto.isEmpty())
            n.recibe(resto.copyWithCount(resto.getCount() * k));
        n.meter(fe);
        int tinta = 0xA8FF60;
        if (d != null) {
            n.ganar(Math.max(0.1f, d.masa() * k * 0.7f));
            if (d.materia() != null) {
                dar(d.materia(), d.cuanta() * k);
                tinta = d.materia().color;
            }
        } else
            n.ganar(0.1f * k);
        bulto(tinta, true);
        if (l.random.nextInt(3) == 0)
            l.playSound(null, worldPosition, EnjambreRegistro.SON_DEVORAR.get(), SoundSource.BLOCKS, 0.3f, 0.6f);
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (!level.isClientSide)
            return;
        muerde++;
        if (vistos >= 0 && vistos != mordiscos)
            muerde = 0;
        vistos = mordiscos;
        if (trabaja)
            avance = Math.min(avance + 1, tarda());
    }

    @Override
    public void pedir(ServerPlayer p, int que, int dato, ItemStack cosa) {
        if (que == AJUSTE)
            ajustes ^= dato & 3;
        setChanged();
        sendData();
    }

    @Override
    public Component informe() {
        ItemStack s = ahora();
        return s.isEmpty() ? Component.translatable("estomago.voltaje_enjambre.vacio") : Component.translatable("estomago.voltaje_enjambre.come", s.getHoverName());
    }

    @Override
    protected void gafas(List<Component> t) {
        t.add(Component.literal("    ").append(informe().copy().withStyle(ahora().isEmpty() ? ChatFormatting.GRAY : ChatFormatting.AQUA)));
    }

    /** Al romperlo, lo que tuviera dentro. */
    @Override
    public void destroy() {
        super.destroy();
        for (int i = 0; i < HUECOS; i++)
            if (!entra.getStackInSlot(i).isEmpty())
                net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), entra.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.write(t, r, cliente);
        t.put("Entra", entra.serializeNBT(r));
        t.putInt("Ajustes", ajustes);
        t.putInt("Avance", avance);
        if (cliente)
            t.putInt("Mordiscos", mordiscos);
        else
            t.putIntArray("Guardadas", guardadas);
    }

    @Override
    protected void read(CompoundTag t, HolderLookup.Provider r, boolean cliente) {
        super.read(t, r, cliente);
        entra.deserializeNBT(r, t.getCompound("Entra"));
        ajustes = t.contains("Ajustes") ? t.getInt("Ajustes") : TRAGA | MUERDE;
        avance = t.getInt("Avance");
        if (cliente) {
            mordiscos = t.getInt("Mordiscos");
            return;
        }
        int[] g = t.getIntArray("Guardadas");
        System.arraycopy(g, 0, guardadas, 0, Math.min(g.length, guardadas.length));
    }
}
