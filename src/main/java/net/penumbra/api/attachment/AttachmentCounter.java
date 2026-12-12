package net.penumbra.api.attachment;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.Entity;

import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public record AttachmentCounter<T extends Number>(
        AttachmentType<T> type,
        T zero,
        UnaryOperator<T> increment,
        UnaryOperator<T> decrement,
        Predicate<Entity> applicable,
        Function<Entity, T> max,
        T removalThreshold
) {

    public static Builder<Integer> ofInt(AttachmentType<Integer> type) {
        return new Builder<>(
                type,
                0,
                Integer.MAX_VALUE,
                value -> value + 1,
                value -> value - 1
        );
    }

    public static Builder<Float> ofFloat(AttachmentType<Float> type) {
        return new Builder<>(
                type,
                0.0F,
                Float.MAX_VALUE,
                value -> value + 1.0F,
                value -> value - 1.0F
        );
    }

    public T get(Entity entity) {
        if (applicable.test(entity)) {
            return entity.getAttachedOrElse(type, zero);
        } else {
            return zero;
        }
    }

    public boolean has(Entity entity) {
        return applicable.test(entity) && entity.hasAttached(type);
    }

    public void set(Entity entity, T value) {
        T limit = max.apply(entity);
        T clamped = value.doubleValue() > limit.doubleValue() ? limit : value;

        if (clamped.doubleValue() <= removalThreshold.doubleValue() || !applicable.test(entity)) {
            remove(entity);
        } else {
            entity.setAttached(type, clamped);
        }
    }

    public void modify(Entity entity, UnaryOperator<T> modifier) {
        set(entity, modifier.apply(get(entity)));
    }

    public void increment(Entity entity) {
        modify(entity, increment);
    }

    public void decrement(Entity entity) {
        if (has(entity)) {
            modify(entity, decrement);
        }
    }

    public void remove(Entity entity) {
        entity.removeAttached(type);
    }

    public static class Builder<T extends Number> {

        private final AttachmentType<T> type;
        private final T zero;
        private final UnaryOperator<T> increment;
        private final UnaryOperator<T> decrement;
        private Predicate<Entity> applicable = _ -> true;
        private Function<Entity, T> max;
        private T removalThreshold;

        private Builder(AttachmentType<T> type, T zero, T max, UnaryOperator<T> increment, UnaryOperator<T> decrement) {
            this.type = type;
            this.zero = zero;
            this.increment = increment;
            this.decrement = decrement;
            this.max = _ -> max;
            this.removalThreshold = zero;
        }

        public Builder<T> when(Predicate<Entity> value) {
            this.applicable = value;
            return this;
        }

        public Builder<T> withMaximum(Function<Entity, T> value) {
            this.max = value;
            return this;
        }

        public Builder<T> withMaximum(T value) {
            this.max = _ -> value;
            return this;
        }

        public Builder<T> removeWhenAtOrBelow(T value) {
            this.removalThreshold = value;
            return this;
        }

        public AttachmentCounter<T> build() {
            return new AttachmentCounter<>(
                    type,
                    zero,
                    increment,
                    decrement,
                    applicable,
                    max,
                    removalThreshold
            );
        }
    }
}