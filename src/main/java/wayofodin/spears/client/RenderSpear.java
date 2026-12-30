package wayofodin.spears.client;

import wayofodin.spears.EntitySpear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class RenderSpear extends Render<EntitySpear> {
    public RenderSpear(RenderManager manager) {
        super(manager);
    }

    @Override
    public void doRender(EntitySpear e, double x, double y, double z, float yaw, float partial) {
        GlStateManager.pushMatrix();
        GlStateManager.translate(x, y, z);
        GlStateManager.rotate(e.prevRotationYaw + (e.rotationYaw - e.prevRotationYaw) * partial, 0, 1, 0);
        float pitch = e.prevRotationPitch + (e.rotationPitch - e.prevRotationPitch) * partial;
        GlStateManager.rotate(90F - pitch, 1, 0, 0);
        GlStateManager.translate(0, -1.2F, 0);
        bindEntityTexture(e);
        Minecraft.getMinecraft().getRenderItem().renderItem(new ItemStack(e.item()),
                ItemCameraTransforms.TransformType.NONE);
        GlStateManager.popMatrix();
        super.doRender(e, x, y, z, yaw, partial);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySpear e) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
