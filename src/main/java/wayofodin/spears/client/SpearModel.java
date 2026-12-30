package wayofodin.spears.client;

import wayofodin.spears.SpearConfig;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.client.model.BakedModelWrapper;
import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;
import javax.vecmath.Vector3f;

/** В инвентаре спрайт, в руках модель; при замахе модель доворачивается. */
public class SpearModel extends BakedModelWrapper<IBakedModel> {
    private final IBakedModel sprite;
    private final float charge;
    private final ItemOverrideList overrides;

    public SpearModel(IBakedModel model, IBakedModel sprite) {
        this(model, sprite, 0F);
    }

    private SpearModel(IBakedModel model, IBakedModel sprite, float charge) {
        super(model);
        this.sprite = sprite;
        this.charge = charge;
        this.overrides = new ItemOverrideList(ImmutableList.of()) {
            @Override
            public IBakedModel handleItemState(IBakedModel self, ItemStack stack, World world, EntityLivingBase e) {
                float c = e != null && stack == e.getActiveItemStack() ? Charge.of(e) : 0F;
                return c > 0 ? new SpearModel(originalModel, SpearModel.this.sprite, c) : self;
            }
        };
    }

    @Override
    public boolean isGui3d() {
        return false; // чтобы спрайт в инвентаре не затенялся как блок
    }

    @Override
    public ItemOverrideList getOverrides() {
        return overrides;
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(TransformType type) {
        if (type == TransformType.GUI) return sprite.handlePerspective(type);

        Matrix4f base = originalModel.handlePerspective(type).getRight();
        boolean third = type == TransformType.THIRD_PERSON_LEFT_HAND || type == TransformType.THIRD_PERSON_RIGHT_HAND;
        boolean first = type == TransformType.FIRST_PERSON_LEFT_HAND || type == TransformType.FIRST_PERSON_RIGHT_HAND;
        if (charge <= 0 || !(third || first)) return Pair.of(this, base);

        double degrees = third ? SpearConfig.armAngle + SpearConfig.spearTilt : SpearConfig.firstPersonRotation;
        Matrix4f result = new Matrix4f();
        result.setIdentity();
        result.rotX((float) Math.toRadians(degrees * charge));
        if (first) {
            result.setTranslation(new Vector3f(0F, (float) SpearConfig.firstPersonUp * charge,
                    (float) SpearConfig.firstPersonBack * charge));
        }
        if (base != null) result.mul(base);
        return Pair.of(this, result);
    }
}
