package dev.chaosclient.morph.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.chaosclient.morph.animation.BedrockAnimationLoader;
import dev.chaosclient.morph.geometry.BedrockGeometry;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class BedrockGeometryRenderer {
    private BedrockGeometryRenderer() {
    }

    public static void submit(BedrockGeometry geometry, Identifier texture, PoseStack poseStack,
                              SubmitNodeCollector collector, int light) {
        submit(geometry, texture, poseStack, collector, light, null, 0);
    }

    public static void submit(BedrockGeometry geometry, Identifier texture, PoseStack poseStack,
                              SubmitNodeCollector collector, int light,
                              BedrockAnimationLoader.Clip animation, float elapsedSeconds) {
        Map<String, List<BedrockGeometry.Bone>> children = new HashMap<>();
        List<BedrockGeometry.Bone> roots = new ArrayList<>();
        for (BedrockGeometry.Bone bone : geometry.bones()) {
            if (bone.parent() == null) roots.add(bone);
            else children.computeIfAbsent(bone.parent(), ignored -> new ArrayList<>()).add(bone);
        }

        poseStack.pushPose();
        // Bedrock geometry grows upward from the feet; Minecraft model space grows downward.
        poseStack.translate(0.0, 1.5, 0.0);
        RenderType renderType = RenderTypes.entityCutout(texture);
        for (BedrockGeometry.Bone root : roots) {
            submitBone(root, BedrockGeometry.Vec3.ZERO, children, geometry, poseStack, collector, renderType, light, animation, elapsedSeconds);
        }
        poseStack.popPose();
    }

    private static void submitBone(BedrockGeometry.Bone bone, BedrockGeometry.Vec3 parentPivot,
                                   Map<String, List<BedrockGeometry.Bone>> children,
                                   BedrockGeometry geometry, PoseStack poseStack,
                                   SubmitNodeCollector collector, RenderType renderType, int light,
                                   BedrockAnimationLoader.Clip animation, float elapsedSeconds) {
        BedrockGeometry.Vec3 pivot = bone.pivot();
        poseStack.pushPose();
        poseStack.translate(
                (pivot.x() - parentPivot.x()) / 16.0,
                -(pivot.y() - parentPivot.y()) / 16.0,
                (pivot.z() - parentPivot.z()) / 16.0
        );
        rotate(poseStack, bone.rotation());
        if (animation != null) {
            BedrockAnimationLoader.Pose animated = animation.sample(bone.name(), elapsedSeconds);
            BedrockAnimationLoader.Vec3 position = animated.position();
            BedrockAnimationLoader.Vec3 scale = animated.scale();
            poseStack.translate(position.x() / 16.0, -position.y() / 16.0, position.z() / 16.0);
            rotate(poseStack, new BedrockGeometry.Vec3(
                    animated.rotation().x(), animated.rotation().y(), animated.rotation().z()));
            poseStack.scale(scale.x(), scale.y(), scale.z());
        }

        for (BedrockGeometry.Cube cube : bone.cubes()) {
            submitCube(cube, pivot, bone.inflate(), bone.mirror(), geometry, poseStack, collector, renderType, light);
        }

        for (BedrockGeometry.Bone child : children.getOrDefault(bone.name(), List.of())) {
            submitBone(child, pivot, children, geometry, poseStack, collector, renderType, light, animation, elapsedSeconds);
        }
        poseStack.popPose();
    }

    private static void submitCube(BedrockGeometry.Cube cube, BedrockGeometry.Vec3 bonePivot,
                                   float boneInflate, boolean boneMirror, BedrockGeometry geometry,
                                   PoseStack poseStack, SubmitNodeCollector collector,
                                   RenderType renderType, int light) {
        BedrockGeometry.Vec3 cubePivot = cube.pivot();
        double px = (cubePivot.x() - bonePivot.x()) / 16.0;
        double py = -(cubePivot.y() - bonePivot.y()) / 16.0;
        double pz = (cubePivot.z() - bonePivot.z()) / 16.0;

        poseStack.pushPose();
        if (cube.rotation().x() != 0 || cube.rotation().y() != 0 || cube.rotation().z() != 0) {
            poseStack.translate(px, py, pz);
            rotate(poseStack, cube.rotation());
            poseStack.translate(-px, -py, -pz);
        }

        float inflate = cube.inflate() + boneInflate;
        float x0 = (cube.origin().x() - bonePivot.x() - inflate) / 16.0f;
        float x1 = (cube.origin().x() + cube.size().x() - bonePivot.x() + inflate) / 16.0f;
        float y0 = (bonePivot.y() - cube.origin().y() - cube.size().y() - inflate) / 16.0f;
        float y1 = (bonePivot.y() - cube.origin().y() + inflate) / 16.0f;
        float z0 = (cube.origin().z() - bonePivot.z() - inflate) / 16.0f;
        float z1 = (cube.origin().z() + cube.size().z() - bonePivot.z() + inflate) / 16.0f;

        Map<String, BedrockGeometry.FaceUv> uv = cube.faceUv();
        BedrockGeometry.FaceUv box = uv.get("box");
        FaceUvSet faces = box == null
                ? explicitFaces(uv, geometry, cube)
                : boxFaces(box, cube.size());
        boolean mirror = cube.mirror() || boneMirror;

        submitFace(new float[][]{
                {x0,y0,z0},{x0,y1,z0},{x1,y1,z0},{x1,y0,z0}
        }, new float[]{0,0,-1}, faces.north(), new int[]{0,3,2,1}, geometry, mirror, poseStack, collector, renderType, light);
        submitFace(new float[][]{
                {x1,y0,z1},{x1,y1,z1},{x0,y1,z1},{x0,y0,z1}
        }, new float[]{0,0,1}, faces.south(), new int[]{1,2,3,0}, geometry, mirror, poseStack, collector, renderType, light);
        submitFace(new float[][]{
                {x0,y0,z1},{x0,y1,z1},{x0,y1,z0},{x0,y0,z0}
        }, new float[]{-1,0,0}, faces.west(), new int[]{0,3,2,1}, geometry, mirror, poseStack, collector, renderType, light);
        submitFace(new float[][]{
                {x1,y0,z0},{x1,y1,z0},{x1,y1,z1},{x1,y0,z1}
        }, new float[]{1,0,0}, faces.east(), new int[]{0,3,2,1}, geometry, mirror, poseStack, collector, renderType, light);
        submitFace(new float[][]{
                {x0,y0,z0},{x1,y0,z0},{x1,y0,z1},{x0,y0,z1}
        }, new float[]{0,-1,0}, faces.up(), new int[]{0,1,2,3}, geometry, mirror, poseStack, collector, renderType, light);
        submitFace(new float[][]{
                {x0,y1,z1},{x1,y1,z1},{x1,y1,z0},{x0,y1,z0}
        }, new float[]{0,1,0}, faces.down(), new int[]{0,1,2,3}, geometry, mirror, poseStack, collector, renderType, light);
        poseStack.popPose();
    }

    private static FaceUvSet explicitFaces(Map<String, BedrockGeometry.FaceUv> source,
                                           BedrockGeometry geometry, BedrockGeometry.Cube cube) {
        float x = cube.size().x(), y = cube.size().y(), z = cube.size().z();
        return new FaceUvSet(
                source.getOrDefault("north", new BedrockGeometry.FaceUv(0,0,x,y,0)),
                source.getOrDefault("south", new BedrockGeometry.FaceUv(0,0,x,y,0)),
                source.getOrDefault("west", new BedrockGeometry.FaceUv(0,0,z,y,0)),
                source.getOrDefault("east", new BedrockGeometry.FaceUv(0,0,z,y,0)),
                source.getOrDefault("up", new BedrockGeometry.FaceUv(0,0,x,z,0)),
                source.getOrDefault("down", new BedrockGeometry.FaceUv(0,0,x,z,0))
        );
    }

    private static FaceUvSet boxFaces(BedrockGeometry.FaceUv box, BedrockGeometry.Vec3 size) {
        float u = box.u(), v = box.v(), x = size.x(), y = size.y(), z = size.z();
        return new FaceUvSet(
                new BedrockGeometry.FaceUv(u + z, v + z, x, y, 0),
                new BedrockGeometry.FaceUv(u + z + x + z, v + z, x, y, 0),
                new BedrockGeometry.FaceUv(u, v + z, z, y, 0),
                new BedrockGeometry.FaceUv(u + z + x, v + z, z, y, 0),
                new BedrockGeometry.FaceUv(u + z, v, x, z, 0),
                new BedrockGeometry.FaceUv(u + z + x, v, x, z, 0)
        );
    }

    private static void submitFace(float[][] vertices, float[] normal,
                                   BedrockGeometry.FaceUv face, int[] uvOrder, BedrockGeometry geometry,
                                   boolean mirror, PoseStack poseStack, SubmitNodeCollector collector,
                                   RenderType renderType, int light) {
        float u0 = face.u() / geometry.textureWidth();
        float v0 = face.v() / geometry.textureHeight();
        float u1 = (face.u() + face.width()) / geometry.textureWidth();
        float v1 = (face.v() + face.height()) / geometry.textureHeight();
        float[][] uv = {{u0,v0},{u1,v0},{u1,v1},{u0,v1}};
        int turns = Math.floorMod(face.rotation() / 90, 4);
        if (mirror) {
            for (float[] pair : uv) pair[0] = u0 + u1 - pair[0];
        }
        if (turns != 0) {
            float[][] rotated = new float[4][2];
            for (int i = 0; i < 4; i++) rotated[i] = uv[(i + turns) % 4].clone();
            uv = rotated;
        }

        final float[][] finalUv = uv;
        collector.submitCustomGeometry(poseStack, renderType, (submittedPose, buffer) -> {
            for (int i = 0; i < 4; i++) {
                buffer.addVertex(submittedPose, vertices[i][0], vertices[i][1], vertices[i][2])
                        .setColor(255, 255, 255, 255)
                        .setUv(finalUv[uvOrder[i]][0], finalUv[uvOrder[i]][1])
                        .setOverlay(OverlayTexture.NO_OVERLAY)
                        .setLight(light)
                        .setNormal(submittedPose, normal[0], normal[1], normal[2]);
            }
        });
    }

    private static void rotate(PoseStack poseStack, BedrockGeometry.Vec3 rotation) {
        if (rotation.z() != 0) poseStack.mulPose(Axis.ZP.rotationDegrees(-rotation.z()));
        if (rotation.y() != 0) poseStack.mulPose(Axis.YP.rotationDegrees(rotation.y()));
        if (rotation.x() != 0) poseStack.mulPose(Axis.XP.rotationDegrees(-rotation.x()));
    }

    private record FaceUvSet(
            BedrockGeometry.FaceUv north,
            BedrockGeometry.FaceUv south,
            BedrockGeometry.FaceUv west,
            BedrockGeometry.FaceUv east,
            BedrockGeometry.FaceUv up,
            BedrockGeometry.FaceUv down
    ) {
    }
}
