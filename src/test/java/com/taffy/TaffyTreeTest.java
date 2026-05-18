package com.taffy;

import com.taffy.geometry.Size;
import com.taffy.layout.Layout;
import com.taffy.style.*;
import com.taffy.tree.NodeId;
import com.taffy.tree.TaffyError;
import com.taffy.tree.TaffyTree;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class TaffyTreeTest {

    private static Size<AvailableSpace> maxContent() {
        return new Size<>(AvailableSpace.MAX_CONTENT, AvailableSpace.MAX_CONTENT);
    }

    private static Size<AvailableSpace> definite(float w, float h) {
        return new Size<>(AvailableSpace.definite(w), AvailableSpace.definite(h));
    }

    @Test
    void basicFlexboxLayout() throws TaffyError {
        var tree = new TaffyTree();

        NodeId child = tree.newLeaf(new Style()
            .size(Dimension.percent(0.5f), Dimension.AUTO));

        NodeId root = tree.newWithChildren(
            new Style()
                .size(100.0f, 100.0f)
                .justifyContent(JustifyContent.CENTER),
            child
        );

        tree.computeLayout(root, definite(100.0f, 100.0f));

        Layout rootLayout = tree.layout(root);
        assertEquals(100.0f, rootLayout.size.width, 0.01f);
        assertEquals(100.0f, rootLayout.size.height, 0.01f);

        Layout childLayout = tree.layout(child);
        assertEquals(50.0f, childLayout.size.width, 0.01f);
        assertEquals(100.0f, childLayout.size.height, 0.01f);
    }

    @Test
    void columnFlexDirection() throws TaffyError {
        var tree = new TaffyTree();

        NodeId header = tree.newLeaf(new Style()
            .size(Dimension.length(800.0f), Dimension.length(100.0f)));

        NodeId body = tree.newLeaf(new Style()
            .size(Dimension.length(800.0f), Dimension.AUTO)
            .flexGrow(1.0f));

        NodeId root = tree.newWithChildren(
            new Style()
                .flexDirection(FlexDirection.COLUMN)
                .size(Dimension.length(800.0f), Dimension.length(600.0f)),
            header, body
        );

        tree.computeLayout(root, maxContent());

        assertEquals(800.0f, tree.layout(root).size.width, 0.01f);
        assertEquals(600.0f, tree.layout(root).size.height, 0.01f);
        assertEquals(800.0f, tree.layout(header).size.width, 0.01f);
        assertEquals(100.0f, tree.layout(header).size.height, 0.01f);
        assertEquals(800.0f, tree.layout(body).size.width, 0.01f);
        assertEquals(500.0f, tree.layout(body).size.height, 0.01f);
    }

    @Test
    void nodeIdsShouldBeUnique() throws TaffyError {
        var tree = new TaffyTree();
        NodeId a = tree.newLeaf(Style.DEFAULT());
        NodeId b = tree.newLeaf(Style.DEFAULT());
        assertNotEquals(a.index(), b.index());
    }

    @Test
    void styleGetSet() throws TaffyError {
        var tree = new TaffyTree();
        NodeId node = tree.newLeaf(Style.DEFAULT());

        assertEquals(Display.FLEX, tree.style(node).display);

        Style s = new Style().display(Display.NONE);
        tree.setStyle(node, s);
        assertEquals(Display.NONE, tree.style(node).display);
    }

    @Test
    void markDirtyPropagation() throws TaffyError {
        var tree = new TaffyTree();
        NodeId child = tree.newLeaf(Style.DEFAULT());
        NodeId root = tree.newWithChildren(Style.DEFAULT(), child);

        tree.computeLayout(root, maxContent());

        assertFalse(tree.isDirty(root));
        assertFalse(tree.isDirty(child));

        tree.markDirty(root);
        assertTrue(tree.isDirty(root));
        assertFalse(tree.isDirty(child));

        tree.markDirty(child);
        assertTrue(tree.isDirty(root));
        assertTrue(tree.isDirty(child));
    }

    @Test
    void basicFlexGrow() throws TaffyError {
        var tree = new TaffyTree();

        NodeId child1 = tree.newLeaf(new Style().size(Dimension.length(100), Dimension.length(100)));
        NodeId child2 = tree.newLeaf(new Style().size(Dimension.length(100), Dimension.length(100)).flexGrow(1));

        NodeId root = tree.newWithChildren(
            new Style().size(Dimension.length(500), Dimension.length(100)),
            child1, child2
        );

        tree.computeLayout(root, maxContent());

        assertEquals(500, tree.layout(root).size.width, 0.01f);
        assertEquals(100, tree.layout(child1).size.width, 0.01f);
        assertEquals(400, tree.layout(child2).size.width, 0.01f);
    }
}
