package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

@Environment(EnvType.CLIENT)
public class AttributeTooltipsImpl {

    private static final List<AttributeTooltip> TOOLTIPS = new CopyOnWriteArrayList<>();

    public static void register(AttributeTooltip tooltip) {
        TOOLTIPS.add(tooltip);
    }

    public static AttributeModifier changeModifier(ItemStack stack, @Nullable Player player, AttributeModifier original) {
        AttributeModifier modifier = original;

        for (AttributeTooltip tooltip : TOOLTIPS) {
            if (modifier.is(tooltip.modifierId())) {
                double amount = tooltip.amountModifier().apply(stack, player, modifier.amount());
                modifier = new AttributeModifier(modifier.id(), amount, modifier.operation());
            }
        }

        return modifier;
    }

    public static Optional<Double> getBaseValue(@Nullable Player player, AttributeModifier modifier) {
        if (player == null) {
            return Optional.empty();
        } else {
            return getBaseAttribute(modifier).map(player::getAttributeBaseValue);
        }
    }

    private static Optional<Holder<Attribute>> getBaseAttribute(AttributeModifier modifier) {
        return TOOLTIPS.stream()
                .filter(tooltip -> modifier.is(tooltip.modifierId()))
                .flatMap(tooltip -> tooltip.baseAttribute().stream())
                .findFirst();
    }
}