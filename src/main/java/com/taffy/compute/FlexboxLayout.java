package com.taffy.compute;

import com.taffy.geometry.Point;
import com.taffy.geometry.Size;
import com.taffy.style.*;
import java.util.*;

public final class FlexboxLayout {

    private FlexboxLayout() {}

    public static FlexboxResult compute(Style style, List<FlexItem> items,
                                        Size<AvailableSpace> availableSpace,
                                        Size<Float> resolvedSizes) {
        boolean isRow = style.flexDirection.isRow();
        boolean isReverse = style.flexDirection.isReverse();

        float containerMain = containerMainSize(style, availableSpace, isRow);
        float containerCross = containerCrossSize(style, availableSpace, isRow);

        float padMainStart, padMainEnd, padCrossStart, padCrossEnd;
        float borMainStart, borMainEnd, borCrossStart, borCrossEnd;
        if (isRow) {
            padMainStart = style.padding.left; padMainEnd = style.padding.right;
            padCrossStart = style.padding.top; padCrossEnd = style.padding.bottom;
            borMainStart = style.border.left; borMainEnd = style.border.right;
            borCrossStart = style.border.top; borCrossEnd = style.border.bottom;
        } else {
            padMainStart = style.padding.top; padMainEnd = style.padding.bottom;
            padCrossStart = style.padding.left; padCrossEnd = style.padding.right;
            borMainStart = style.border.top; borMainEnd = style.border.bottom;
            borCrossStart = style.border.left; borCrossEnd = style.border.right;
        }

        float innerMain = containerMain - padMainStart - padMainEnd - borMainStart - borMainEnd;
        float innerCross = containerCross - padCrossStart - padCrossEnd - borCrossStart - borCrossEnd;

        List<FlexItem> ordered = new ArrayList<>(items);
        if (isReverse) Collections.reverse(ordered);

        float totalFlexGrow = 0;
        float totalFlexShrinkScaled = 0;
        float totalBaseSize = 0;

        for (FlexItem item : ordered) {
            float base = Math.max(0, item.baseSize);
            item.baseSize = base;
            totalBaseSize += base;
            totalFlexGrow += item.flexGrow;
            totalFlexShrinkScaled += item.flexShrink * base;
        }

        float gapMain = isRow ? style.gap.width : style.gap.height;
        float gapTotal = ordered.size() > 1 ? gapMain * (ordered.size() - 1) : 0;

        float freeSpace = innerMain - totalBaseSize - gapTotal;

        for (FlexItem item : ordered) {
            if (freeSpace > 0 && totalFlexGrow > 0) {
                item.mainSize = item.baseSize + (item.flexGrow / totalFlexGrow) * freeSpace;
            } else if (freeSpace < 0 && totalFlexShrinkScaled > 0 && item.flexShrink > 0) {
                float shrinkShare = (item.flexShrink * item.baseSize) / totalFlexShrinkScaled;
                item.mainSize = Math.max(0, item.baseSize + shrinkShare * freeSpace);
            } else {
                item.mainSize = item.baseSize;
            }
        }

        float justifyOffset = computeJustifyOffset(style.justifyContent, freeSpace, ordered.size());

        float cursor = padMainStart + borMainStart + justifyOffset;
        for (FlexItem item : ordered) {
            item.mainPos = cursor;
            cursor += item.mainSize + gapMain;
        }

        float maxCross = 0;
        for (FlexItem item : ordered) {
            if (item.crossSize > maxCross) maxCross = item.crossSize;
        }

        AlignItems containerAlign = style.alignItems;
        for (FlexItem item : ordered) {
            AlignSelf sa = item.alignSelf;
            if (sa == null || sa == AlignSelf.AUTO) {
                sa = alignItemsToAlignSelf(containerAlign);
            }
            float crossPos = padCrossStart + borCrossStart;
            switch (sa) {
                case FLEX_END   -> crossPos += maxCross - item.crossSize;
                case CENTER     -> crossPos += (maxCross - item.crossSize) / 2;
                case STRETCH    -> item.crossSizeSet = innerCross;
                default         -> {}
            }
            item.crossPos = crossPos;
            if (item.crossSizeSet == 0) item.crossSizeSet = item.crossSize;
        }

        float lastEnd = padMainStart + borMainStart;
        for (FlexItem item : ordered) {
            lastEnd = Math.max(lastEnd, item.mainPos + item.mainSize);
        }
        float containerMainSize = lastEnd + padMainEnd + borMainEnd;
        float containerCrossSize = padCrossStart + padCrossEnd + borCrossStart + borCrossEnd + maxCross;

        float finalW = isRow ? containerMainSize : containerCrossSize;
        float finalH = isRow ? containerCrossSize : containerMainSize;

        if (!style.size.width.isAuto()) finalW = style.size.width.resolve(containerMain);
        if (!style.size.height.isAuto()) finalH = style.size.height.resolve(containerCross);
        if (!style.minSize.width.isAuto()) finalW = Math.max(finalW, style.minSize.width.resolve(containerMain));
        if (!style.minSize.height.isAuto()) finalH = Math.max(finalH, style.minSize.height.resolve(containerCross));

        if (resolvedSizes != null) {
            resolvedSizes.width = finalW;
            resolvedSizes.height = finalH;
        }

        Map<Integer, Point<Float>> positions = new HashMap<>();
        Map<Integer, Size<Float>> sizes = new HashMap<>();
        for (FlexItem item : ordered) {
            float cx = isRow ? item.mainPos : item.crossPos;
            float cy = isRow ? item.crossPos : item.mainPos;
            float cw = isRow ? item.mainSize : item.crossSizeSet;
            float ch = isRow ? item.crossSizeSet : item.mainSize;
            positions.put(item.node.index(), new Point<>(cx, cy));
            sizes.put(item.node.index(), new Size<>(cw, ch));
        }

        return new FlexboxResult(new Size<>(finalW, finalH), positions, sizes);
    }

    private static float containerMainSize(Style style, Size<AvailableSpace> space, boolean isRow) {
        Dimension dim = isRow ? style.size.width : style.size.height;
        if (dim.isLength()) return dim.value;
        AvailableSpace as = isRow ? space.width : space.height;
        if (as.isDefinite()) return as.value;
        return 0;
    }

    private static float containerCrossSize(Style style, Size<AvailableSpace> space, boolean isRow) {
        Dimension dim = isRow ? style.size.height : style.size.width;
        if (dim.isLength()) return dim.value;
        AvailableSpace as = isRow ? space.height : space.width;
        if (as.isDefinite()) return as.value;
        return 0;
    }

    private static AlignSelf alignItemsToAlignSelf(AlignItems ai) {
        if (ai == null) return AlignSelf.STRETCH;
        return switch (ai) {
            case FLEX_START -> AlignSelf.FLEX_START;
            case FLEX_END -> AlignSelf.FLEX_END;
            case CENTER -> AlignSelf.CENTER;
            case STRETCH -> AlignSelf.STRETCH;
            case BASELINE -> AlignSelf.FLEX_START;
        };
    }

    private static float computeJustifyOffset(JustifyContent jc, float freeSpace, int count) {
        if (freeSpace <= 0) return 0;
        if (count <= 1 && jc != JustifyContent.CENTER) return 0;
        return switch (jc) {
            case FLEX_START -> 0;
            case FLEX_END -> freeSpace;
            case CENTER -> freeSpace / 2;
            case SPACE_BETWEEN -> 0;
            case SPACE_AROUND -> freeSpace / (2 * count);
            case SPACE_EVENLY -> freeSpace / (count + 1);
        };
    }
}
