package com.tacticalmovement.vault;

import com.tacticalmovement.config.TacticalConfig;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * Finds a ledge the player could mantle onto.
 *
 * <p>The search is deliberately shallow: probe forward in short steps up to
 * {@code vaultReach}, take the highest solid block in that column, and accept it
 * only if the rise sits inside the configured height window and the two blocks
 * above the landing space are empty. That last check is what stops a vault from
 * posting the player into a ceiling — the common failure case in corridors.
 *
 * <p>The same code runs on the client (to decide whether to send a request) and
 * on the server (to decide whether to honour it).
 */
public final class VaultFinder {
    public record Ledge(BlockPos landing, double height) {
    }

    private VaultFinder() {
    }

    public static Ledge find(World world, PlayerEntity player) {
        TacticalConfig config = TacticalConfig.get();
        Vec3d feet = player.getPos();
        Vec3d look = Vec3d.fromPolar(0.0f, player.getYaw());
        Vec3d direction = new Vec3d(look.x, 0.0, look.z);

        if (direction.lengthSquared() < 1.0E-4) {
            return null;
        }
        direction = direction.normalize();

        int maxUp = (int) Math.ceil(config.vaultMaxHeight);

        for (double distance = 0.30; distance <= config.vaultReach; distance += 0.20) {
            BlockPos column = BlockPos.ofFloored(
                    feet.x + direction.x * distance,
                    feet.y,
                    feet.z + direction.z * distance);

            BlockPos landing = highestSolid(world, column, maxUp);
            if (landing == null) {
                continue;
            }

            double rise = landing.getY() + 1.0 - feet.y;
            if (rise < config.vaultMinHeight || rise > config.vaultMaxHeight) {
                continue;
            }
            if (!hasHeadroom(world, landing)) {
                continue;
            }
            return new Ledge(landing, rise);
        }
        return null;
    }

    private static BlockPos highestSolid(World world, BlockPos column, int maxUp) {
        for (int dy = maxUp; dy >= -1; dy--) {
            BlockPos pos = column.up(dy);
            BlockState state = world.getBlockState(pos);
            if (state.getCollisionShape(world, pos).isEmpty()) {
                continue;
            }
            return pos;
        }
        return null;
    }

    private static boolean hasHeadroom(World world, BlockPos landing) {
        return world.isAir(landing.up(1)) && world.isAir(landing.up(2));
    }
}
