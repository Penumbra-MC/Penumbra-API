package net.penumbra.api.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.penumbra.api.impl.client.tooltip.AttributeTooltip;
import net.penumbra.api.impl.client.tooltip.AttributeTooltipsImpl;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public class AttributeTooltips {

    public static Builder modifier(Identifier modifierId) {
        return new Builder(modifierId);
    }

    @FunctionalInterface
    public interface AmountModifier {
        double apply(ItemStack stack, @Nullable Player player, double amount);
    }

    public static class Builder {

        private final Identifier modifierId;

        private AmountModifier amountModifier = (stack, player, amount) -> amount;
        private Optional<Holder<Attribute>> baseAttribute = Optional.empty();

        private Builder(Identifier modifierId) {
            this.modifierId = modifierId;
        }

        public Builder modifyAmount(AmountModifier amountModifier) {
            this.amountModifier = amountModifier;
            return this;
        }

        public Builder displayWithBase(Holder<Attribute> attribute) {
            this.baseAttribute = Optional.of(attribute);
            return this;
        }

        public void register() {
            AttributeTooltipsImpl.register(new AttributeTooltip(modifierId, amountModifier, baseAttribute));
        }
    }
}