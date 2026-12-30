package wayofodin.spears;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;
import net.minecraftforge.fml.common.registry.GameRegistry;

@Mod(modid = SpearsMod.MODID, name = "A Way of Odin", version = "0.1", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber(modid = SpearsMod.MODID)
public class SpearsMod {
    public static final String MODID = "wayofodin";

    @SidedProxy(clientSide = "wayofodin.spears.client.ClientProxy", serverSide = "wayofodin.spears.CommonProxy")
    public static CommonProxy proxy;

    public static final ItemSpear WOODEN = new ItemSpear("wooden_spear", false);
    public static final ItemSpear CHARRED = new ItemSpear("charred_spear", true);

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        GameRegistry.addSmelting(WOODEN, new ItemStack(CHARRED), 0.1F);
        proxy.init();
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().registerAll(WOODEN, CHARRED);
    }

    @SubscribeEvent
    public static void entities(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntitySpear.class)
                .id(new ResourceLocation(MODID, "spear"), 0)
                .name(MODID + ".spear")
                .tracker(64, 10, true)
                .build());
    }
}
