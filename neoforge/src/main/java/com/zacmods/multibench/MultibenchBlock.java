package com.zacmods.multibench;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The Multibench. Right-click to use it (it opens on the station you used last).
 * Right-click it while holding a workstation block to put that workstation in.
 * Sneak-right-click with a block places the block as normal. Broken, it keeps its workstations.
 */
public class MultibenchBlock extends BaseEntityBlock {
	public static final MapCodec<MultibenchBlock> CODEC = simpleCodec(MultibenchBlock::new);

	public MultibenchBlock(Properties properties) {
		super(properties);
	}

	@Override
	protected MapCodec<? extends BaseEntityBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new MultibenchBlockEntity(pos, state);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	/**
	 * Breaking it in creative drops nothing from the loot table, so (like a shulker box) a bench with
	 * workstations in it drops itself with them inside, instead of losing them.
	 */
	@Override
	public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
		if (!level.isClientSide() && player.isCreative()
				&& level.getBlockEntity(pos) instanceof MultibenchBlockEntity bench && !bench.isEmpty()) {
			ItemStack drop = new ItemStack(MultibenchMod.ITEM.get());
			drop.applyComponents(bench.collectComponents());
			ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, drop);
			entity.setDefaultPickUpDelay();
			level.addFreshEntity(entity);
		}

		return super.playerWillDestroy(level, pos, state, player);
	}

	@Override
	public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
		if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer
				&& level.getBlockEntity(pos) instanceof MultibenchBlockEntity bench) {
			MultibenchMod.open(serverPlayer, bench, bench.lastStation(), false);
		}

		return InteractionResult.sidedSuccess(level.isClientSide());
	}

	@Override
	public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		// Only the server knows what's inside. If it's not a workstation, or that one is already in,
		// fall through to useWithoutItem and open the bench.
		if (level.isClientSide() || Station.forItem(stack) == null
				|| !(level.getBlockEntity(pos) instanceof MultibenchBlockEntity bench)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		if (!bench.tryInstall(stack)) {
			return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
		}

		stack.consume(1, player);
		level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.0F);
		return ItemInteractionResult.SUCCESS;
	}

	/** Lists the workstations inside, like a shulker box. (Minecraft does this by itself from 1.21.5.) */
	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
		super.appendHoverText(stack, context, tooltip, flag);
		int shown = 0;
		int total = 0;

		for (ItemStack inside : stack.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).nonEmptyItems()) {
			total++;

			if (shown < 5) {
				shown++;
				tooltip.add(Component.translatable("container.shulkerBox.itemCount", inside.getHoverName(), inside.getCount()));
			}
		}

		if (total > shown) {
			tooltip.add(Component.translatable("container.shulkerBox.more", total - shown).withStyle(ChatFormatting.ITALIC));
		}
	}
}
