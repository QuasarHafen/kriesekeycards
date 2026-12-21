package de.finn.kriesekeycards;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.UUID;
import java.util.function.Consumer;

public class KeycardItem extends Item {
    public static final int MAX_LEVEL = 5;
    private static final ChatFormatting[] COLORS = {
            ChatFormatting.GREEN, ChatFormatting.AQUA, ChatFormatting.YELLOW, ChatFormatting.GOLD, ChatFormatting.RED
    };

    private final int level;

    public KeycardItem(int level, Properties properties) {
        super(properties);
        this.level = level;
    }

    public int level() {
        return level;
    }

    /** Liefert die ID der Karte und vergibt eine neue, falls sie noch keine hat. */
    public static UUID getOrCreateId(ItemStack stack) {
        UUID id = stack.get(ModComponents.CARD_ID);
        if (id == null) {
            id = UUID.randomUUID();
            stack.set(ModComponents.CARD_ID, id);
        }
        return id;
    }

    public static String shortId(UUID id) {
        return id.toString().substring(0, 8).toUpperCase();
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        // Frisch gecraftete Karten bekommen ihre ID, sobald sie im Inventar liegen
        if (!stack.has(ModComponents.CARD_ID)) getOrCreateId(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.kriesekeycards.level", level)
                .withStyle(COLORS[level - 1]));
        UUID id = stack.get(ModComponents.CARD_ID);
        if (id != null) {
            tooltip.accept(Component.translatable("tooltip.kriesekeycards.id", shortId(id))
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
