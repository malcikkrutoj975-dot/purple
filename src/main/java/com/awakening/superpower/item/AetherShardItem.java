package com.awakening.superpower.item;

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
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class AetherShardItem extends Item {
    public AetherShardItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            Vec3d look = user.getRotationVec(1.0F).normalize();
            Vec3d from = user.getPos();
            user.addVelocity(look.x * 1.65, Math.max(0.35, look.y * 1.1 + 0.25), look.z * 1.65);
            user.velocityModified = true;
            ServerWorld server = (ServerWorld) world;
            Vec3d to = from.add(look.multiply(2.8)).add(0, 0.35, 0);
            CinematicFx.aetherDash(server, from, to);
            server.spawnParticles(ParticleTypes.FIREWORK, from.x, from.y + 0.7, from.z, 14, 0.25, 0.35, 0.25, 0.08);
            world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT, SoundCategory.PLAYERS, 0.9F, 1.4F);
            user.getItemCooldownManager().set(this, 45);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
