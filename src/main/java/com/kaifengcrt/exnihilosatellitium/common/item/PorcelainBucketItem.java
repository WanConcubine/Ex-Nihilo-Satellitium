package com.kaifengcrt.exnihilosatellitium.common.item;

import com.kaifengcrt.exnihilosatellitium.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;

/**
 * Porcelain bucket (瓷桶, M6): one universal 1000 mB container that accepts any
 * fluid, matching Ex Nihilo Omnia's porcelain bucket rather than a barrel block.
 *
 * <p>The contents live in the {@code exnihilosatellitium:fluid_contents} data
 * component and the block capability ({@link PorcelainBucketFluidHandler}) lets
 * buckets, barrels and pipes fill or drain it. Right-clicking a fluid source
 * scoops 1000 mB while the bucket is empty; a full bucket pours its source back
 * into the world like a vanilla bucket. A partial bucket cannot place a source
 * block and has to be drained into a container instead.</p>
 */
public class PorcelainBucketItem extends Item {

    public static final int CAPACITY = 1000;

    public PorcelainBucketItem(final Properties properties) {
        super(properties);
    }

    /** Stored payload, or null when empty. */
    public static ModDataComponents.FluidContents contents(final ItemStack stack) {
        return stack.get(ModDataComponents.FLUID_CONTENTS.get());
    }

    public static FluidStack fluidOf(final ItemStack stack) {
        final ModDataComponents.FluidContents contents = contents(stack);
        if (contents == null || contents.isEmpty()) {
            return FluidStack.EMPTY;
        }
        final Fluid fluid = BuiltInRegistries.FLUID.getOptional(contents.fluid()).orElse(null);
        return fluid == null || fluid == Fluids.EMPTY
                ? FluidStack.EMPTY
                : new FluidStack(fluid, contents.amount());
    }

    public static void setContents(final ItemStack stack, final FluidStack fluid) {
        if (fluid.isEmpty()) {
            stack.remove(ModDataComponents.FLUID_CONTENTS.get());
        } else {
            stack.set(ModDataComponents.FLUID_CONTENTS.get(),
                    new ModDataComponents.FluidContents(
                            BuiltInRegistries.FLUID.getKey(fluid.getFluid()), fluid.getAmount()));
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(final Level level, final Player player,
                                                  final InteractionHand hand) {
        final ItemStack stack = player.getItemInHand(hand);
        final FluidStack contents = fluidOf(stack);
        if (!contents.isEmpty()) {
            return emptyIntoWorld(level, player, hand, stack, contents);
        }
        final BlockHitResult hit = BucketItem.getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        final BlockPos pos = hit.getBlockPos();
        final Direction direction = hit.getDirection();
        final BlockPos adjacent = pos.relative(direction);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(adjacent, direction, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        final BlockState blockState = level.getBlockState(pos);
        final FluidState state = blockState.getFluidState();
        if (state.isEmpty() || !state.isSource()) {
            return InteractionResultHolder.fail(stack);
        }
        final Fluid fluid = state.getType();
        if (fluid == Fluids.EMPTY || !(blockState.getBlock() instanceof BucketPickup pickup)) {
            return InteractionResultHolder.fail(stack);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        final ItemStack picked = pickup.pickupBlock(player, level, pos, blockState);
        if (picked.isEmpty() && blockState.equals(level.getBlockState(pos))) {
            return InteractionResultHolder.fail(stack);
        }
        setContents(stack, new FluidStack(fluid, CAPACITY));
        level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
        level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
        return InteractionResultHolder.success(stack);
    }

    /**
     * Pours the bucket out. A source block needs a whole bucket, so only a full
     * 1000 mB can be placed; a partial bucket is left alone for the targeted
     * block's own fluid handler (our barrels / crucibles, other mods' tanks).
     * Placement mirrors vanilla BucketItem: a block that can take this fluid
     * (cauldron, waterlogged block) is the target, otherwise the adjacent block;
     * if the first target refuses it, the adjacent block is tried once more.
     */
    private static InteractionResultHolder<ItemStack> emptyIntoWorld(final Level level, final Player player,
                                                                     final InteractionHand hand, final ItemStack stack,
                                                                     final FluidStack contents) {
        if (contents.getAmount() < CAPACITY) {
            return InteractionResultHolder.pass(stack);
        }
        final BlockHitResult hit = BucketItem.getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        final BlockPos pos = hit.getBlockPos();
        final Direction direction = hit.getDirection();
        final BlockPos adjacent = pos.relative(direction);
        if (!level.mayInteract(player, pos) || !player.mayUseItemAt(adjacent, direction, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        final BlockState state = level.getBlockState(pos);
        final BlockPos target = canBlockContainFluid(player, level, pos, state, contents) ? pos : adjacent;
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        boolean placed = FluidUtil.tryPlaceFluid(player, level, hand, target, stack, contents).isSuccess();
        if (!placed && !target.equals(adjacent)) {
            placed = FluidUtil.tryPlaceFluid(player, level, hand, adjacent, stack, contents).isSuccess();
        }
        if (!placed) {
            return InteractionResultHolder.fail(stack);
        }
        if (!player.hasInfiniteMaterials()) {
            setContents(stack, FluidStack.EMPTY);
        }
        return InteractionResultHolder.success(player.getItemInHand(hand));
    }

    private static boolean canBlockContainFluid(final Player player, final Level level, final BlockPos pos,
                                                final BlockState state, final FluidStack contents) {
        return state.getBlock() instanceof LiquidBlockContainer container
                && container.canPlaceLiquid(player, level, pos, state, contents.getFluid());
    }

    @Override
    public void appendHoverText(final ItemStack stack, final TooltipContext context,
                                final List<Component> tooltip, final TooltipFlag flag) {
        final FluidStack fluid = fluidOf(stack);
        if (!fluid.isEmpty()) {
            tooltip.add(Component.translatable("item.exnihilosatellitium.porcelain_bucket.contents",
                    fluid.getHoverName(), fluid.getAmount()).withStyle(ChatFormatting.GRAY));
        }
    }
}
