package de.finn.kriesekeycards;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.redstone.Orientation;

/**
 * Tuer, die sich weder per Hand noch per Redstone oeffnen laesst - nur ueber einen Keycard-Reader.
 * Schliesst nach kurzer Zeit automatisch wieder.
 */
public class SecurityDoorBlock extends DoorBlock implements EntityBlock {
    public static final MapCodec<SecurityDoorBlock> CODEC = simpleCodec(SecurityDoorBlock::new);

    public SecurityDoorBlock(Properties properties) {
        // IRON: nicht per Hand und nicht per Windladung zu oeffnen
        super(BlockSetType.IRON, properties);
    }

    @Override
    public MapCodec<? extends DoorBlock> codec() {
        return CODEC;
    }

    public static BlockPos lowerPos(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    /** Oeffnet die Tuer (pos = untere Haelfte) und plant das automatische Schliessen. */
    public void openTimed(ServerLevel level, BlockPos pos, BlockState state, Entity by) {
        setOpen(by, level, state, pos, true);
        level.scheduleTick(pos, this, KeycardConfig.get().autoCloseTicks);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(OPEN)) {
            setOpen(null, level, state, pos, false);
        }
    }

    // ---------- Kein Redstone ----------

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor,
                                   Orientation orientation, boolean movedByPiston) {
        // absichtlich leer: Redstone (Knoepfe, Hebel, Druckplatten) wird ignoriert
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(OPEN, false).setValue(POWERED, false);
    }

    // ---------- Schutz ----------

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        // Die untere Haelfte haelt auch ohne Boden - sonst koennte man sie durch Abbauen des Bodens zerstoeren
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) return true;
        return super.canSurvive(state, level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof SecurityDoorBlockEntity door) {
            door.setOwner(player);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new SecurityDoorBlockEntity(pos, state) : null;
    }
}
