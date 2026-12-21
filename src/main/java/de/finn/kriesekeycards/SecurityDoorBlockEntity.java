package de.finn.kriesekeycards;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Sitzt nur in der unteren Haelfte der Sicherheitstuer. */
public class SecurityDoorBlockEntity extends OwnedBlockEntity {
    public SecurityDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DOOR_BE, pos, state);
    }
}
