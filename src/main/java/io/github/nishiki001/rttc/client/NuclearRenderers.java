package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlock;
import io.github.nishiki001.rttc.content.nuclear.ReactorBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.ReactorCore;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlock;
import io.github.nishiki001.rttc.content.nuclear.SteamTurbineBlockEntity;
import io.github.nishiki001.rttc.content.nuclear.TurbineRotor;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** What one sees through the glass of a reactor and a steam turbine. */
final class NuclearRenderers {
    static final ModelResourceLocation FUEL_ROD = model("reactor_fuel_rod"), CHANNEL = model("reactor_channel"), REFLECTOR = model("reactor_reflector"), BRONZE_BLADES = model("bronze_turbine_blades"),
            STEEL_BLADES = model("steel_turbine_blades"), TITANIUM_BLADES = model("titanium_turbine_blades");

    private NuclearRenderers() {}

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/" + name));
    }

    /** The parts stand in the core as they are on the screen, and the rods glow while it runs. */
    static final class Reactor extends MovingPartRenderer<ReactorBlockEntity> {
        Reactor(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(ReactorBlockEntity reactor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            Direction facing = facing(reactor.getBlockState());
            int width = reactor.width(), half = ReactorCore.WIDTH / 2;
            float distance = (width - 2.2F) / width, thick = Math.min(1, distance * 2.4F); // so that they fit between the walls
            BlockPos middle = ReactorBlock.middle(reactor.getBlockState(), reactor.getBlockPos(), width);
            int inside = LevelRenderer.getLightColor(reactor.getLevel(), middle);
            boolean lit = reactor.getBlockState().getValue(ReactorBlock.LIT);
            pose.pushPose();
            toFront(facing, pose);
            for (int i = 0; i < ReactorCore.SIZE; i++) {
                ReactorCore.Part part = reactor.core().part(i);
                if (part == ReactorCore.Part.NONE) {
                    continue;
                }
                ModelResourceLocation model = part == ReactorCore.Part.FUEL_ROD ? FUEL_ROD : part == ReactorCore.Part.CHANNEL ? CHANNEL : REFLECTOR;
                int brightness = lit && part == ReactorCore.Part.FUEL_ROD ? LightTexture.FULL_BRIGHT : inside;
                pose.pushPose();
                pose.translate(distance * (half - i % ReactorCore.WIDTH), 0, width / 2 + distance * (half - i / ReactorCore.WIDTH));
                pose.scale(thick, 1, thick);
                for (int y = 0; y < width / 2; y++) {
                    draw(model, pose, buffers, brightness, overlay);
                    pose.translate(0, 1, 0);
                }
                pose.popPose();
            }
            pose.popPose();
        }

        @Override
        public AABB getRenderBoundingBox(ReactorBlockEntity reactor) {
            return new AABB(ReactorBlock.middle(reactor.getBlockState(), reactor.getBlockPos(), reactor.width())).inflate(reactor.width() / 2);
        }
    }

    static final class Turbine extends MovingPartRenderer<SteamTurbineBlockEntity> {
        Turbine(BlockEntityRendererProvider.Context context) {}

        @Override
        public void render(SteamTurbineBlockEntity turbine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            TurbineRotor rotor = turbine.getBlockState().getValue(SteamTurbineBlock.ROTOR);
            if (rotor == TurbineRotor.NONE) {
                return;
            }
            ModelResourceLocation blades = switch (rotor) {
                case BRONZE -> BRONZE_BLADES;
                case STEEL -> STEEL_BLADES;
                default -> TITANIUM_BLADES;
            };
            Direction facing = facing(turbine.getBlockState());
            int inside = LevelRenderer.getLightColor(turbine.getLevel(), turbine.getBlockPos().relative(facing.getOpposite()));
            pose.pushPose();
            toFront(facing, pose);
            pose.mulPose(Axis.ZP.rotationDegrees(turbine.spin.angle(partialTick)));
            for (int i = 0; i < 4; i++) { // two wheels in each block, turned a little
                pose.pushPose();
                pose.translate(0, 0, 1 + i * 0.5F);
                pose.mulPose(Axis.ZP.rotationDegrees(i * 22.5F));
                draw(blades, pose, buffers, inside, overlay);
                pose.mulPose(Axis.ZP.rotationDegrees(45));
                draw(blades, pose, buffers, inside, overlay);
                pose.popPose();
            }
            pose.popPose();
        }

        @Override
        public AABB getRenderBoundingBox(SteamTurbineBlockEntity turbine) {
            return new AABB(turbine.getBlockPos()).inflate(3);
        }
    }
}
