package com.huziyang520.studybound.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.function.Consumer;

/**
 * Renders a knowledge fragment as a slowly rotating uv-sphere with an optional ring.
 * Used through the 26.x {@code minecraft:special} item model type.
 */
public final class PlanetSpecialRenderer implements NoDataSpecialModelRenderer {

    private static final float SPHERE_RADIUS = 0.40f;
    private static final int LONGITUDES = 24;
    private static final int LATITUDES = 12;
    private static final int RING_SEGMENTS = 48;
    private static final float RING_INNER = 0.55f;
    private static final float RING_OUTER = 0.82f;

    private final String planet;
    private final RenderType bodyType;
    private final RenderType ringType;
    private final float tiltDegrees;
    private final double rotationDays;
    private final boolean hasRing;

    private PlanetSpecialRenderer(String planet) {
        Visuals visuals = Visuals.of(planet);
        this.planet = planet;
        this.tiltDegrees = visuals.tiltDegrees();
        this.rotationDays = visuals.rotationDays();
        this.hasRing = visuals.ring();
        Identifier body = Identifier.fromNamespaceAndPath("studybound", "textures/entity/planet/" + planet + ".png");
        this.bodyType = "sun".equals(planet)
                ? RenderTypes.entityTranslucentEmissive(body)
                : RenderTypes.entitySolid(body);
        this.ringType = hasRing
                ? RenderTypes.entityTranslucent(Identifier.fromNamespaceAndPath("studybound",
                "textures/entity/planet/ring_" + planet + ".png"))
                : null;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        double speed = 1.2 / Math.pow(Math.abs(rotationDays), 0.35);
        if (rotationDays < 0) {
            speed = -speed;
        }
        double angle = (System.currentTimeMillis() / 1000.0) * speed % (Math.PI * 2.0);

        poseStack.pushPose();
        poseStack.translate(0.5f, 0.5f, 0.5f);
        poseStack.mulPose(new Quaternionf().rotateZ((float) Math.toRadians(tiltDegrees)));
        poseStack.mulPose(new Quaternionf().rotateY((float) angle));

        submitSphere(poseStack, collector, light, overlay);
        if (hasRing) {
            submitRing(poseStack, collector, light, overlay);
        }

        poseStack.popPose();
    }

    private void submitSphere(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
        collector.submitCustomGeometry(poseStack, bodyType, (pose, buffer) -> {
            for (int lat = 0; lat < LATITUDES; lat++) {
                double lat0 = -Math.PI / 2.0 + Math.PI * lat / LATITUDES;
                double lat1 = -Math.PI / 2.0 + Math.PI * (lat + 1) / LATITUDES;
                for (int lon = 0; lon < LONGITUDES; lon++) {
                    double lon0 = Math.PI * 2.0 * lon / LONGITUDES;
                    double lon1 = Math.PI * 2.0 * (lon + 1) / LONGITUDES;
                    addSphereQuad(pose, buffer, lat0, lat1, lon0, lon1, light, overlay);
                }
            }
        });
    }

    private void addSphereQuad(PoseStack.Pose pose, VertexConsumer buffer,
                               double lat0, double lat1, double lon0, double lon1,
                               int light, int overlay) {
        float[] p00 = spherePoint(lat0, lon0);
        float[] p01 = spherePoint(lat0, lon1);
        float[] p11 = spherePoint(lat1, lon1);
        float[] p10 = spherePoint(lat1, lon0);
        float u0 = (float) (lon0 / (Math.PI * 2.0));
        float u1 = (float) (lon1 / (Math.PI * 2.0));
        float v0 = (float) (1.0 - (lat0 + Math.PI / 2.0) / Math.PI);
        float v1 = (float) (1.0 - (lat1 + Math.PI / 2.0) / Math.PI);

        vertex(pose, buffer, p00, u0, v0, light, overlay);
        vertex(pose, buffer, p01, u1, v0, light, overlay);
        vertex(pose, buffer, p11, u1, v1, light, overlay);
        vertex(pose, buffer, p10, u0, v1, light, overlay);

        // The second winding keeps the sphere visible when culling is enabled.
        vertex(pose, buffer, p10, u0, v1, light, overlay);
        vertex(pose, buffer, p11, u1, v1, light, overlay);
        vertex(pose, buffer, p01, u1, v0, light, overlay);
        vertex(pose, buffer, p00, u0, v0, light, overlay);
    }

    private static float[] spherePoint(double lat, double lon) {
        double cl = Math.cos(lat);
        return new float[]{
                (float) (SPHERE_RADIUS * cl * Math.cos(lon)),
                (float) (SPHERE_RADIUS * Math.sin(lat)),
                (float) (SPHERE_RADIUS * cl * Math.sin(lon))
        };
    }

    private void vertex(PoseStack.Pose pose, VertexConsumer buffer, float[] position,
                        float u, float v, int light, int overlay) {
        float nx = position[0] / SPHERE_RADIUS;
        float ny = position[1] / SPHERE_RADIUS;
        float nz = position[2] / SPHERE_RADIUS;
        float dot = nx * 0.42f + ny * 0.76f + nz * 0.50f;
        float shade = 0.48f + 0.52f * Math.max(0.0f, dot);
        if ("sun".equals(planet)) {
            shade = 1.0f;
        }
        int value = Math.max(0, Math.min(255, Math.round(shade * 255.0f)));
        buffer.addVertex(pose, position[0], position[1], position[2])
                .setColor(value, value, value, 255)
                .setUv(u, v)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
    }

    private void submitRing(PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
        collector.submitCustomGeometry(poseStack, ringType, (pose, buffer) -> {
            for (int i = 0; i < RING_SEGMENTS; i++) {
                double a0 = Math.PI * 2.0 * i / RING_SEGMENTS;
                double a1 = Math.PI * 2.0 * (i + 1) / RING_SEGMENTS;
                float[] inner0 = ringPoint(RING_INNER, a0);
                float[] inner1 = ringPoint(RING_INNER, a1);
                float[] outer1 = ringPoint(RING_OUTER, a1);
                float[] outer0 = ringPoint(RING_OUTER, a0);
                ringVertex(pose, buffer, inner0, 0.0f, light, overlay);
                ringVertex(pose, buffer, inner1, 0.0f, light, overlay);
                ringVertex(pose, buffer, outer1, 1.0f, light, overlay);
                ringVertex(pose, buffer, outer0, 1.0f, light, overlay);

                ringVertex(pose, buffer, outer0, 1.0f, light, overlay);
                ringVertex(pose, buffer, outer1, 1.0f, light, overlay);
                ringVertex(pose, buffer, inner1, 0.0f, light, overlay);
                ringVertex(pose, buffer, inner0, 0.0f, light, overlay);
            }
        });
    }

    private static float[] ringPoint(float radius, double angle) {
        return new float[]{(float) (radius * Math.cos(angle)), 0.0f, (float) (radius * Math.sin(angle))};
    }

    private static void ringVertex(PoseStack.Pose pose, VertexConsumer buffer, float[] position, float u,
                                   int light, int overlay) {
        buffer.addVertex(pose, position[0], position[1], position[2])
                .setColor(255, 255, 255, 255)
                .setUv(u, 0.5f)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, 0.0f, 1.0f, 0.0f);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> consumer) {
        float extent = hasRing ? RING_OUTER : SPHERE_RADIUS;
        consumer.accept(new Vector3f(0.5f - extent, 0.5f - SPHERE_RADIUS, 0.5f - extent));
        consumer.accept(new Vector3f(0.5f + extent, 0.5f + SPHERE_RADIUS, 0.5f + extent));
    }

    public record Unbaked(String planet) implements NoDataSpecialModelRenderer.Unbaked {

        public static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(instance ->
                instance.group(Codec.STRING.fieldOf("planet").forGetter(Unbaked::planet))
                        .apply(instance, Unbaked::new));

        @Override
        public MapCodec<? extends NoDataSpecialModelRenderer.Unbaked> type() {
            return CODEC;
        }

        @Override
        public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext context) {
            return new PlanetSpecialRenderer(planet);
        }
    }

    private record Visuals(double rotationDays, float tiltDegrees, boolean ring) {
        private static Visuals of(String planet) {
            return switch (planet) {
                case "sun" -> new Visuals(25.0, 7.25f, false);
                case "mercury" -> new Visuals(58.6, 0.03f, false);
                case "venus" -> new Visuals(-243.0, 177.4f, false);
                case "earth" -> new Visuals(1.0, 23.4f, false);
                case "moon" -> new Visuals(27.3, 6.7f, false);
                case "mars" -> new Visuals(1.03, 25.2f, false);
                case "jupiter" -> new Visuals(0.41, 3.1f, false);
                case "saturn" -> new Visuals(0.44, 26.7f, true);
                case "uranus" -> new Visuals(-0.72, 97.8f, true);
                case "neptune" -> new Visuals(0.67, 28.3f, false);
                default -> new Visuals(1.0, 0.0f, false);
            };
        }
    }
}
