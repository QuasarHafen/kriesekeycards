package de.finn.kriesekeycards;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.UUID;

/**
 * Wand-Panel, das Keycards liest.
 * - Rechtsklick mit Karte: pruefen und Sicherheitstueren in der Naehe oeffnen
 * - Schleichen + Rechtsklick mit Karte (Besitzer): Karte anlernen / vergessen
 * - Schleichen + Rechtsklick mit leerer Hand (Besitzer): Mindeststufe durchschalten (Aus, 1-5)
 * - Rechtsklick mit leerer Hand: Infos anzeigen
 */
public class KeycardReaderBlock extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<ReaderStatus> STATUS = EnumProperty.create("status", ReaderStatus.class);

    private static final VoxelShape SHAPE_NORTH = Block.box(4, 2, 14, 12, 14, 16);
    private static final VoxelShape SHAPE_SOUTH = Block.box(4, 2, 0, 12, 14, 2);
    private static final VoxelShape SHAPE_WEST = Block.box(14, 2, 4, 16, 14, 12);
    private static final VoxelShape SHAPE_EAST = Block.box(0, 2, 4, 2, 14, 12);

    public KeycardReaderBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(STATUS, ReaderStatus.IDLE));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, STATUS);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        Direction facing = face.getAxis().isHorizontal() ? face : context.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(FACING, facing);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case SOUTH -> SHAPE_SOUTH;
            case WEST -> SHAPE_WEST;
            case EAST -> SHAPE_EAST;
            default -> SHAPE_NORTH;
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (placer instanceof Player player && level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity reader) {
            reader.setOwner(player);
        }
    }

    // ---------- Benutzung ----------

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(stack.getItem() instanceof KeycardItem card)) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity reader)) return InteractionResult.PASS;

        UUID cardId = KeycardItem.getOrCreateId(stack);

        if (reader.accepts(cardId, card.level())) {
            int opened = openDoors(server, pos, reader, player);
            setStatus(server, pos, state, ReaderStatus.GRANTED);
            sound(server, pos, SoundEvents.NOTE_BLOCK_CHIME.value(), 1.4f);
            msg(player, Component.literal(opened > 0 ? "Zugang gewaehrt" : "Zugang gewaehrt - keine Sicherheitstuer in Reichweite")
                    .withStyle(ChatFormatting.GREEN));
        } else {
            setStatus(server, pos, state, ReaderStatus.DENIED);
            sound(server, pos, SoundEvents.NOTE_BLOCK_BASS.value(), 0.6f);
            msg(player, Component.literal(reader.isConfigured() ? "Zugang verweigert" : "Reader ist noch nicht eingerichtet")
                    .withStyle(ChatFormatting.RED));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level instanceof ServerLevel server)) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity reader)) return InteractionResult.PASS;

        player.sendSystemMessage(Component.literal("Keycard-Reader von " + reader.ownerName()).withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(Component.literal(" Mindeststufe: " + (reader.minLevel() == 0 ? "aus" : reader.minLevel())
                + "  |  Angelernte Karten: " + reader.cardCount()).withStyle(ChatFormatting.GRAY));
        if (Protection.canManage(player, reader)) {
            player.sendSystemMessage(Component.literal(" Schleichen + Rechtsklick: Stufe aendern  |  Schleichen + Karte: anlernen/vergessen")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
        return InteractionResult.SUCCESS;
    }

    /**
     * Schleichen + Rechtsklick. Wird ueber UseBlockCallback aufgerufen, weil Vanilla beim Schleichen
     * mit Item in der Hand die Block-Interaktion ueberspringt.
     */
    public static InteractionResult onSneakUse(ServerLevel level, BlockPos pos, Player player, ItemStack stack) {
        if (!(level.getBlockEntity(pos) instanceof KeycardReaderBlockEntity reader)) return InteractionResult.PASS;
        boolean isCard = stack.getItem() instanceof KeycardItem;
        if (!isCard && !stack.isEmpty()) return InteractionResult.PASS; // z. B. Bloecke normal platzieren

        if (!Protection.canManage(player, reader)) {
            msg(player, Component.literal("Nur " + reader.ownerName() + " kann diesen Reader einstellen.").withStyle(ChatFormatting.RED));
            return InteractionResult.SUCCESS;
        }

        if (isCard) {
            UUID cardId = KeycardItem.getOrCreateId(stack);
            boolean learned = reader.toggleCard(cardId);
            msg(player, Component.literal((learned ? "Karte " + KeycardItem.shortId(cardId) + " angelernt"
                            : "Karte " + KeycardItem.shortId(cardId) + " vergessen") + " (" + reader.cardCount() + " Karten)")
                    .withStyle(learned ? ChatFormatting.GREEN : ChatFormatting.YELLOW));
            sound(level, pos, SoundEvents.NOTE_BLOCK_PLING.value(), learned ? 1.6f : 0.8f);
        } else {
            int min = reader.cycleMinLevel();
            msg(player, Component.literal(min == 0
                    ? "Stufen-Modus aus - nur angelernte Karten oeffnen"
                    : "Mindeststufe: " + min + " - jede Karte ab Stufe " + min + " oeffnet").withStyle(ChatFormatting.AQUA));
            sound(level, pos, SoundEvents.NOTE_BLOCK_HAT.value(), 1.0f + min * 0.15f);
        }
        return InteractionResult.SUCCESS;
    }

    /** Oeffnet alle Sicherheitstueren desselben Besitzers im Umkreis. */
    private static int openDoors(ServerLevel level, BlockPos center, KeycardReaderBlockEntity reader, Player player) {
        int r = KeycardConfig.get().readerRange;
        int opened = 0;
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            BlockState s = level.getBlockState(p);
            if (!(s.getBlock() instanceof SecurityDoorBlock door) || s.getValue(SecurityDoorBlock.HALF) != DoubleBlockHalf.LOWER) continue;
            BlockPos doorPos = p.immutable();
            if (level.getBlockEntity(doorPos) instanceof SecurityDoorBlockEntity be
                    && be.owner() != null && reader.owner() != null && !be.owner().equals(reader.owner())) {
                continue; // fremde Tuer: dieser Reader darf sie nicht oeffnen
            }
            door.openTimed(level, doorPos, s, player);
            opened++;
        }
        return opened;
    }

    private void setStatus(ServerLevel level, BlockPos pos, BlockState state, ReaderStatus status) {
        level.setBlock(pos, state.setValue(STATUS, status), Block.UPDATE_ALL);
        level.scheduleTick(pos, this, 20);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(STATUS) != ReaderStatus.IDLE) {
            level.setBlock(pos, state.setValue(STATUS, ReaderStatus.IDLE), Block.UPDATE_ALL);
        }
    }

    private static void msg(Player player, Component text) {
        player.sendOverlayMessage(text);
    }

    private static void sound(ServerLevel level, BlockPos pos, SoundEvent sound, float pitch) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8f, pitch);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KeycardReaderBlockEntity(pos, state);
    }
}
