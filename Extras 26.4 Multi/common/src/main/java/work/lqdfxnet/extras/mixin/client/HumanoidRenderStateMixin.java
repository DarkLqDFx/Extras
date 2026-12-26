package work.lqdfxnet.extras.mixin.client;

import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import work.lqdfxnet.extras.client.BackpackLayer;

/** Room for the worn backpack in what the renderer remembers about a humanoid. */
@Mixin(HumanoidRenderState.class)
public class HumanoidRenderStateMixin implements BackpackLayer.Wearer {

    @Unique
    private final ItemStackRenderState lqdfxsextras$backpack = new ItemStackRenderState();

    @Override
    public ItemStackRenderState lqdfxsextras$getBackpack() {
        return this.lqdfxsextras$backpack;
    }
}
