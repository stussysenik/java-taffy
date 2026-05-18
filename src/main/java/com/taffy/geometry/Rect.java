package com.taffy.geometry;

import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;

public class Rect<T> {
    public T left;
    public T right;
    public T top;
    public T bottom;

    public Rect(T left, T right, T top, T bottom) {
        this.left = left;
        this.right = right;
        this.top = top;
        this.bottom = bottom;
    }

    public static Rect<Float> ZERO = new Rect<>(0.0f, 0.0f, 0.0f, 0.0f);

    public <R> Rect<R> map(Function<T, R> f) {
        return new Rect<>(f.apply(left), f.apply(right), f.apply(top), f.apply(bottom));
    }

    public <U, R> Rect<R> zipSize(Size<U> size, BiFunction<T, U, R> f) {
        return new Rect<>(
            f.apply(left, size.width),
            f.apply(right, size.width),
            f.apply(top, size.height),
            f.apply(bottom, size.height)
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Rect<?> rect = (Rect<?>) o;
        return Objects.equals(left, rect.left) && Objects.equals(right, rect.right)
            && Objects.equals(top, rect.top) && Objects.equals(bottom, rect.bottom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(left, right, top, bottom);
    }

    @Override
    public String toString() {
        return "Rect{left=" + left + ", right=" + right + ", top=" + top + ", bottom=" + bottom + "}";
    }

    public static Rect<Float> of(float left, float right, float top, float bottom) {
        return new Rect<>(left, right, top, bottom);
    }
}
