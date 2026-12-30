package no.schemplace;

import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.world.SchematicWorldHandler;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import no.schemplace.mixin.BlockItemInvoker;

public final class Placer {
    private static final Set<String> ORIENTATION = Set.of(
            "facing", "axis", "half", "type", "rotation", "face", "attachment",
            "hinge", "orientation", "hanging", "vertical_direction");
    private static final float[] PITCHES = {0f, 89.9f, -89.9f};
    private static final double[][] OFFSETS = {{0.5, 0.5}, {0.2, 0.2}, {0.8, 0.8}, {0.2, 0.8}, {0.8, 0.2}};

    private record Solution(BlockHitResult hit, float yaw, float pitch) {}

    /** true = vanilla-klikket skal stoppes. */
    public static boolean handleUse(Minecraft mc) {
        LocalPlayer player = mc.player;
        Level schematic = SchematicWorldHandler.getSchematicWorld();
        if (!SchemPlace.easyPlace || player == null || mc.level == null
                || mc.gameMode == null || schematic == null) return false;

        BlockPos pos = findTarget(mc, schematic);
        if (pos == null) return false;
        BlockState wanted = schematic.getBlockState(pos);

        boolean holdsBlock = false;
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof BlockItem item)) continue;
            holdsBlock = true;
            Solution s = solve(player, hand, stack, item, pos, wanted);
            if (s != null) {
                place(mc, player, hand, s);
                return true;
            }
        }
        if (holdsBlock) {
            player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                    "Trenger: " + wanted.getBlock().getName().getString()), true);
        }
        return holdsBlock; // hindrer feilplassering
    }

    private static BlockPos findTarget(Minecraft mc, Level schematic) {
        LocalPlayer player = mc.player;
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getViewVector(1.0f);
        double max = player.blockInteractionRange();
        // Ikke se forbi en ekte blokk (kister, knapper osv. virker som før)
        if (mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS) {
            max = Math.min(max, mc.hitResult.getLocation().distanceTo(eye) + 0.01);
        }
        BlockPos last = null;
        for (double d = 0; d <= max; d += 0.05) {
            BlockPos pos = BlockPos.containing(eye.add(look.scale(d)));
            if (pos.equals(last)) continue;
            last = pos;
            BlockState wanted = schematic.getBlockState(pos);
            if (wanted.isAir() || !DataManager.getRenderLayerRange().isPositionWithinRange(pos)) continue;
            BlockState current = mc.level.getBlockState(pos);
            boolean halfDoubleSlab = current.is(wanted.getBlock())
                    && "double".equals(value(wanted, "type"))
                    && !"double".equals(value(current, "type"));
            if (current.canBeReplaced() || halfDoubleSlab) return pos;
        }
        return null;
    }

    /** Prøver rotasjoner og klikkpunkter til Minecraft selv gir riktig blockstate. */
    private static Solution solve(LocalPlayer player, InteractionHand hand, ItemStack stack,
                                  BlockItem item, BlockPos pos, BlockState wanted) {
        float oldYaw = player.getYRot(), oldPitch = player.getXRot();
        try {
            for (int i = 0; i < 16; i++) {
                float yaw = oldYaw + i * 22.5f;
                if (i > 0) yaw = Math.round(yaw / 22.5f) * 22.5f;
                for (float pitch : i == 0 ? new float[]{oldPitch, 0f, 89.9f, -89.9f} : PITCHES) {
                    player.setYRot(yaw);
                    player.setXRot(pitch);
                    for (Direction face : Direction.values()) {
                        for (double y : new double[]{0.25, 0.75}) {
                            for (double[] o : OFFSETS) {
                                Vec3 point = new Vec3(pos.getX() + o[0], pos.getY() + y, pos.getZ() + o[1]);
                                BlockHitResult hit = new BlockHitResult(point, face, pos, false);
                                BlockPlaceContext ctx = new BlockPlaceContext(player, hand, stack, hit);
                                if (!ctx.canPlace()) continue;
                                BlockState result = ((BlockItemInvoker) item).schemplace$getPlacementState(ctx);
                                if (result != null && matches(wanted, result)) {
                                    return new Solution(hit, yaw, pitch);
                                }
                            }
                        }
                    }
                }
            }
            return null;
        } finally {
            player.setYRot(oldYaw);
            player.setXRot(oldPitch);
        }
    }

    private static boolean matches(BlockState wanted, BlockState result) {
        if (!result.is(wanted.getBlock())) return false;
        boolean wantsDouble = "double".equals(value(wanted, "type"));
        for (Property<?> p : wanted.getProperties()) {
            String name = p.getName();
            boolean relevant = ORIENTATION.contains(name)
                    || (name.equals("shape") && wanted.getBlock() instanceof BaseRailBlock);
            if (!relevant || !result.hasProperty(p)) continue;
            // Dobbel slab tar to klikk, kistetype avgjøres av naboen
            if (name.equals("type") && (wantsDouble || wanted.getBlock() instanceof ChestBlock)) continue;
            if (!wanted.getValue(p).equals(result.getValue(p))) return false;
        }
        return true;
    }

    private static String value(BlockState state, String name) {
        for (Property<?> p : state.getProperties()) {
            if (p.getName().equals(name)) return state.getValue(p).toString().toLowerCase();
        }
        return null;
    }

    private static void place(Minecraft mc, LocalPlayer player, InteractionHand hand, Solution s) {
        float oldYaw = player.getYRot(), oldPitch = player.getXRot();
        sendRotation(player, s.yaw, s.pitch);
        player.setYRot(s.yaw);
        player.setXRot(s.pitch);
        if (mc.gameMode.useItemOn(player, hand, s.hit).consumesAction()) player.swing(hand);
        player.setYRot(oldYaw);
        player.setXRot(oldPitch);
        sendRotation(player, oldYaw, oldPitch);
    }

    private static void sendRotation(LocalPlayer player, float yaw, float pitch) {
        player.connection.send(new ServerboundMovePlayerPacket.Rot(
                yaw, pitch, player.onGround(), player.horizontalCollision));
    }
}
