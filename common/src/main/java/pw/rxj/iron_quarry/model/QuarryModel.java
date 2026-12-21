package pw.rxj.iron_quarry.model;

import com.mojang.blaze3d.platform.Transparency;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.MaterialBaker;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;
import pw.rxj.iron_quarry.block.QuarryBlock;
import pw.rxj.iron_quarry.machine.MachineConfiguration;
import pw.rxj.iron_quarry.platform.Platform;
import pw.rxj.iron_quarry.render.RenderUtil;
import pw.rxj.iron_quarry.render.ZSprites;
import pw.rxj.iron_quarry.types.Face;
import pw.rxj.iron_quarry.types.IoState;
import pw.rxj.iron_quarry.util.ItemUtil;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Environment(EnvType.CLIENT)
public class QuarryModel implements BlockStateModel {
    private static final CuboidFace.UVs FACE_UVS = new CuboidFace.UVs(0.0F, 0.0F, 16.0F, 16.0F);
    private static final CuboidFace.UVs IO_UVS = new CuboidFace.UVs(4.0F, 4.0F, 12.0F, 12.0F);
    private static final List<CuboidFace.UVs> FRAME_UVS = frameAround(IO_UVS);

    protected final Material.Baked PARTICLE_SPRITE;
    protected final Map<Face, Material.Baked> FACE_SPRITES = new EnumMap<>(Face.class);
    protected final Map<Face, Material.Baked> OPEN_FACE_SPRITES = new EnumMap<>(Face.class);
    protected final Map<IoState, Material.Baked> IO_SPRITES = new EnumMap<>(IoState.class);

    protected QuarryModel(QuarryBlock quarryBlock, ModelBaker baker) {
        MaterialBaker materialBaker = baker.materials();
        ModelDebugName modelSource = () -> BuiltInRegistries.BLOCK.getKey(quarryBlock).toString();

        this.PARTICLE_SPRITE = bakeSprite(materialBaker, ZSprites.Quarry.particlesOf(quarryBlock), modelSource);

        for(Face face : Face.values()) {
            this.FACE_SPRITES.put(face, bakeSprite(materialBaker, ZSprites.Quarry.faceOf(quarryBlock, face, false), modelSource));
            this.OPEN_FACE_SPRITES.put(face, bakeSprite(materialBaker, ZSprites.Quarry.faceOf(quarryBlock, face, true), modelSource));
        }
        for(IoState ioState : IoState.values()) {
            this.IO_SPRITES.put(ioState, bakeSprite(materialBaker, ZSprites.Quarry.ioStateOf(ioState), modelSource));
        }
    }

    public static QuarryModel bake(QuarryBlock quarryBlock, ModelBaker baker) {
        return new QuarryModel(quarryBlock, baker);
    }

    private static Material.Baked bakeSprite(MaterialBaker materialBaker, SpriteId spriteId, ModelDebugName modelSource) {
        return materialBaker.get(new Material(spriteId.texture()), modelSource);
    }

    private static List<CuboidFace.UVs> frameAround(CuboidFace.UVs hole) {
        float[] us = { FACE_UVS.minU(), hole.minU(), hole.maxU(), FACE_UVS.maxU() };
        float[] vs = { FACE_UVS.minV(), hole.minV(), hole.maxV(), FACE_UVS.maxV() };
        List<CuboidFace.UVs> frame = new ArrayList<>();

        for(int row = 0; row < 3; row++) {
            for(int column = 0; column < 3; column++) {
                if(row == 1 && column == 1) continue;

                frame.add(new CuboidFace.UVs(us[column], vs[row], us[column + 1], vs[row + 1]));
            }
        }

        return List.copyOf(frame);
    }

    public List<BakedQuad> getItemQuads(ItemStack stack) {
        List<BakedQuad> quads = new ArrayList<>();

        if(ItemUtil.getBlockOrItem(stack) instanceof QuarryBlock quarryBlock) {
            this.getQuads(Direction.NORTH, quarryBlock.getMachineConfiguration(stack)).forEach(quad -> quads.add(quad.toBakedQuad()));
        }

        return quads;
    }

    public List<RenderUtil.PreviewQuad> getPreviewQuads(ItemStack stack, Direction frontDirection) {
        List<RenderUtil.PreviewQuad> quads = new ArrayList<>();

        if(ItemUtil.getBlockOrItem(stack) instanceof QuarryBlock quarryBlock) {
            quads.addAll(this.getQuads(frontDirection, quarryBlock.getMachineConfiguration(stack)));
        }

        return quads;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {

    }

    @Override
    public Material.Baked particleMaterial() {
        return PARTICLE_SPRITE;
    }

    @Override
    public int materialFlags() {
        return 0;
    }

    protected List<Quad> getQuads(Direction frontDirection, MachineConfiguration configuration){
        List<Quad> quads = new ArrayList<>();

        for(Direction direction : Direction.values()) {
            Face face = Face.from(direction, frontDirection);
            if(face == null) continue;

            IoState ioState = configuration.getIoState(face);

            if(ioState == IoState.BLOCKED) {
                quads.add(Quad.of(direction, FACE_UVS, FACE_SPRITES.get(face)));
                continue;
            }

            for(CuboidFace.UVs frameUvs : FRAME_UVS) {
                quads.add(Quad.of(direction, frameUvs, OPEN_FACE_SPRITES.get(face)));
            }
            quads.add(Quad.of(direction, IO_UVS, IO_SPRITES.get(ioState)));
        }

        return quads;
    }

    public static class Quad implements RenderUtil.PreviewQuad {
        public final Direction direction;
        public final Material.Baked material;
        private final CuboidFace.UVs uvs;
        private final Vector3f[] positions = new Vector3f[4];
        private final float[] us = new float[4];
        private final float[] vs = new float[4];

        private Quad(Direction direction, CuboidFace.UVs uvs, Material.Baked material) {
            this.direction = direction;
            this.material = material;
            this.uvs = new CuboidFace.UVs(uvs.minU() / 16.0F, uvs.minV() / 16.0F, uvs.maxU() / 16.0F, uvs.maxV() / 16.0F);

            this.computePositions();
            this.computeUVs();
        }
        public static Quad of(Direction direction, CuboidFace.UVs uvs, Material.Baked material) {
            return new Quad(direction, uvs, material);
        }

        private void computePositions() {
            float left = this.uvs.minU();
            float bottom = 1.0F - this.uvs.maxV();
            float right = this.uvs.maxU();
            float top = 1.0F - this.uvs.minV();
            float depth = 0.0F;

            switch (this.direction) {
                case UP, DOWN -> {
                    if(this.direction == Direction.UP) {
                        depth = 1.0F - depth;
                        top = 1.0F - top;
                        bottom = 1.0F - bottom;
                    }

                    this.positions[0] = new Vector3f(left, depth, top);
                    this.positions[1] = new Vector3f(left, depth, bottom);
                    this.positions[2] = new Vector3f(right, depth, bottom);
                    this.positions[3] = new Vector3f(right, depth, top);
                }
                case EAST, WEST -> {
                    if(this.direction == Direction.EAST) {
                        depth = 1.0F - depth;
                        left = 1.0F - left;
                        right = 1.0F - right;
                    }

                    this.positions[0] = new Vector3f(depth, top, left);
                    this.positions[1] = new Vector3f(depth, bottom, left);
                    this.positions[2] = new Vector3f(depth, bottom, right);
                    this.positions[3] = new Vector3f(depth, top, right);
                }
                case SOUTH, NORTH -> {
                    if(this.direction == Direction.SOUTH) {
                        depth = 1.0F - depth;
                        left = 1.0F - left;
                        right = 1.0F - right;
                    }

                    this.positions[0] = new Vector3f(1.0F - left, top, depth);
                    this.positions[1] = new Vector3f(1.0F - left, bottom, depth);
                    this.positions[2] = new Vector3f(1.0F - right, bottom, depth);
                    this.positions[3] = new Vector3f(1.0F - right, top, depth);
                }
            }
        }
        private void computeUVs() {
            this.setUV(0, this.uvs.minU(), this.uvs.minV()); //top left
            this.setUV(1, this.uvs.minU(), this.uvs.maxV()); //bottom left
            this.setUV(2, this.uvs.maxU(), this.uvs.maxV()); //bottom right
            this.setUV(3, this.uvs.maxU(), this.uvs.minV()); //top right
        }
        private void setUV(int vertex, float u, float v) {
            this.us[vertex] = this.material.sprite().getU(u);
            this.vs[vertex] = this.material.sprite().getV(v);
        }

        public Direction cullFace() {
            return this.direction;
        }

        public BakedQuad toBakedQuad() {
            long[] packedUVs = new long[4];
            for (int vertex = 0; vertex < 4; vertex++) {
                packedUVs[vertex] = UVPair.pack(this.us[vertex], this.vs[vertex]);
            }

            return Platform.MODEL.createBakedQuad(this.positions, packedUVs, this.direction, BakedQuad.MaterialInfo.of(this.material, this.computeTransparency(), -1, true, 0));
        }
        private Transparency computeTransparency() {
            if(this.material.forceTranslucent()) return Transparency.TRANSLUCENT;

            return this.material.sprite().contents().computeTransparency(this.uvs.minU(), this.uvs.minV(), this.uvs.maxU(), this.uvs.maxV());
        }

        @Override
        public float x(int vertex) {
            return this.positions[vertex].x();
        }
        @Override
        public float y(int vertex) {
            return this.positions[vertex].y();
        }
        @Override
        public float z(int vertex) {
            return this.positions[vertex].z();
        }
        @Override
        public float u(int vertex) {
            return this.us[vertex];
        }
        @Override
        public float v(int vertex) {
            return this.vs[vertex];
        }
        @Override
        public int color(int vertex) {
            return -1;
        }
        @Override
        public boolean diffuseShade() {
            return true;
        }
        @Override
        public Direction lightFace() {
            return this.direction;
        }
    }
}
