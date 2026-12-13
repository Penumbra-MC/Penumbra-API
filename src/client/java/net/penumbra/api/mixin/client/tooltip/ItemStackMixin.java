package net.penumbra.api.mixin.client.tooltip;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import net.penumbra.api.client.tooltip.TooltipPosition;
import net.penumbra.api.impl.client.tooltip.AttributeTooltipsImpl;
import net.penumbra.api.impl.client.tooltip.TooltipImagesImpl;
import net.penumbra.api.impl.client.tooltip.TooltipLinesBuilder;
import net.penumbra.api.impl.client.tooltip.TooltipLinesImpl;
import org.apache.commons.lang3.function.TriConsumer;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Environment(EnvType.CLIENT)
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    // Tooltip Placement Position

    @Inject(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", shift = At.Shift.AFTER))
    private void PenumbraApi$appendAfterName(Item.TooltipContext context, @Nullable Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> info, @Local List<Component> lines) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipLinesImpl.appendLines(TooltipPosition.AFTER_NAME, stack, context, flag, lines);
    }

    @ModifyArg(method = "getTooltipLines", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addDetailsToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V"))
    private Consumer<Component> PenumbraApi$carryTooltipLines(Consumer<Component> builder, @Local List<Component> lines) {
        return new TooltipLinesBuilder(lines, builder);
    }

    @WrapMethod(method = "addDetailsToTooltip")
    private void PenumbraApi$collectDetailLines(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> builder, Operation<Void> original) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipDisplay shownDisplay = TooltipLinesImpl.hideLines(stack, display);

        TooltipLinesImpl.collectLines(builder, tooltip -> original.call(context, shownDisplay, player, flag, tooltip));
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/Item;appendHoverText(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V", shift = At.Shift.AFTER))
    private void PenumbraApi$appendAfterHoverText(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> builder, CallbackInfo info) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipLinesImpl.appendDetailLines(TooltipPosition.AFTER_HOVER_TEXT, stack, context, flag, builder);
    }

    @WrapOperation(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;Lnet/minecraft/world/item/TooltipFlag;)V"))
    private void PenumbraApi$appendAroundComponent(ItemStack stack, DataComponentType<?> type, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag, Operation<Void> original) {
        TooltipLinesImpl.appendAroundComponent(type, stack, context, flag, builder, tooltip -> original.call(stack, type, context, display, tooltip, flag));
    }

    @WrapOperation(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;addUnitComponentToTooltip(Lnet/minecraft/core/component/DataComponentType;Lnet/minecraft/network/chat/Component;Lnet/minecraft/world/item/component/TooltipDisplay;Ljava/util/function/Consumer;)V"))
    private void PenumbraApi$appendAroundUnitComponent(ItemStack stack, DataComponentType<?> type, Component line, TooltipDisplay display, Consumer<Component> builder, Operation<Void> original, @Local(argsOnly = true) Item.TooltipContext context, @Local(argsOnly = true) TooltipFlag flag) {
        TooltipLinesImpl.appendAroundComponent(type, stack, context, flag, builder, tooltip -> original.call(stack, type, line, display, tooltip));
    }

    @Inject(method = "addDetailsToTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/TooltipFlag;isAdvanced()Z"))
    private void PenumbraApi$appendBeforeAdvancedDetails(Item.TooltipContext context, TooltipDisplay display, @Nullable Player player, TooltipFlag flag, Consumer<Component> builder, CallbackInfo info) {
        ItemStack stack = (ItemStack) (Object) this;
        TooltipLinesImpl.appendDetailLines(TooltipPosition.BEFORE_ADVANCED_DETAILS, stack, context, flag, builder);
    }

    // Tooltip Image

    @ModifyReturnValue(method = "getTooltipImage", at = @At("RETURN"))
    private Optional<TooltipComponent> PenumbraApi$addTooltipImages(Optional<TooltipComponent> original) {
        ItemStack stack = (ItemStack) (Object) this;
        return TooltipImagesImpl.addTooltipImages(stack, original);
    }

    // Attribute Tooltip

    @ModifyArg(method = "addAttributeTooltips", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Lorg/apache/commons/lang3/function/TriConsumer;)V"))
    private TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> PenumbraApi$changeAttributeTooltips(TriConsumer<Holder<Attribute>, AttributeModifier, ItemAttributeModifiers.Display> consumer, @Local(argsOnly = true) @Nullable Player player) {
        ItemStack stack = (ItemStack) (Object) this;
        return (attribute, modifier, display) -> consumer.accept(attribute, AttributeTooltipsImpl.changeModifier(stack, player, modifier), display);
    }
}