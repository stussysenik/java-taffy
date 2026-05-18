package com.taffy.style;

public class AvailableSpace {
    public final Type type;
    public final float value;

    private AvailableSpace(Type type, float value) {
        this.type = type;
        this.value = value;
    }

    public static final AvailableSpace MAX_CONTENT = new AvailableSpace(Type.MAX_CONTENT, 0);
    public static final AvailableSpace MIN_CONTENT = new AvailableSpace(Type.MIN_CONTENT, 0);

    public static AvailableSpace definite(float value) {
        return new AvailableSpace(Type.DEFINITE, value);
    }

    public boolean isDefinite() { return type == Type.DEFINITE; }
    public boolean isMaxContent() { return type == Type.MAX_CONTENT; }
    public boolean isMinContent() { return type == Type.MIN_CONTENT; }

    public enum Type { DEFINITE, MAX_CONTENT, MIN_CONTENT }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AvailableSpace that = (AvailableSpace) o;
        return type == that.type && Float.compare(value, that.value) == 0;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(type, value);
    }

    @Override
    public String toString() {
        return type == Type.MAX_CONTENT ? "MAX_CONTENT" :
               type == Type.MIN_CONTENT ? "MIN_CONTENT" :
               "Definite(" + value + ")";
    }
}
