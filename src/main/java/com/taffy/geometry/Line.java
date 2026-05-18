package com.taffy.geometry;

import java.util.Objects;
import java.util.function.Function;

public class Line<T> {
    public T start;
    public T end;

    public Line(T start, T end) {
        this.start = start;
        this.end = end;
    }

    public <R> Line<R> map(Function<T, R> f) {
        return new Line<>(f.apply(start), f.apply(end));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Line<?> line = (Line<?>) o;
        return Objects.equals(start, line.start) && Objects.equals(end, line.end);
    }

    @Override
    public int hashCode() {
        return Objects.hash(start, end);
    }

    @Override
    public String toString() {
        return "Line{start=" + start + ", end=" + end + "}";
    }
}
