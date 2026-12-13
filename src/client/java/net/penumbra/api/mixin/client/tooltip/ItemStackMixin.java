package net.penumbra.api.mixin.client.tooltip;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.penumbra.api.impl.client.tooltip.AttributeTooltipsImpl;
import net.penumbra.api.impl.client.tooltip.TooltipImagesImpl;
import org.apache.commons.lang3.function.TriConsumer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.Optional;

@Environment(EnvType.CLIENT)
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @ModifyReturnValue(method = "getTooltipImage", at = @At("RETURN"))
    private Optional<TooltipComponent> PenumbraApi$addTooltipImages(Optional<TooltipComponent> original) {
        ItemStack stack = (ItemStack) (Object) this;
        return TooltipImagesImpl.addTooltipImages(stack, original);
    }

    @ModifyArg(method = "addAttributeTooltips", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V"))
    private TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> PenumbraApi$changeAttributeTooltips(TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer, @Local(argsOnly = true) @Nullable Player player) {
        ItemStack stack = (ItemStack) (Object) this;
        return (attribute, modifier, display) -> consumer.accept(attribute, AttributeTooltipsImpl.changeModifier(stack, player, modifier), display);
    }
}