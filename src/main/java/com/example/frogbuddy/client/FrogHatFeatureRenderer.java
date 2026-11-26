package com.example.frogbuddy.client;

import com.example.frogbuddy.entity.FrogBuddyEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.FrogEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;

public class FrogHatFeatureRenderer extends FeatureRenderer<FrogBuddyEntity, FrogEntityModel<FrogBuddyEntity>> {
    private static final Identifier TEX = new Identifier("minecraft", "textures/block/white_wool.png");

    public FrogHatFeatureRenderer(FeatureRendererContext<FrogBuddyEntity, FrogEntityModel<FrogBuddyEntity>> ctx) {
        super(ctx);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vcp, int light, FrogBuddyEntity entity,
                       float limbAngle, float limbDistance, float tickDelta, float age, float headYaw, float headPitch) {
        int hat = entity.getHeadHat();
        if (hat == 0) return;
        matrices.push();
        matrices.translate(0, 0.25f, 0.1f);
        Matrix4f m = matrices.peek().getPositionMatrix();
        VertexConsumer vc = vcp.getBuffer(RenderLayer.getEntityCutout(TEX));
        if (hat == 1) { // horns
            box(vc, m, -0.25f, 0.0f, -0.05f, -0.15f, 0.3f, 0.05f, 200, 30, 30, light);
            box(vc, m, 0.15f, 0.0f, -0.05f, 0.25f, 0.3f, 0.05f, 200, 30, 30, light);
        } else if (hat == 2) { // golden crown
            box(vc, m, -0.2f, 0.0f, -0.15f, 0.2f, 0.12f, 0.15f, 240, 200, 60, light);
            for (int i = -1; i <= 1; i++) {
                box(vc, m, i * 0.15f - 0.03f, 0.12f, -0.03f, i * 0.15f + 0.03f, 0.28f, 0.03f, 255, 220, 60, light);
            }
        } else if (hat == 3) { // mushroom
            box(vc, m, -0.25f, 0.0f, -0.25f, 0.25f, 0.2f, 0.25f, 200, 40, 40, light);
        } else if (hat == 4) { // sunglasses
            box(vc, m, -0.3f, 0.05f, -0.28f, 0.3f, 0.15f, -0.22f, 10, 10, 10, light);
        }
        matrices.pop();
    }

    private static void box(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0,
                            float x1, float y1, float z1, int r, int g, int b, int light) {
        int col = (0xFF << 24) | (r << 16) | (g << 8) | b;
        // simple cube (6 quads)
        quad(vc, m, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, col, light);
        quad(vc, m, x0, y0, z0, x0, y0, z1, x1, y0, z1, x1, y0, z0, col, light);
        quad(vc, m, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, col, light);
        quad(vc, m, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0, col, light);
        quad(vc, m, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1, col, light);
        quad(vc, m, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, col, light);
    }

    private static void quad(VertexConsumer vc, Matrix4f m, float x0, float y0, float z0,
                             float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, int col, int light) {
        vc.vertex(m, x0, y0, z0).color(col).texture(0, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).next();
        vc.vertex(m, x1, y1, z1).color(col).texture(1, 1).overlay(OverlayTexture.DEFAULT_UV).light(light).next();
        vc.vertex(m, x2, y2, z2).color(col).texture(1, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).next();
        vc.vertex(m, x3, y3, z3).color(col).texture(0, 0).overlay(OverlayTexture.DEFAULT_UV).light(light).next();
    }
}
