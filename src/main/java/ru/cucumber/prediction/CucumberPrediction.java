package ru.cucumber.prediction;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;

public class CucumberPrediction implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        KeyMapping openMenuKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping(
                        "key.cucumber_prediction.open_menu",
                        GLFW.GLFW_KEY_RIGHT_SHIFT,
                        KeyMapping.Category.MISC
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new PredictionConfigScreen());
                }
            }
        });

        WorldRenderEvents.AFTER_ENTITIES.register(CucumberPrediction::drawAll);
    }

    private static void drawAll(
            net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext context
    ) {
        Minecraft mc = Minecraft.getInstance();

        if (mc.level == null || mc.player == null) return;

        Vec3 camera = mc.gameRenderer.getMainCamera().position();
        MultiBufferSource buffers = context.consumers();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
        Matrix4f matrix = context.matrices().last().pose();

        // Предсказание жемчуга ДО броска
        boolean holdingPearl =
                mc.player.getMainHandItem().is(Items.ENDER_PEARL)
                || mc.player.getOffhandItem().is(Items.ENDER_PEARL);

        if (holdingPearl && PredictionSettings.enderPearls) {
            Vec3 look = mc.player.getLookAngle();
            Vec3 start = mc.player.getEyePosition().add(look.scale(0.2));
            Vec3 velocity = look.scale(1.5);

            drawTrajectory(
                    mc.level, mc.player, lines, matrix, camera,
                    start, velocity, 0.03, 0.99
            );
        }

        // Предсказание уже летящих снарядов
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Projectile projectile)) continue;
            if (projectile.isRemoved()) continue;

            int kind = kind(projectile);

            if (kind < 0 || !enabled(kind)) continue;

            // Не рисуем застрявшие или остановившиеся стрелы
            if (kind == 3 &&
                    projectile.getDeltaMovement().lengthSqr() < 1.0E-7) {
                continue;
            }

            Entity owner = projectile.getOwner();

            boolean ownedByMe = owner == mc.player;
            boolean ownedByOtherPlayer =
                    owner instanceof net.minecraft.world.entity.player.Player
                    && owner != mc.player;

            if (!ownedByMe &&
                    !(PredictionSettings.otherPlayers && ownedByOtherPlayer)) {
                continue;
            }

            double gravity =
                    projectile.getType() == EntityType.ARROW
                    || projectile.getType() == EntityType.SPECTRAL_ARROW
|| projectile.getType() == EntityType.TRIDENT
                    || projectile.getType() == EntityType.SPLASH_POTION
                    || projectile.getType() == EntityType.LINGERING_POTION
                    ? 0.05 : 0.03;

            drawTrajectory(
                    mc.level, projectile, lines, matrix, camera,
                    projectile.position(),
                    projectile.getDeltaMovement(),
                    gravity, 0.99
            );
        }
    }

    private static void drawTrajectory(
            Level level,
            Entity collisionEntity,
            VertexConsumer lines,
            Matrix4f matrix,
            Vec3 camera,
            Vec3 start,
            Vec3 initialVelocity,
            double gravity,
            double drag
    ) {
        Vec3 pos = start;
        Vec3 velocity = initialVelocity;
        Vec3 previous = pos;

        int maxSteps = PredictionSettings.range * 4;
        double travelled = 0.0;

        for (int i = 0; i < maxSteps; i++) {
            Vec3 next = pos.add(velocity);

            BlockHitResult hit = level.clip(
                    new ClipContext(
                            pos,
                            next,
                            ClipContext.Block.COLLIDER,
                            ClipContext.Fluid.NONE,
                            collisionEntity
                    )
            );

            if (hit.getType() != HitResult.Type.MISS) {
                next = hit.getLocation();
            }

            travelled += previous.distanceTo(next);

            float progress = (float) i / Math.max(1, maxSteps - 1);
            int color = PredictionSettings.colorAt(progress);

            float r = ((color >> 16) & 255) / 255.0f;
            float g = ((color >> 8) & 255) / 255.0f;
            float b = (color & 255) / 255.0f;

            addLine(
                    lines, matrix, previous, next,
                    camera, r, g, b
            );

            if (hit.getType() != HitResult.Type.MISS
                    || travelled >= PredictionSettings.range) {

                double s = 0.12;

                addLine(lines, matrix,
                        next.add(-s, 0, 0), next.add(s, 0, 0),
                        camera, r, g, b);

                addLine(lines, matrix,
                        next.add(0, -s, 0), next.add(0, s, 0),
                        camera, r, g, b);

                addLine(lines, matrix,
                        next.add(0, 0, -s), next.add(0, 0, s),
                        camera, r, g, b);

                break;
            }

            previous = next;
            pos = next;
            velocity = velocity.scale(drag).add(0, -gravity, 0);
        }
    }

    private static void addLine(
            VertexConsumer lines,
            Matrix4f matrix,
            Vec3 from,
            Vec3 to,
            Vec3 camera,
            float r,
            float g,
            float b
    ) {
        lines.addVertex(
                matrix,
                (float) (from.x - camera.x),
                (float) (from.y - camera.y),
                (float) (from.z - camera.z)
        ).setColor(r, g, b, 1.0f)
         .setNormal(0, 1, 0)
         .setLineWidth(1.0f);

        lines.addVertex(
                matrix,
                (float) (to.x - camera.x),
                (float) (to.y - camera.y),
                (float) (to.z - camera.z)
        ).setColor(r, g, b, 1.0f)
         .setNormal(0, 1, 0)
         .setLineWidth(1.0f);
    }

    private static int kind(Projectile p) {
        if (p.getType() == EntityType.ENDER_PEARL) return 0;
        if (p.getType() == EntityType.SNOWBALL) return 1;

        if (p.getType() == EntityType.SPLASH_POTION
                || p.getType() == EntityType.LINGERING_POTION) {
            return 2;
        }

        if (p.getType() == EntityType.ARROW
                || p.getType() == EntityType.SPECTRAL_ARROW
                || p.getType() == EntityType.TRIDENT) {
return 3;
        }

        return -1;
    }

    private static boolean enabled(int kind) {
        return switch (kind) {
            case 0 -> PredictionSettings.enderPearls;
            case 1 -> PredictionSettings.snowballs;
            case 2 -> PredictionSettings.potions;
            case 3 -> PredictionSettings.arrows;
            default -> false;
        };
    }
}
