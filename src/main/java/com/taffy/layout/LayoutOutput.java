package com.taffy.layout;

import com.taffy.geometry.Point;
import com.taffy.geometry.Size;

public class LayoutOutput {
    public Size<Float> size;
    public Point<Float> firstBaselines;

    public LayoutOutput(Size<Float> size, Point<Float> firstBaselines) {
        this.size = size;
        this.firstBaselines = firstBaselines;
    }

    public LayoutOutput(Size<Float> size) {
        this(size, new Point<>(null, null));
    }

    public static LayoutOutput HIDDEN = new LayoutOutput(Size.ZERO());
}
