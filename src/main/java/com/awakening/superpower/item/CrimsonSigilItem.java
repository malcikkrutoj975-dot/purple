package com.awakening.superpower.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.awakening.superpower.fx.CinematicFx;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public class CrimsonSigilItem extends Item {
    public CrimsonSigilItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            Vec3d start = user.getCameraPosVec(1.0F);
            Vec3d end = start.add(user.getRotationVec(1.0F).multiply(18.0));
            BlockHitResult hit = world.raycast(new RaycastContext(start, end, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, user));
            Vec3d impact = hit.getPos();
            ServerWorld server = (ServerWorld) world;
            CinematicFx.crimsonLance(server, start, impact);
            for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, new Box(impact, impact).expand(3.2), e -> e != user && e.isAlive())) {
                target.damage(user.getDamageSources().playerAttack(user), 11.0F);
                Vec3d push = target.getPos().subtract(impact).normalize();
                target.takeKnockback(1.25, -push.x, -push.z);
            }
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.PLAYERS, 1.4F, 0.75F);
            user.getItemCooldownManager().set(this, 80);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
