package wayofodin.spears;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemSpear extends Item {
    public final boolean charred;

    public ItemSpear(String name, boolean charred) {
        this.charred = charred;
        setRegistryName(SpearsMod.MODID, name);
        setTranslationKey(SpearsMod.MODID + "." + name);
        setMaxStackSize(4);
        setCreativeTab(CreativeTabs.COMBAT);
    }

    public double throwDamage() {
        return charred ? SpearConfig.charredThrowDamage : SpearConfig.woodenThrowDamage;
    }

    public double throwBreak() {
        return charred ? SpearConfig.charredThrowBreak : SpearConfig.woodenThrowBreak;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        player.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, player.getHeldItem(hand));
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World world, EntityLivingBase user, int timeLeft) {
        if (!(user instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) user;
        float charge = Math.min(1F, (getMaxItemUseDuration(stack) - timeLeft) / (float) Math.max(1, SpearConfig.chargeTicks));
        if (charge < 0.3F) return;

        if (!world.isRemote) {
            EntitySpear spear = new EntitySpear(world, player);
            spear.setup(charred, charge, !player.capabilities.isCreativeMode);
            spear.shoot(player, player.rotationPitch, player.rotationYaw, 0F,
                    (float) SpearConfig.velocity * charge, (float) SpearConfig.inaccuracy);
            world.spawnEntity(spear);
        }
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_SNOWBALL_THROW,
                SoundCategory.PLAYERS, 0.7F, 0.6F);
        if (!player.capabilities.isCreativeMode) stack.shrink(1);
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        boolean creative = attacker instanceof EntityPlayer && ((EntityPlayer) attacker).capabilities.isCreativeMode;
        double chance = charred ? SpearConfig.charredMeleeBreak : SpearConfig.woodenMeleeBreak;
        if (!attacker.world.isRemote && !creative && attacker.getRNG().nextDouble() < chance) {
            attacker.world.playSound(null, attacker.posX, attacker.posY, attacker.posZ,
                    SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 0.8F, 1.0F);
            stack.shrink(1);
        }
        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot, ItemStack stack) {
        Multimap<String, AttributeModifier> map = HashMultimap.create();
        if (slot == EntityEquipmentSlot.MAINHAND) {
            double damage = charred ? SpearConfig.charredMeleeDamage : SpearConfig.woodenMeleeDamage;
            map.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                    new AttributeModifier(ATTACK_DAMAGE_MODIFIER, "Weapon modifier", damage - 1.0, 0));
            map.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                    new AttributeModifier(ATTACK_SPEED_MODIFIER, "Weapon modifier", SpearConfig.attackSpeed - 4.0, 0));
        }
        return map;
    }
}
