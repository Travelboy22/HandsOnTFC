package dev.travelboy.handson_tfc.mixin;

import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The ticks left on the log burning in a firepit. TFC sends it to the client with the fuel slots; it jumps up exactly when TFC
 * takes a log from the front of the queue, which is how the firepit's pile tells a log taken to burn from one taken out by hand
 * when all the logs are the same wood.
 */
@Mixin(value = AbstractFirepitBlockEntity.class, remap = false)
public interface FirepitBurnAccessor {
    @Accessor("burnTicks")
    int handson_tfc$burnTicks();
}
