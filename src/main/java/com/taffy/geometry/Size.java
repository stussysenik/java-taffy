package com.taffy.geometry;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

public class Size<T> {
    public T width;
    public T height;

    public Size(T width, T height) {
        this.width = width;
        this.height = height;
    }

    public static Size<Float> ZERO() {
        return new Size<>(0.0f, 0.0f);
    }

    public static Size<Float> maxContent() {
        return new Size<>(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY);
    }

    public <R> Size<R> map(Function<T, R> f) {
        return new Size<>(f.apply(width), f.apply(height));
    }

    public <U, R> Size<R> zipMap(Size<U> other, BiFunction<T, U, R> f) {
        return new Size<>(f.apply(width, other.width), f.apply(height, other.height));
    }

    public static Size<Float> fromLengths(float width, float height) {
        return new Size<>(width, height);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Size<?> size = (Size<?>) o;
        return Objects.equals(width, size.width) && Objects.equals(height, size.height);
    }

    @Override
    public int hashCode() {
        return Objects.hash(width, height);
    }

    @Override
    public String toString() {
        return "Size{width=" + width + ", height=" + height + "}";
    }

    public static Size<Float> of(float width, float height) {
        return new Size<>(width, height);
    }
}
