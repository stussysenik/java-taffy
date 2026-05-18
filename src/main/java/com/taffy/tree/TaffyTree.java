package com.taffy.tree;

import com.taffy.compute.FlexItem;
import com.taffy.compute.FlexboxLayout;
import com.taffy.compute.FlexboxResult;
import com.taffy.geometry.Point;
import com.taffy.geometry.Size;
import com.taffy.layout.Layout;
import com.taffy.layout.LayoutOutput;
import com.taffy.style.AvailableSpace;
import com.taffy.style.Display;
import com.taffy.style.Dimension;
import com.taffy.style.Style;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class TaffyTree {

    private final List<NodeData> nodes;
    private final List<List<NodeId>> children;
    private final List<NodeId> parents;
    private final List<Integer> freeSlots;
    private boolean useRounding = true;

    public TaffyTree() {
        this(16);
    }

    public TaffyTree(int capacity) {
        nodes = new ArrayList<>(capacity);
        children = new ArrayList<>(capacity);
        parents = new ArrayList<>(capacity);
        freeSlots = new ArrayList<>();
    }

    public void enableRounding() { useRounding = true; }
    public void disableRounding() { useRounding = false; }

    public NodeId newLeaf(Style style) throws TaffyError {
        NodeData data = new NodeData(style);
        int idx = allocateSlot();
        nodes.set(idx, data);
        children.set(idx, new ArrayList<>());
        parents.set(idx, null);
        return new NodeId(idx);
    }

    public NodeId newWithChildren(Style style, NodeId... childArray) throws TaffyError {
        NodeData data = new NodeData(style);
        int idx = allocateSlot();
        nodes.set(idx, data);
        List<NodeId> childList = new ArrayList<>();
        for (NodeId child : childArray) {
            childList.add(child);
            parents.set(child.index(), new NodeId(idx));
        }
        children.set(idx, childList);
        parents.set(idx, null);
        return new NodeId(idx);
    }

    public void addChild(NodeId parent, NodeId child) throws TaffyError {
        checkNode(parent);
        checkNode(child);
        parents.set(child.index(), parent);
        children.get(parent.index()).add(child);
        markDirty(parent);
    }

    public void setStyle(NodeId node, Style style) throws TaffyError {
        checkNode(node);
        nodes.get(node.index()).style = style;
        markDirty(node);
    }

    public Style style(NodeId node) throws TaffyError {
        checkNode(node);
        return nodes.get(node.index()).style;
    }

    public Layout layout(NodeId node) throws TaffyError {
        checkNode(node);
        return nodes.get(node.index()).finalLayout;
    }

    public int childCount(NodeId node) throws TaffyError {
        checkNode(node);
        return children.get(node.index()).size();
    }

    public List<NodeId> childrenOf(NodeId node) throws TaffyError {
        checkNode(node);
        return new ArrayList<>(children.get(node.index()));
    }

    public NodeId parent(NodeId node) throws TaffyError {
        checkNode(node);
        return parents.get(node.index());
    }

    public void markDirty(NodeId node) throws TaffyError {
        checkNode(node);
        NodeId current = node;
        while (current != null) {
            nodes.get(current.index()).cacheValid = false;
            current = parents.get(current.index());
        }
    }

    public boolean isDirty(NodeId node) throws TaffyError {
        checkNode(node);
        return !nodes.get(node.index()).cacheValid;
    }

    public void computeLayout(NodeId node, Size<AvailableSpace> availableSpace) throws TaffyError {
        checkNode(node);
        computeLayoutRecursive(node, availableSpace, Size.ZERO());
    }

    private LayoutOutput computeLayoutRecursive(NodeId node, Size<AvailableSpace> availableSpace,
                                                 Size<Float> parentSize) throws TaffyError {
        NodeData data = nodes.get(node.index());
        Style style = data.style;

        if (style.display == Display.NONE) {
            data.finalLayout = new Layout();
            return LayoutOutput.HIDDEN;
        }

        if (data.cacheValid && availableSpaceEquals(data.cachedAvailableSpace, availableSpace)) {
            return data.cachedOutput;
        }

        List<NodeId> kids = children.get(node.index());
        boolean hasChildren = !kids.isEmpty();

        LayoutOutput output;
        if (hasChildren) {
            output = computeFlexbox(node, availableSpace);
        } else {
            output = computeLeaf(node, availableSpace, parentSize);
        }

        data.cachedOutput = output;
        data.cachedAvailableSpace = copyAvailableSpace(availableSpace);
        data.cacheValid = true;

        data.finalLayout = new Layout(0, new Point<>(0.0f, 0.0f), output.size);

        return output;
    }

    private LayoutOutput computeLeaf(NodeId node, Size<AvailableSpace> availableSpace,
                                      Size<Float> parentSize) throws TaffyError {
        Style style = nodes.get(node.index()).style;
        float w = resolveDim(style.size.width, availableSpace.width, parentSize.width);
        float h = resolveDim(style.size.height, availableSpace.height, parentSize.height);

        if (!style.minSize.width.isAuto()) w = Math.max(w, resolveDim(style.minSize.width, availableSpace.width, parentSize.width));
        if (!style.minSize.height.isAuto()) h = Math.max(h, resolveDim(style.minSize.height, availableSpace.height, parentSize.height));
        if (!style.maxSize.width.isAuto()) w = Math.min(w, resolveDim(style.maxSize.width, availableSpace.width, parentSize.width));
        if (!style.maxSize.height.isAuto()) h = Math.min(h, resolveDim(style.maxSize.height, availableSpace.height, parentSize.height));

        return new LayoutOutput(new Size<>(w, h));
    }

    private LayoutOutput computeFlexbox(NodeId node, Size<AvailableSpace> availableSpace) throws TaffyError {
        Style parentStyle = nodes.get(node.index()).style;
        List<NodeId> kids = children.get(node.index());

        Size<Float> resolvedParent = resolveContainerSize(parentStyle, availableSpace);
        List<FlexItem> items = new ArrayList<>();
        for (NodeId child : kids) {
            LayoutOutput childOutput = computeLayoutRecursive(child, availableSpace, resolvedParent);
            Style childStyle = nodes.get(child.index()).style;

            FlexItem item = new FlexItem();
            item.node = child;
            item.style = childStyle;
            if (parentStyle.flexDirection.isRow()) {
                item.baseSize = childOutput.size.width;
                item.crossSize = childOutput.size.height;
            } else {
                item.baseSize = childOutput.size.height;
                item.crossSize = childOutput.size.width;
            }
            item.flexGrow = childStyle.flexGrow;
            item.flexShrink = childStyle.flexShrink;
            item.alignSelf = childStyle.alignSelf;
            items.add(item);
        }

        FlexboxResult result = FlexboxLayout.compute(parentStyle, items, availableSpace, resolvedParent);

        for (FlexItem item : items) {
            Map<Integer, Point<Float>> positions = result.childPositions;
            Map<Integer, Size<Float>> sizes = result.childSizes;
            Point<Float> pos = positions.get(item.node.index());
            Size<Float> sz = sizes.get(item.node.index());
            if (pos != null && sz != null) {
                NodeData childData = nodes.get(item.node.index());
                childData.finalLayout = new Layout(0, pos, sz);
            }
        }

        return new LayoutOutput(result.containerSize);
    }

    private static Size<Float> resolveContainerSize(Style style, Size<AvailableSpace> space) {
        float w = style.size.width.isLength() ? style.size.width.value
            : style.size.width.isPercent() ? 0
            : space.width.isDefinite() ? space.width.value
            : style.size.width.isAuto() && space.width.isMaxContent() ? Float.POSITIVE_INFINITY
            : 0;
        float h = style.size.height.isLength() ? style.size.height.value
            : style.size.height.isPercent() ? 0
            : space.height.isDefinite() ? space.height.value
            : style.size.height.isAuto() && space.height.isMaxContent() ? Float.POSITIVE_INFINITY
            : 0;
        return new Size<>(w, h);
    }

    private static float resolveDim(Dimension dim, AvailableSpace space, float parentSize) {
        if (dim.isLength()) return dim.value;
        if (dim.isPercent()) {
            if (parentSize > 0) return dim.value * parentSize;
            if (space.isDefinite()) return dim.value * space.value;
            return 0;
        }
        return 0;
    }

    private static boolean availableSpaceEquals(Size<AvailableSpace> a, Size<AvailableSpace> b) {
        if (a == null || b == null) return false;
        AvailableSpace aw = a.width, ah = a.height;
        AvailableSpace bw = b.width, bh = b.height;
        return aw.type == bw.type && ah.type == bh.type
            && Float.compare(aw.value, bw.value) == 0
            && Float.compare(ah.value, bh.value) == 0;
    }

    private static Size<AvailableSpace> copyAvailableSpace(Size<AvailableSpace> src) {
        if (src == null) return null;
        AvailableSpace w = src.width, h = src.height;
        AvailableSpace nw = w.isDefinite() ? AvailableSpace.definite(w.value)
            : w.isMaxContent() ? AvailableSpace.MAX_CONTENT : AvailableSpace.MIN_CONTENT;
        AvailableSpace nh = h.isDefinite() ? AvailableSpace.definite(h.value)
            : h.isMaxContent() ? AvailableSpace.MAX_CONTENT : AvailableSpace.MIN_CONTENT;
        return new Size<>(nw, nh);
    }

    private int allocateSlot() {
        if (!freeSlots.isEmpty()) {
            int idx = freeSlots.remove(freeSlots.size() - 1);
            return idx;
        }
        int idx = nodes.size();
        nodes.add(null);
        children.add(null);
        parents.add(null);
        return idx;
    }

    private void checkNode(NodeId node) throws TaffyError {
        int idx = node.index();
        if (idx < 0 || idx >= nodes.size() || nodes.get(idx) == null) {
            throw TaffyError.invalidNode(node);
        }
    }

    static class NodeData {
        Style style;
        Layout finalLayout;
        LayoutOutput cachedOutput;
        Size<AvailableSpace> cachedAvailableSpace;
        boolean cacheValid;

        NodeData(Style style) {
            this.style = style;
            this.finalLayout = new Layout();
            this.cachedOutput = null;
            this.cachedAvailableSpace = null;
            this.cacheValid = false;
        }
    }
}
