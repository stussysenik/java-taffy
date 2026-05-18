package com.taffy.tree;

public class TaffyError extends Exception {
    public TaffyError(String message) {
        super(message);
    }

    public static TaffyError invalidNode(NodeId node) {
        return new TaffyError("Node " + node + " is not in the tree");
    }

    public static TaffyError invalidParentNode(NodeId node) {
        return new TaffyError("Parent node " + node + " is not in the tree");
    }

    public static TaffyError invalidChildNode(NodeId node) {
        return new TaffyError("Child node " + node + " is not in the tree");
    }

    public static TaffyError childIndexOutOfBounds(NodeId parent, int childIndex, int childCount) {
        return new TaffyError(
            "Index " + childIndex + " should be < child_count (" + childCount + ") for parent node " + parent
        );
    }
}
