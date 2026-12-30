package wayofodin.spears.client;

import wayofodin.spears.ItemSpear;
import wayofodin.spears.SpearConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;

final class Charge {
    /** 0 = не замахивается, 1 = полный замах */
    static float of(EntityLivingBase e) {
        if (e == null || !e.isHandActive() || !(e.getActiveItemStack().getItem() instanceof ItemSpear)) return 0F;
        float ticks = e.getItemInUseMaxCount() + Minecraft.getMinecraft().getRenderPartialTicks();
        return Math.min(1F, ticks / Math.max(1, SpearConfig.chargeTicks));
    }
}
