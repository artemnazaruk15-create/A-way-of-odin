package wayofodin.spears.client;

import wayofodin.spears.CommonProxy;
import wayofodin.spears.EntitySpear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerBipedArmor;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;

import java.util.List;
import java.util.Map;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        RenderingRegistry.registerEntityRenderingHandler(EntitySpear.class, RenderSpear::new);
    }

    @Override
    public void init() {
        for (Map.Entry<String, RenderPlayer> entry : Minecraft.getMinecraft().getRenderManager().getSkinMap().entrySet()) {
            RenderPlayer render = entry.getValue();
            // mainModel
            ObfuscationReflectionHelper.setPrivateValue(RenderLivingBase.class, render,
                    new Poses.Body("slim".equals(entry.getKey())), "field_77045_g", "mainModel");
            // слой брони, чтобы рукав брони поднимался вместе с рукой
            List<LayerRenderer<?>> layers = ObfuscationReflectionHelper.getPrivateValue(RenderLivingBase.class, render,
                    "field_177097_h", "layerRenderers");
            for (int i = 0; i < layers.size(); i++) {
                if (layers.get(i).getClass() == LayerBipedArmor.class) {
                    layers.set(i, new LayerBipedArmor(render) {
                        @Override
                        protected void initArmor() {
                            ModelBiped legs = new Poses.Armor(0.5F);
                            ModelBiped body = new Poses.Armor(1.0F);
                            this.modelLeggings = legs;
                            this.modelArmor = body;
                        }
                    });
                }
            }
        }
    }
}
