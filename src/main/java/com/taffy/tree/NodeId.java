package com.taffy.tree;

public record NodeId(int index) {
    @Override
    public String toString() {
        return "Node" + index;
    }
}
