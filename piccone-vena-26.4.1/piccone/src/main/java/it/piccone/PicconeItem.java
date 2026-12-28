package it.piccone;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;

public class PicconeItem extends Item {
	public PicconeItem(Item.Properties properties) {
		super(properties);
	}

	// Tasto destro: scava la vena
	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockState state = context.getLevel().getBlockState(context.getClickedPos());
		if (context.getPlayer() == null
				|| context.getPlayer().isShiftKeyDown()
				|| context.getHand() != InteractionHand.MAIN_HAND
				|| !context.getItemInHand().isCorrectToolForDrops(state)) {
			return InteractionResult.PASS;
		}
		if (context.getPlayer() instanceof ServerPlayer player) {
			Scavo.vena(player, context.getClickedPos(), state);
		}
		return InteractionResult.SUCCESS;
	}
}
