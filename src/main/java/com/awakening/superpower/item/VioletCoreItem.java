package com.awakening.superpower.item;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import com.awakening.superpower.fx.CinematicFx;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class VioletCoreItem extends Item {
    public VioletCoreItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            ServerWorld server = (ServerWorld) world;
            Vec3d center = user.getPos();
            double radius = 5.5;
            CinematicFx.violetAwakening(server, center);
            server.spawnParticles(ParticleTypes.PORTAL, center.x, center.y + 1.0, center.z, 34, 1.1, 0.8, 1.1, 0.12);
            for (LivingEntity target : world.getEntitiesByClass(LivingEntity.class, new Box(center, center).expand(radius), e -> e != user && e.isAlive())) {
                Vec3d away = target.getPos().subtract(center).normalize();
                target.takeKnockback(1.65, -away.x, -away.z);
                target.damage(user.getDamageSources().playerAttack(user), 7.0F);
            }
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 1.2F, 1.25F);
            user.getItemCooldownManager().set(this, 100);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
