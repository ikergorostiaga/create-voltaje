package com.voltaje.client;

import java.lang.reflect.Method;
import java.util.HashSet;
import java.util.Set;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.cinturon.CinturonItem;
import com.voltaje.modulos.DobleSaltoPayload;
import com.voltaje.modulos.ModuloArmaduraItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Lo que hacen en el juego del jugador el módulo visor, el doble salto y el cinturón de herramientas. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public class ModulosCliente {

    // ------------------------------------------------------------------ visor
    private static Method setSharedFlag;
    private static boolean sinReflexion = false;
    private static final Set<Integer> BRILLANDO = new HashSet<>();

    private static void brillo(Entity e, boolean si) {
        if (sinReflexion)
            return;
        try {
            if (setSharedFlag == null) {
                setSharedFlag = Entity.class.getDeclaredMethod("setSharedFlag", int.class, boolean.class);
                setSharedFlag.setAccessible(true);
            }
            setSharedFlag.invoke(e, 6, si);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            sinReflexion = true;
        }
    }

    private static void visor(Minecraft mc, LocalPlayer p) {
        boolean activo = ModuloArmaduraItem.activo(p, ArmorItem.Type.HELMET, VoltajeComponents.VISOR, 1);
        Set<Integer> ahora = new HashSet<>();
        if (activo) {
            int r = VoltajeConfig.get(VoltajeConfig.VISOR_RADIO);
            for (Entity e : mc.level.getEntities(p, new AABB(p.blockPosition()).inflate(r),
                    e -> e instanceof LivingEntity && !(e instanceof ArmorStand) && e.isAlive())) {
                brillo(e, true);
                ahora.add(e.getId());
            }
        }
        for (Integer id : BRILLANDO)
            if (!ahora.contains(id)) {
                Entity e = mc.level.getEntity(id);
                if (e != null)
                    brillo(e, false);
            }
        BRILLANDO.clear();
        BRILLANDO.addAll(ahora);
    }

    // ------------------------------------------------------------------ doble salto
    private static boolean saltoAntes = false, usado = false;

    private static void dobleSalto(Minecraft mc, LocalPlayer p) {
        boolean salto = mc.options.keyJump.isDown();
        if (p.onGround() || p.isInWater() || p.isInLava() || p.onClimbable() || p.getAbilities().flying || p.isPassenger())
            usado = false;
        else if (salto && !saltoAntes && !usado && !p.isFallFlying()
                && ModuloArmaduraItem.activo(p, ArmorItem.Type.LEGGINGS, VoltajeComponents.DOBLE_SALTO,
                        VoltajeConfig.get(VoltajeConfig.DOBLE_SALTO_FE))) {
            usado = true;
            Vec3 v = p.getDeltaMovement();
            p.setDeltaMovement(v.x * 1.1, 0.6, v.z * 1.1);
            p.fallDistance = 0;
            PacketDistributor.sendToServer(new DobleSaltoPayload());
        }
        saltoAntes = salto;
    }

    @SubscribeEvent
    public static void onTickPost(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            BRILLANDO.clear();
            return;
        }
        visor(mc, p);
        dobleSalto(mc, p);
    }

    // ------------------------------------------------------------------ cinturón
    private static BlockPos ultimo;

    private static float velocidad(ItemStack s, BlockState st) {
        float v = s.getDestroySpeed(st);
        if (st.requiresCorrectToolForDrops() && !s.isCorrectToolForDrops(st))
            v = Math.min(v, 0.1f);
        return v;
    }

    @SubscribeEvent
    public static void onTickPre(ClientTickEvent.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null || mc.gameMode == null || mc.screen != null || p.isSpectator() || p.isCreative()
                || !mc.options.keyAttack.isDown()) {
            ultimo = null;
            return;
        }
        if (!(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK)
            return;
        BlockPos pos = bhr.getBlockPos();
        if (pos.equals(ultimo))
            return;
        ultimo = pos.immutable();
        if (!CinturonItem.lleva(p))
            return;
        BlockState st = mc.level.getBlockState(pos);
        if (st.isAir() || st.getDestroySpeed(mc.level, pos) <= 0)
            return;
        Inventory inv = p.getInventory();
        float mejor = velocidad(p.getMainHandItem(), st);
        int cual = -1;
        for (int i = 0; i < 36; i++) {
            if (i == inv.selected)
                continue;
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || s.getItem() instanceof CinturonItem)
                continue;
            if (s.isDamageableItem() && s.getMaxDamage() - s.getDamageValue() <= 2)
                continue;
            float v = velocidad(s, st);
            if (v > mejor + 0.01f) {
                mejor = v;
                cual = i;
            }
        }
        if (cual < 0)
            return;
        if (cual < 9)
            inv.selected = cual;
        else
            mc.gameMode.handlePickItem(cual);
    }
}
