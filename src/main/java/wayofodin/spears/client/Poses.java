package wayofodin.spears.client;

import wayofodin.spears.SpearConfig;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;

/** Поза замаха для тела игрока и для брони. */
final class Poses {
    static void apply(ModelBiped model, Entity entity) {
        if (!(entity instanceof EntityLivingBase)) return;
        EntityLivingBase e = (EntityLivingBase) entity;
        float c = Charge.of(e);
        if (c <= 0) return;
        EnumHandSide side = e.getActiveHand() == EnumHand.MAIN_HAND
                ? e.getPrimaryHand() : e.getPrimaryHand().opposite();
        ModelRenderer arm = side == EnumHandSide.RIGHT ? model.bipedRightArm : model.bipedLeftArm;
        arm.rotateAngleX += ((float) Math.toRadians(SpearConfig.armAngle) - arm.rotateAngleX) * c;
        arm.rotateAngleY *= 1 - c;
    }

    static class Body extends ModelPlayer {
        Body(boolean slim) {
            super(0F, slim);
        }

        @Override
        public void setRotationAngles(float a, float b, float age, float yaw, float pitch, float scale, Entity e) {
            super.setRotationAngles(a, b, age, yaw, pitch, scale, e);
            apply(this, e);
            copyModelAngles(bipedRightArm, bipedRightArmwear);
            copyModelAngles(bipedLeftArm, bipedLeftArmwear);
        }
    }

    static class Armor extends ModelBiped {
        Armor(float size) {
            super(size);
        }

        @Override
        public void setRotationAngles(float a, float b, float age, float yaw, float pitch, float scale, Entity e) {
            super.setRotationAngles(a, b, age, yaw, pitch, scale, e);
            apply(this, e);
        }
    }
}
