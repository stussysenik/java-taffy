package com.taffy.compute;

import com.taffy.geometry.Point;
import com.taffy.geometry.Size;
import java.util.Map;

public class FlexboxResult {
    public Size<Float> containerSize;
    public Map<Integer, Point<Float>> childPositions;
    public Map<Integer, Size<Float>> childSizes;

    public FlexboxResult(Size<Float> containerSize,
                         Map<Integer, Point<Float>> childPositions,
                         Map<Integer, Size<Float>> childSizes) {
        this.containerSize = containerSize;
        this.childPositions = childPositions;
        this.childSizes = childSizes;
    }
}
