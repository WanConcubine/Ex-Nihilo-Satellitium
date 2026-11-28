package com.kaifengcrt.exnihilosatellitium.common.machine.compressor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.Containers;
import org.jetbrains.annotations.Nullable;

/**
 * One block class for the three compressors; the power tier is fixed at
 * registration and drives the block entity (slots, ticks, upgrades).
 *
 * <p>Contents are dropped when the block is broken, in creative too, matching
 * the M10 machines.</p>
 */
public class CompressorBlock extends BaseEntityBlock {

    private static final VoxelShape SHAPE = Block.box(1.0D, 0.0D, 1.0D, 15.0D, 14.0D, 15.0D);

    private final CompressorPower power;

    public CompressorBlock(final Properties properties, final CompressorPower power) {
        super(properties);
        this.power = power;
    }

    public CompressorPower power() {
        return this.power;
    }

    public static CompressorPower powerOf(final BlockState state) {
        return state.getBlock() instanceof CompressorBlock compressor
                ? compressor.power() : CompressorPower.SOLAR;
    }

    @Override
    public RenderShape getRenderShape(final BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(final BlockState state, final BlockGetter level,
                                  final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(final BlockState state, final BlockGetter level,
                                           final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(final BlockPos pos, final BlockState state) {
        return new CompressorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(final Level level,
                                                                  final BlockState state,
                                                                  final BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (lvl, pos, blockState, entity) -> {
            if (entity instanceof CompressorBlockEntity compressor) {
                compressor.serverTick();
            }
        };
    }

    @Nullable
    @Override
    public MenuProvider getMenuProvider(final BlockState state, final Level level,
                                           final BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MenuProvider provider ? provider : null;
    }

    @Override
    public InteractionResult use(final BlockState state, final Level level, final BlockPos pos,
                                 final Player player, final InteractionHand hand,
                                 final BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        final MenuProvider provider = this.getMenuProvider(state, level, pos);
        if (provider != null && player instanceof ServerPlayer serverPlayer) {
            net.minecraftforge.network.NetworkHooks.openScreen(serverPlayer, provider,
                    buffer -> buffer.writeBlockPos(pos));
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos,
                            final RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof CompressorBlockEntity compressor)
                || !compressor.isActive()) {
            return;
        }
        final double x = pos.getX() + 0.5D;
        final double y = pos.getY() + 0.6D;
        final double z = pos.getZ() + 0.5D;
        switch (this.power) {
            case FUEL -> {
                if (random.nextFloat() < 0.25F) {
                    level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.03D, 0.0D);
                }
                if (random.nextFloat() < 0.15F) {
                    level.addParticle(ParticleTypes.FLAME, x, y - 0.2D, z, 0.0D, 0.01D, 0.0D);
                }
            }
            case ELECTRIC -> {
                if (random.nextFloat() < 0.25F) {
                    level.addParticle(ParticleTypes.ELECTRIC_SPARK, x, y, z,
                            (random.nextDouble() - 0.5D) * 0.1D, 0.02D,
                            (random.nextDouble() - 0.5D) * 0.1D);
                }
            }
            case SOLAR -> {
                if (random.nextFloat() < 0.1F) {
                    level.addParticle(ParticleTypes.END_ROD, x, y + 0.2D, z, 0.0D, 0.01D, 0.0D);
                }
            }
        }
    }

    @Override
    public void playerWillDestroy(final Level level, final BlockPos pos, final BlockState state,
                                  final Player player) {
        if (!level.isClientSide
                && level.getBlockEntity(pos) instanceof CompressorBlockEntity compressor) {
            Containers.dropContents(level, pos, compressor.getInventory());
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}
