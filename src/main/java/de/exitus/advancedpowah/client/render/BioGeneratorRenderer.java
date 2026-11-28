package de.exitus.advancedpowah.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import de.exitus.advancedpowah.AdvancedPowah;
import de.exitus.advancedpowah.generator.BioGeneratorBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class BioGeneratorRenderer implements BlockEntityRenderer<BioGeneratorBlockEntity, BioGeneratorRendererState> {
    private static final SpriteId BIOMASS = new SpriteId(TextureAtlas.LOCATION_BLOCKS, AdvancedPowah.id("block/bio_gen_fill"));
    private static final float MIN = 3.0F / 16.0F;
    private static final float MAX = 13.0F / 16.0F;
    private static final float EMPTY_HEIGHT = 4.0F / 16.0F;
    private static final float FULL_HEIGHT = 15.0F / 16.0F;

    private final SpriteGetter sprites;

    public BioGeneratorRenderer(BlockEntityRendererProvider.Context context) {
        this.sprites = context.sprites();
    }

    @Override
    public BioGeneratorRendererState createRenderState() {
        return new BioGeneratorRendererState();
    }

    @Override
    public void extractRenderState(BioGeneratorBlockEntity blockEntity, BioGeneratorRendererState state, float partialTicks, Vec3 cameraPosition,
            ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(blockEntity, state, partialTicks, cameraPosition, breakProgress);
        state.fill = blockEntity.getFuelLevel();
    }

    @Override
    public void submit(BioGeneratorRendererState state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.fill <= 0.0F) {
            return;
        }
        TextureAtlasSprite sprite = this.sprites.get(BIOMASS);
        float y = EMPTY_HEIGHT + (FULL_HEIGHT - EMPTY_HEIGHT) * Math.min(1.0F, state.fill);
        float du = sprite.getU1() - sprite.getU0();
        float dv = sprite.getV1() - sprite.getV0();
        float u0 = sprite.getU0() + du * MIN;
        float u1 = sprite.getU0() + du * MAX;
        float v0 = sprite.getV0() + dv * MIN;
        float v1 = sprite.getV0() + dv * MAX;
        int light = state.lightCoords;
        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.text(sprite.atlasLocation()), (pose, buffer) -> {
            buffer.addVertex(pose.pose(), MIN, y, MAX).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u0, v1).setLight(light);
            buffer.addVertex(pose.pose(), MAX, y, MAX).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u1, v1).setLight(light);
            buffer.addVertex(pose.pose(), MAX, y, MIN).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u1, v0).setLight(light);
            buffer.addVertex(pose.pose(), MIN, y, MIN).setColor(1.0F, 1.0F, 1.0F, 1.0F).setUv(u0, v0).setLight(light);
        });
    }
}
