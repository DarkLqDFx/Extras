package work.lqdfxnet.extras.block.backpack;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.NonNull;
import work.lqdfxnet.extras.item.backpack.BackpackType;
import work.lqdfxnet.extras.item.backpack.EnderPackContainer;
import work.lqdfxnet.extras.menu.custom.BackpackMenu;

/** A placed Ender Pack. It opens the ender chest of whoever uses it, so it holds nothing itself and hoppers ignore it. */
public class EnderPackBlock extends AbstractBackpackBlock {

    public EnderPackBlock(Properties properties) {
        super(BackpackType.ENDER, properties);
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            EnderPackContainer.open(player, this.getName(), BackpackMenu.NO_LOCKED_SLOT,
                    () -> level.getBlockState(pos).is(this) && player.isWithinBlockInteractionRange(pos, Container.DEFAULT_DISTANCE_BUFFER));
        }
        return InteractionResult.SUCCESS;
    }

    // The same particles as an ender chest
    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        for (int i = 0; i < 2; i++) {
            int sideX = random.nextInt(2) * 2 - 1;
            int sideZ = random.nextInt(2) * 2 - 1;
            level.addParticle(ParticleTypes.PORTAL,
                    pos.getX() + 0.5 + 0.25 * sideX, pos.getY() + random.nextFloat(), pos.getZ() + 0.5 + 0.25 * sideZ,
                    random.nextFloat() * sideX, (random.nextFloat() - 0.5) * 0.125, random.nextFloat() * sideZ);
        }
    }
}
