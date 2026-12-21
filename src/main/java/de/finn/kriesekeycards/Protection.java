package de.finn.kriesekeycards;

import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Fremde Spieler koennen Reader und Sicherheitstueren nicht abbauen. */
public final class Protection {
    private Protection() {}

    public static void init() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
            OwnedBlockEntity owned = findOwned(level, pos, state);
            if (owned == null || owned.isOwner(player) || isAdmin(player)) return true;
            player.sendOverlayMessage(Component.literal("Das gehoert " + owned.ownerName() + " - du kannst es nicht abbauen.")
                    .withStyle(ChatFormatting.RED));
            return false;
        });
    }

    private static OwnedBlockEntity findOwned(Level level, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof SecurityDoorBlock) {
            return level.getBlockEntity(SecurityDoorBlock.lowerPos(state, pos)) instanceof OwnedBlockEntity be ? be : null;
        }
        if (state.getBlock() instanceof KeycardReaderBlock) {
            return level.getBlockEntity(pos) instanceof OwnedBlockEntity be ? be : null;
        }
        return null;
    }

    public static boolean canManage(Player player, OwnedBlockEntity be) {
        return be.isOwner(player) || isAdmin(player);
    }

    public static boolean isAdmin(Player player) {
        return KeycardConfig.get().adminsBypass
                && player instanceof ServerPlayer sp
                && Commands.hasPermission(Commands.LEVEL_GAMEMASTERS).test(sp.createCommandSourceStack());
    }
}
