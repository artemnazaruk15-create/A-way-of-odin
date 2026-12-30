package wayofodin.spears;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.CombatRules;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Броня цели считается против копий в armorMultiplier раз сильнее. Щиты и износ брони ванильные. */
@Mod.EventBusSubscriber(modid = SpearsMod.MODID)
public class ArmorHandler {
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent e) {
        DamageSource source = e.getSource();
        Entity direct = source.getImmediateSource();
        float raw;
        if (direct instanceof EntitySpear) {
            raw = ((EntitySpear) direct).rawDamage;
        } else if (direct instanceof EntityLivingBase && direct == source.getTrueSource()
                && ((EntityLivingBase) direct).getHeldItemMainhand().getItem() instanceof ItemSpear) {
            ItemSpear spear = (ItemSpear) ((EntityLivingBase) direct).getHeldItemMainhand().getItem();
            raw = (float) (spear.charred ? SpearConfig.charredMeleeDamage : SpearConfig.woodenMeleeDamage);
        } else {
            return;
        }
        EntityLivingBase target = e.getEntityLiving();
        float armor = target.getTotalArmorValue();
        float tough = (float) target.getEntityAttribute(SharedMonsterAttributes.ARMOR_TOUGHNESS).getAttributeValue();
        float normal = CombatRules.getDamageAfterAbsorb(raw, armor, tough);
        float boosted = CombatRules.getDamageAfterAbsorb(raw, armor * (float) SpearConfig.armorMultiplier, tough);
        if (normal > 0) e.setAmount(e.getAmount() * boosted / normal);
    }
}
