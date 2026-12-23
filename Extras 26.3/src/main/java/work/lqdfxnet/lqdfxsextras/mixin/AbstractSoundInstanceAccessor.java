package work.lqdfxnet.lqdfxsextras.mixin;

import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

// Lets the minecart sound mixins read/write the (protected, inherited) volume field.
@Mixin(AbstractSoundInstance.class)
public interface AbstractSoundInstanceAccessor {
    @Accessor("volume")
    float lqdfxsextras$getVolume();

    @Accessor("volume")
    void lqdfxsextras$setVolume(float volume);
}
