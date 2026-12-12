/*
 *   Arcane Additions Copyright (c)  2022, Kevin Kragenbrink <kevin@writh.net>
 *           This program comes with ABSOLUTELY NO WARRANTY; for details see <https://www.gnu.org/licenses/gpl-3.0.html>.
 *           This is free software, and you are welcome to redistribute it under certain
 *           conditions; detailed at https://www.gnu.org/licenses/gpl-3.0.html
 */

package org.sosly.arcaneadditions.networking.messages.serverbound;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;
import org.sosly.arcaneadditions.ArcaneAdditions;
import org.sosly.arcaneadditions.networking.BaseMessage;
import org.sosly.arcaneadditions.networking.messages.ServerMessageHandler;

import java.util.function.Supplier;

public class TreeStridePlayer extends BaseMessage {
    private static final int LANDING_SEARCH_HALF_WIDTH = 2;

    BlockPos pos;

    public TreeStridePlayer() {}

    public TreeStridePlayer(BlockPos pos) {
        this.pos = pos;
    }

    public static TreeStridePlayer decode(FriendlyByteBuf buf) {
        TreeStridePlayer msg = new TreeStridePlayer();
        try {
            msg.pos = buf.readBlockPos();
        } catch (IndexOutOfBoundsException | IllegalArgumentException err) {
            ArcaneAdditions.LOGGER.error("Exception while reading SendTreeStridePlayerToServer: {}", err.toString());
            return null;
        }

        msg.messageIsValid = true;
        return msg;
    }

    public static void encode(TreeStridePlayer msg, FriendlyByteBuf buf) {
        buf.writeBlockPos(msg.pos);
    }

    public static void handleTreeStridePlayer(TreeStridePlayer msg, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context ctx = contextSupplier.get();
        if (!ServerMessageHandler.validateBasics(msg, ctx)) {
            return;
        }

        ServerPlayer player = ctx.getSender();
        if (player == null) {
            return;
        }

        ctx.enqueueWork(() -> {
            Vec3 landing = findLandingPosition(player, msg.pos);
            player.teleportTo(landing.x, landing.y, landing.z);
        });
    }

    private static Vec3 findLandingPosition(ServerPlayer player, BlockPos root) {
        ServerLevel level = player.serverLevel();
        EntityDimensions standing = player.getDimensions(Pose.STANDING);
        int halfWidth = LANDING_SEARCH_HALF_WIDTH;
        Vec3 landing = Vec3.atLowerCornerOf(root);
        double closestDistance = Double.POSITIVE_INFINITY;

        for (BlockPos candidate : BlockPos.betweenClosed(root.offset(-halfWidth, -halfWidth, -halfWidth),
                root.offset(halfWidth, halfWidth, halfWidth))) {
            double distance = candidate.distSqr(root);
            if (distance >= closestDistance) {
                continue;
            }

            BlockPos footing = candidate.below();
            if (!level.getBlockState(footing).isFaceSturdy(level, footing, Direction.UP)) {
                continue;
            }

            Vec3 center = Vec3.atBottomCenterOf(candidate);
            if (!level.noCollision(player, standing.makeBoundingBox(center))) {
                continue;
            }

            closestDistance = distance;
            landing = center;
        }

        return landing;
    }
}
