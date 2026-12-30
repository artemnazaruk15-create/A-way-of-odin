package wayofodin.spears.client;

import wayofodin.spears.ItemSpear;
import wayofodin.spears.SpearsMod;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = SpearsMod.MODID, value = Side.CLIENT)
public class Models {
    private static ModelResourceLocation sprite(ItemSpear item) {
        return new ModelResourceLocation(new ResourceLocation(SpearsMod.MODID,
                item.getRegistryName().getPath() + "_sprite"), "inventory");
    }

    @SubscribeEvent
    public static void register(ModelRegistryEvent e) {
        for (ItemSpear item : new ItemSpear[]{SpearsMod.WOODEN, SpearsMod.CHARRED}) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
            ModelLoader.registerItemVariants(item, item.getRegistryName(),
                    new ResourceLocation(SpearsMod.MODID, item.getRegistryName().getPath() + "_sprite"));
        }
    }

    @SubscribeEvent
    public static void bake(ModelBakeEvent e) {
        for (ItemSpear item : new ItemSpear[]{SpearsMod.WOODEN, SpearsMod.CHARRED}) {
            ModelResourceLocation main = new ModelResourceLocation(item.getRegistryName(), "inventory");
            IBakedModel model = e.getModelRegistry().getObject(main);
            IBakedModel flat = e.getModelRegistry().getObject(sprite(item));
            if (model != null && flat != null) e.getModelRegistry().putObject(main, new SpearModel(model, flat));
        }
    }
}
