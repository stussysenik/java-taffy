package com.taffy.style;

import java.util.Objects;

public class Dimension {
    public final float value;
    public final DimensionType type;

    private Dimension(float value, DimensionType type) {
        this.value = value;
        this.type = type;
    }

    public static final Dimension AUTO = new Dimension(0.0f, DimensionType.AUTO);

    public static Dimension length(float value) {
        return new Dimension(value, DimensionType.LENGTH);
    }

    public static Dimension percent(float value) {
        return new Dimension(value, DimensionType.PERCENT);
    }

    public boolean isAuto() {
        return type == DimensionType.AUTO;
    }

    public boolean isLength() {
        return type == DimensionType.LENGTH;
    }

    public boolean isPercent() {
        return type == DimensionType.PERCENT;
    }

    public float resolve(float parentSize) {
        return switch (type) {
            case LENGTH -> value;
            case PERCENT -> value * parentSize;
            case AUTO -> 0.0f;
        };
    }

    public float resolveOr(float parentSize, float fallback) {
        return switch (type) {
            case LENGTH -> value;
            case PERCENT -> value * parentSize;
            case AUTO -> fallback;
        };
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Dimension dimension = (Dimension) o;
        return Float.compare(dimension.value, value) == 0 && type == dimension.type;
    }

    @Override
    public int hashCode() {
        return Objects.hash(value, type);
    }

    @Override
    public String toString() {
        return switch (type) {
            case AUTO -> "auto";
            case LENGTH -> value + "px";
            case PERCENT -> (value * 100) + "%";
        };
    }
}
