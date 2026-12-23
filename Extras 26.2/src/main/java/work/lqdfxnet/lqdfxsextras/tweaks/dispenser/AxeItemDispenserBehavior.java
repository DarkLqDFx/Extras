package work.lqdfxnet.lqdfxsextras.tweaks.dispenser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.dispenser.OptionalDispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

import static net.neoforged.neoforge.common.DataMapHooks.INVERSE_OXIDIZABLES_DATAMAP;
import static net.neoforged.neoforge.common.DataMapHooks.INVERSE_WAXABLES_DATAMAP;

public class AxeItemDispenserBehavior {

    public static void register() {
        DispenseItemBehavior behavior = new AxeBehavior();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof AxeItem) {
                DispenserBlock.registerBehavior(item, behavior);
            }
        }
    }

    private static class AxeBehavior extends OptionalDispenseItemBehavior {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            ServerLevel level = source.level();
            BlockPos pos = source.pos().relative(source.state().getValue(DispenserBlock.FACING));
            BlockState target = level.getBlockState(pos);

            BlockState result = AxeItem.getAxeStrippingState(target);
            if (result != null) {
                level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            } else if ((result = getScraped(target)) != null) {
                level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.levelEvent(LevelEvent.PARTICLES_SCRAPE, pos, 0);
            } else if ((result = getWaxedOff(target)) != null) {
                level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                level.levelEvent(LevelEvent.PARTICLES_WAX_OFF, pos, 0);
            }

            setSuccess(result != null);
            if (result != null) {
                level.setBlock(pos, result, Block.UPDATE_ALL_IMMEDIATE);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(result));
                stack.hurtAndBreak(1, level, null, item -> {});
            }
            return stack;
        }

        private static @Nullable BlockState getWaxedOff(BlockState state) {
            Block unwaxed = INVERSE_WAXABLES_DATAMAP.get(state.getBlock());
            return unwaxed != null ? unwaxed.withPropertiesOf(state) : null;
        }

        private static @Nullable BlockState getScraped(BlockState state) {
            Block prev = INVERSE_OXIDIZABLES_DATAMAP.get(state.getBlock());
            return prev != null ? prev.withPropertiesOf(state) : null;
        }

    }

}