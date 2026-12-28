package it.piccone;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class Scavo {
	// Numero massimo di blocchi per vena, per evitare blocchi del gioco
	private static final int MAX_VENA = 128;
	// Evita che i blocchi rotti dalla mod avviino a loro volta un altro scavo
	private static boolean attivo = false;

	private Scavo() { }

	// Tasto sinistro: cubo 3x3x3 che avanza nella direzione dello sguardo
	public static void cubo(Level level, Player player, BlockPos pos, BlockState state, BlockEntity entity) {
		if (attivo || !(player instanceof ServerPlayer serverPlayer)) return;
		ItemStack stack = player.getMainHandItem();
		if (!stack.is(PicconeMod.PICCONE) || !stack.isCorrectToolForDrops(state)) return;

		BlockPos centro = pos.relative(Direction.orderedByNearest(player)[0]);
		List<BlockPos> blocchi = new ArrayList<>();
		for (BlockPos p : BlockPos.betweenClosed(centro.offset(-1, -1, -1), centro.offset(1, 1, 1))) {
			blocchi.add(p.immutable());
		}
		rompi(serverPlayer, blocchi);
	}

	// Tasto destro: tutti i blocchi collegati dello stesso materiale
	public static void vena(ServerPlayer player, BlockPos inizio, BlockState state) {
		String materiale = materiale(state);
		Set<BlockPos> trovati = new HashSet<>();
		List<BlockPos> ordine = new ArrayList<>();
		ArrayDeque<BlockPos> coda = new ArrayDeque<>();
		coda.add(inizio);
		trovati.add(inizio);

		while (!coda.isEmpty() && ordine.size() < MAX_VENA) {
			BlockPos pos = coda.poll();
			ordine.add(pos);
			// Controlla anche i blocchi in diagonale
			for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
				if (!trovati.contains(p) && materiale(player.level().getBlockState(p)).equals(materiale)) {
					BlockPos copia = p.immutable();
					trovati.add(copia);
					coda.add(copia);
				}
			}
		}
		rompi(player, ordine);
	}

	// Il minerale normale e quello di deepslate contano come la stessa vena
	private static String materiale(BlockState state) {
		String nome = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
		return nome.endsWith("_ore") ? nome.replace("deepslate_", "") : nome;
	}

	private static void rompi(ServerPlayer player, List<BlockPos> blocchi) {
		attivo = true;
		try {
			for (BlockPos pos : blocchi) {
				ItemStack stack = player.getMainHandItem();
				if (!stack.is(PicconeMod.PICCONE)) break; // piccone rotto
				BlockState state = player.level().getBlockState(pos);
				if (stack.isCorrectToolForDrops(state) && state.getDestroySpeed(player.level(), pos) >= 0) {
					player.gameMode.destroyBlock(pos);
				}
			}
		} finally {
			attivo = false;
		}
	}
}
