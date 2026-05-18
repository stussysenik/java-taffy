package com.taffy.geometry;

import java.util.Objects;
import java.util.function.Function;

public class Point<T> {
    public T x;
    public T y;

    public Point(T x, T y) {
        this.x = x;
        this.y = y;
    }

    public static Point<Float> ZERO = new Point<>(0.0f, 0.0f);

    public <R> Point<R> map(Function<T, R> f) {
        return new Point<>(f.apply(x), f.apply(y));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Point<?> point = (Point<?>) o;
        return Objects.equals(x, point.x) && Objects.equals(y, point.y);
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

    @Override
    public String toString() {
        return "Point{x=" + x + ", y=" + y + "}";
    }
}
