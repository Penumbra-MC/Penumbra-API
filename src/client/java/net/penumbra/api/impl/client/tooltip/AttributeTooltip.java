package net.penumbra.api.impl.client.tooltip;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.penumbra.api.client.tooltip.AttributeTooltips;

import java.util.Optional;

@Environment(EnvType.CLIENT)
public record AttributeTooltip(Identifier modifierId, AttributeTooltips.AmountModifier amountModifier, Optional<Holder<Attribute>> baseAttribute) {
}