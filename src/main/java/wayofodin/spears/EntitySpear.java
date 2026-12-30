package wayofodin.spears;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntitySpear extends EntityThrowable {
    private static final DataParameter<Boolean> CHARRED =
            EntityDataManager.createKey(EntitySpear.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> STUCK =
            EntityDataManager.createKey(EntitySpear.class, DataSerializers.BOOLEAN);

    private float charge = 1F;
    private boolean canPickUp = true;
    private BlockPos stuckIn = BlockPos.ORIGIN;
    private int stuckTicks;
    /** Урон до брони, нужен обработчику брони */
    public float rawDamage;

    public EntitySpear(World world) {
        super(world);
        setSize(0.3F, 0.3F);
    }

    public EntitySpear(World world, EntityLivingBase thrower) {
        super(world, thrower);
        setSize(0.3F, 0.3F);
    }

    public void setup(boolean charred, float charge, boolean canPickUp) {
        dataManager.set(CHARRED, charred);
        this.charge = charge;
        this.canPickUp = canPickUp;
    }

    @Override
    protected void entityInit() {
        dataManager.register(CHARRED, false);
        dataManager.register(STUCK, false);
    }

    public ItemSpear item() {
        return dataManager.get(CHARRED) ? SpearsMod.CHARRED : SpearsMod.WOODEN;
    }

    @Override
    protected float getGravityVelocity() {
        return (float) SpearConfig.gravity;
    }

    @Override
    public void onUpdate() {
        if (!dataManager.get(STUCK)) {
            super.onUpdate();
            return;
        }
        onEntityUpdate();
        prevRotationPitch = rotationPitch;
        prevRotationYaw = rotationYaw;
        motionX = motionY = motionZ = 0;
        if (!world.isRemote) {
            if (world.isAirBlock(stuckIn)) {
                drop();
                setDead();
            } else if (++stuckTicks > 6000) {
                setDead();
            }
        }
    }

    @Override
    protected void onImpact(RayTraceResult hit) {
        if (hit.typeOfHit == RayTraceResult.Type.BLOCK) {
            IBlockState state = world.getBlockState(hit.getBlockPos());
            // трава, цветы и прочее без коллизии копьё не останавливают
            if (state.getCollisionBoundingBox(world, hit.getBlockPos()) == Block.NULL_AABB) return;
            setPosition(hit.hitVec.x, hit.hitVec.y, hit.hitVec.z);
            motionX = motionY = motionZ = 0;
            if (world.isRemote) return;
            if (breaks()) {
                setDead();
            } else {
                stuckIn = hit.getBlockPos();
                dataManager.set(STUCK, true);
                playSpearSound(SoundEvents.ENTITY_ARROW_HIT);
            }
        } else if (!world.isRemote && hit.entityHit != null && hit.entityHit != thrower) {
            Entity target = hit.entityHit;
            rawDamage = (float) item().throwDamage() * charge;
            DamageSource source = new EntityDamageSourceIndirect("wayofodin_spear", this,
                    thrower == null ? this : thrower).setProjectile();
            boolean hurt = target.attackEntityFrom(source, rawDamage);
            if (!hurt || !breaks()) drop();
            setDead();
        }
    }

    private boolean breaks() {
        // копьё из креатива просто втыкается
        if (!canPickUp || rand.nextDouble() >= item().throwBreak()) return false;
        playSpearSound(SoundEvents.ENTITY_ITEM_BREAK);
        return true;
    }

    private void playSpearSound(SoundEvent sound) {
        world.playSound(null, posX, posY, posZ, sound, getSoundCategory(), 0.8F, 1.0F);
    }

    private void drop() {
        if (canPickUp) entityDropItem(new ItemStack(item()), 0.1F);
    }

    @Override
    public void onCollideWithPlayer(EntityPlayer player) {
        if (world.isRemote || !dataManager.get(STUCK) || isDead) return;
        if (!canPickUp) {
            if (player.capabilities.isCreativeMode) setDead();
            return;
        }
        if (player.inventory.addItemStackToInventory(new ItemStack(item()))) {
            playSpearSound(SoundEvents.ENTITY_ITEM_PICKUP);
            setDead();
        }
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setBoolean("charred", dataManager.get(CHARRED));
        tag.setBoolean("stuck", dataManager.get(STUCK));
        tag.setBoolean("pickup", canPickUp);
        tag.setFloat("charge", charge);
        tag.setLong("stuckIn", stuckIn.toLong());
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        dataManager.set(CHARRED, tag.getBoolean("charred"));
        dataManager.set(STUCK, tag.getBoolean("stuck"));
        canPickUp = tag.getBoolean("pickup");
        charge = tag.getFloat("charge");
        stuckIn = BlockPos.fromLong(tag.getLong("stuckIn"));
    }
}
