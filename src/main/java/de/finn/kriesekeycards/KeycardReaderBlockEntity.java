package de.finn.kriesekeycards;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class KeycardReaderBlockEntity extends OwnedBlockEntity {
    /** 0 = Stufen-Modus aus; 1-5 = jede Karte ab dieser Stufe oeffnet. */
    private int minLevel = 0;
    /** Einzeln angelernte Karten (oeffnen unabhaengig von der Stufe). */
    private final List<UUID> cards = new ArrayList<>();

    public KeycardReaderBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.READER_BE, pos, state);
    }

    public int minLevel() {
        return minLevel;
    }

    public int cardCount() {
        return cards.size();
    }

    public boolean isConfigured() {
        return minLevel > 0 || !cards.isEmpty();
    }

    public int cycleMinLevel() {
        minLevel = (minLevel + 1) % (KeycardItem.MAX_LEVEL + 1);
        setChanged();
        return minLevel;
    }

    /** Lernt die Karte an bzw. vergisst sie wieder. @return true = jetzt angelernt */
    public boolean toggleCard(UUID id) {
        boolean learned;
        if (cards.remove(id)) {
            learned = false;
        } else {
            cards.add(id);
            learned = true;
        }
        setChanged();
        return learned;
    }

    public boolean accepts(UUID cardId, int cardLevel) {
        return (minLevel > 0 && cardLevel >= minLevel) || cards.contains(cardId);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("min_level", minLevel);
        output.store("cards", UUIDUtil.CODEC.listOf(), List.copyOf(cards));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        minLevel = Math.clamp(input.getIntOr("min_level", 0), 0, KeycardItem.MAX_LEVEL);
        cards.clear();
        cards.addAll(input.read("cards", UUIDUtil.CODEC.listOf()).orElse(List.of()));
    }
}
