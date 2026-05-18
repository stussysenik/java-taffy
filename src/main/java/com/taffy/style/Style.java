package com.taffy.style;

import com.taffy.geometry.Point;
import com.taffy.geometry.Rect;
import com.taffy.geometry.Size;

public class Style {
    public Display display = Display.FLEX;
    public Position position = Position.RELATIVE;
    public Overflow overflowX = Overflow.VISIBLE;
    public Overflow overflowY = Overflow.VISIBLE;
    public float scrollbarWidth = 0.0f;

    public Size<Dimension> size = new Size<>(Dimension.AUTO, Dimension.AUTO);
    public Size<Dimension> minSize = new Size<>(Dimension.AUTO, Dimension.AUTO);
    public Size<Dimension> maxSize = new Size<>(Dimension.AUTO, Dimension.AUTO);
    public Float aspectRatio = null;

    public Rect<Float> margin = Rect.ZERO;
    public Rect<Float> padding = Rect.ZERO;
    public Rect<Float> border = Rect.ZERO;

    public FlexDirection flexDirection = FlexDirection.ROW;
    public FlexWrap flexWrap = FlexWrap.NO_WRAP;
    public Dimension flexBasis = Dimension.AUTO;
    public float flexGrow = 0.0f;
    public float flexShrink = 1.0f;

    public AlignItems alignItems = AlignItems.STRETCH;
    public AlignSelf alignSelf = AlignSelf.AUTO;
    public AlignContent alignContent = AlignContent.STRETCH;
    public JustifyContent justifyContent = JustifyContent.FLEX_START;

    public Size<Float> gap = Size.ZERO();

    public Style() {}

    public Style display(Display d) { this.display = d; return this; }
    public Style size(float w, float h) { this.size = new Size<>(Dimension.length(w), Dimension.length(h)); return this; }
    public Style sizePercent(float w, float h) { this.size = new Size<>(Dimension.percent(w), Dimension.percent(h)); return this; }
    public Style size(Dimension w, Dimension h) { this.size = new Size<>(w, h); return this; }
    public Style minSize(Dimension w, Dimension h) { this.minSize = new Size<>(w, h); return this; }
    public Style maxSize(Dimension w, Dimension h) { this.maxSize = new Size<>(w, h); return this; }
    public Style flexDirection(FlexDirection d) { this.flexDirection = d; return this; }
    public Style flexWrap(FlexWrap w) { this.flexWrap = w; return this; }
    public Style flexGrow(float g) { this.flexGrow = g; return this; }
    public Style flexShrink(float s) { this.flexShrink = s; return this; }
    public Style alignItems(AlignItems a) { this.alignItems = a; return this; }
    public Style alignSelf(AlignSelf a) { this.alignSelf = a; return this; }
    public Style justifyContent(JustifyContent j) { this.justifyContent = j; return this; }
    public Style padding(float left, float right, float top, float bottom) { this.padding = new Rect<>(left, right, top, bottom); return this; }
    public Style margin(float left, float right, float top, float bottom) { this.margin = new Rect<>(left, right, top, bottom); return this; }
    public Style gap(float w, float h) { this.gap = new Size<>(w, h); return this; }
    public Style aspectRatio(Float r) { this.aspectRatio = r; return this; }
    public Style position(Position p) { this.position = p; return this; }

    public static Style DEFAULT() {
        return new Style();
    }
}
