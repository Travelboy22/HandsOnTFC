package dev.travelboy.handson_tfc.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.dries007.tfc.common.blockentities.QuernBlockEntity;

@Mixin(value = QuernBlockEntity.class, remap = false)
public interface QuernBlockEntityAccessor {
    @Accessor("recipeTimer")
    void handson_tfc$setRecipeTimer(float timer);
}
