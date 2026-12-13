package net.penumbra.api.mixin.client.tooltip;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.penumbra.api.impl.client.tooltip.TooltipImagesImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Environment(EnvType.CLIENT)
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyReturnValue(method = "getTooltipImage", at = @At("RETURN"))
    private Optional<TooltipComponent> PenumbraApi$addTooltipImages(Optional<TooltipComponent> original) {
        ItemStack stack = (ItemStack) (Object) this;
        return TooltipImagesImpl.addTooltipImages(stack, original);
    }
}