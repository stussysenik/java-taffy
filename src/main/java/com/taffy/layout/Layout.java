package com.taffy.layout;

import com.taffy.geometry.Point;
import com.taffy.geometry.Rect;
import com.taffy.geometry.Size;

public class Layout {
    public int order;
    public Point<Float> location;
    public Size<Float> size;
    public Rect<Float> border;
    public Rect<Float> padding;
    public Rect<Float> margin;

    public Layout() {
        this.order = 0;
        this.location = Point.ZERO;
        this.size = Size.ZERO();
        this.border = Rect.ZERO;
        this.padding = Rect.ZERO;
        this.margin = Rect.ZERO;
    }

    public Layout(int order, Point<Float> location, Size<Float> size) {
        this.order = order;
        this.location = location;
        this.size = size;
        this.border = Rect.ZERO;
        this.padding = Rect.ZERO;
        this.margin = Rect.ZERO;
    }

    public Layout(int order, Point<Float> location, Size<Float> size, Rect<Float> border, Rect<Float> padding, Rect<Float> margin) {
        this.order = order;
        this.location = location;
        this.size = size;
        this.border = border;
        this.padding = padding;
        this.margin = margin;
    }

    @Override
    public String toString() {
        return "Layout{order=" + order + ", location=" + location + ", size=" + size + "}";
    }
}
