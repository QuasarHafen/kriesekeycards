package de.finn.kriesekeycards;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KrieseKeycards implements ModInitializer {
    public static final String MOD_ID = "kriesekeycards";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        KeycardConfig.load();
        ModComponents.init();
        ModBlocks.init();
        ModItems.init();
        Protection.init();
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (hand != InteractionHand.MAIN_HAND || !player.isShiftKeyDown() || player.isSpectator()) return InteractionResult.PASS;
            if (!(level.getBlockState(hit.getBlockPos()).getBlock() instanceof KeycardReaderBlock)) return InteractionResult.PASS;
            ItemStack stack = player.getItemInHand(hand);
            if (!stack.isEmpty() && !(stack.getItem() instanceof KeycardItem)) return InteractionResult.PASS;
            if (level instanceof ServerLevel server) {
                return KeycardReaderBlock.onSneakUse(server, hit.getBlockPos(), player, stack);
            }
            return InteractionResult.SUCCESS;
        });
        LOGGER.info("Kriese Keycards geladen (Reader-Reichweite {}, Auto-Schliessen nach {} Ticks)",
                KeycardConfig.get().readerRange, KeycardConfig.get().autoCloseTicks);
    }
}
