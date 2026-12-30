package wayofodin.spears.client;

import wayofodin.spears.ItemSpear;
import wayofodin.spears.SpearConfig;
import wayofodin.spears.SpearsMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

/** Удар дальше ванильных 3 блоков. Мышь должна быть клавишей атаки. */
@Mod.EventBusSubscriber(modid = SpearsMod.MODID, value = Side.CLIENT)
public class Reach {
    @SubscribeEvent
    public static void onClick(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP player = mc.player;
        if (player == null || mc.currentScreen != null || !event.isButtonstate()) return;
        if (event.getButton() - 100 != mc.gameSettings.keyBindAttack.getKeyCode()) return;
        if (player.isHandActive() || !(player.getHeldItemMainhand().getItem() instanceof ItemSpear)) return;
        if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == RayTraceResult.Type.ENTITY) return;

        Vec3d eyes = player.getPositionEyes(1F);
        Vec3d look = player.getLook(1F);
        double reach = Math.min(6.0, SpearConfig.meleeReach);
        Vec3d end = eyes.add(look.scale(reach));
        RayTraceResult block = mc.world.rayTraceBlocks(eyes, end, false, true, false);
        double best = block == null ? reach : eyes.distanceTo(block.hitVec);

        Entity target = null;
        for (Entity e : mc.world.getEntitiesWithinAABBExcludingEntity(player,
                player.getEntityBoundingBox().grow(reach))) {
            if (!e.canBeCollidedWith()) continue;
            RayTraceResult hit = e.getEntityBoundingBox().grow(e.getCollisionBorderSize())
                    .calculateIntercept(eyes, end);
            if (hit != null && eyes.distanceTo(hit.hitVec) < best) {
                best = eyes.distanceTo(hit.hitVec);
                target = e;
            }
        }
        if (target != null) {
            mc.playerController.attackEntity(player, target);
            player.swingArm(EnumHand.MAIN_HAND);
            event.setCanceled(true);
        }
    }
}
