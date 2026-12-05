package com.huziyang520.studybound;

import java.util.List;

/**
 * Geography (Solar System) knowledge nodes. Order is from the Sun outward and also drives the
 * orbit radius used by both the collection board and the interactive system page.
 */
public final class GeographyNodes {

    public record Node(String id, double orbit, String color) {
    }

    /**
     * Sun-first order. New bodies are appended so existing saved slot indexes stay valid; the board
     * and the 3D page place them by their own layout data, not by list order.
     */
    public static final List<Node> ALL = List.of(
            new Node("sun", 0.00, "#ffcf4d"),
            new Node("mercury", 0.22, "#b8b0a6"),
            new Node("venus", 0.31, "#e8c07a"),
            new Node("earth", 0.42, "#5fa8e8"),
            new Node("mars", 0.53, "#e0794f"),
            new Node("jupiter", 0.68, "#d8a878"),
            new Node("saturn", 0.80, "#e6d59a"),
            new Node("uranus", 0.90, "#9fd8e0"),
            new Node("neptune", 0.99, "#6f86e8"),
            new Node("moon", 0.42, "#c9c6c0"));

    private GeographyNodes() {
    }

    public static Node byId(String id) {
        for (Node node : ALL) {
            if (node.id().equals(id)) {
                return node;
            }
        }
        return null;
    }

    public static boolean contains(String id) {
        return byId(id) != null;
    }

    public static String displayKey(String id) {
        return "studybound.node.geography." + id;
    }
}
