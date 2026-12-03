package ru.cucumber.prediction;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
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

        float tickDelta = mc.getDeltaTracker()
                .getGameTimeDeltaPartialTick(false);

        Vec3 camera = mc.gameRenderer.getMainCamera().position();

        MultiBufferSource buffers = context.consumers();
        VertexConsumer lines = buffers.getBuffer(RenderTypes.lines());
        Matrix4f matrix = context.matrices().last().pose();

        // Предикт предмета в руке
        ItemStack held = mc.player.getMainHandItem();

        int heldKind = heldKind(held);

        if (heldKind < 0) {
            held = mc.player.getOffhandItem();
            heldKind = heldKind(held);
        }

        if (heldKind >= 0 && enabled(heldKind)) {
            Vec3 direction = mc.player.getViewVector(tickDelta);
            Vec3 start = mc.player.getEyePosition(tickDelta)
                    .add(direction.scale(0.2));

            double speed;
            double gravity;

            switch (heldKind) {
                case 0 -> {
                    speed = 1.5;
                    gravity = 0.03;
                }
                case 1 -> {
                    speed = 1.5;
                    gravity = 0.03;
                }
                case 2 -> {
                    speed = 0.5;
                    gravity = 0.05;
                }
                case 3 -> {
                    speed = held.is(Items.CROSSBOW) ? 3.15 : 3.0;
                    gravity = 0.05;
                }
                default -> {
                    speed = 1.5;
                    gravity = 0.03;
                }
            }

            drawTrajectory(
                    mc.level,
                    mc.player,
                    lines,
                    matrix,
                    camera,
                    start,
                    direction.scale(speed),
                    gravity
            );
        }

        // Уже летящие снаряды
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof Projectile projectile)) continue;
if (projectile.isRemoved()) continue;

            int kind = projectileKind(projectile);

            if (kind < 0 || !enabled(kind)) continue;

            // Убираем остановившиеся стрелы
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

            double gravity = kind == 2 || kind == 3 ? 0.05 : 0.03;

            drawTrajectory(
                    mc.level,
                    projectile,
                    lines,
                    matrix,
                    camera,
                    projectile.position(),
                    projectile.getDeltaMovement(),
                    gravity
            );
        }
    }

    private static void drawTrajectory(
            net.minecraft.world.level.Level level,
            Entity collisionEntity,
            VertexConsumer lines,
            Matrix4f matrix,
            Vec3 camera,
            Vec3 start,
            Vec3 initialVelocity,
            double gravity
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
                    lines, matrix,
                    previous, next, camera,
                    r, g, b
            );

            boolean finished =
                    hit.getType() != HitResult.Type.MISS
                    || travelled >= PredictionSettings.range;

            if (finished) {
                if (PredictionSettings.landingMarker) {
                    drawSphere(
                            lines,
                            matrix,
                            next,
                            camera,
                            PredictionSettings.markerSize,
                            r, g, b
                    );
                }
                break;
            }

            previous = next;
            pos = next;
            velocity = velocity.scale(0.99)
                    .add(0, -gravity, 0);
        }
    }

    private static void drawSphere(
            VertexConsumer lines,
            Matrix4f matrix,
            Vec3 center,
            Vec3 camera,
            double radius,
            float r,
            float g,
            float b
    ) {
        int segments = 24;

        for (int plane = 0; plane < 3; plane++) {
            for (int i = 0; i < segments; i++) {
                double a1 = Math.PI * 2 * i / segments;
                double a2 = Math.PI * 2 * (i + 1) / segments;

                Vec3 p1;
                Vec3 p2;

                if (plane == 0) {
p1 = center.add(
                            Math.cos(a1) * radius,
                            Math.sin(a1) * radius, 0);
                    p2 = center.add(
                            Math.cos(a2) * radius,
                            Math.sin(a2) * radius, 0);
                } else if (plane == 1) {
                    p1 = center.add(
                            Math.cos(a1) * radius, 0,
                            Math.sin(a1) * radius);
                    p2 = center.add(
                            Math.cos(a2) * radius, 0,
                            Math.sin(a2) * radius);
                } else {
                    p1 = center.add(
                            0, Math.cos(a1) * radius,
                            Math.sin(a1) * radius);
                    p2 = center.add(
                            0, Math.cos(a2) * radius,
                            Math.sin(a2) * radius);
                }

                addLine(lines, matrix, p1, p2, camera, r, g, b);
            }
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
        float width = PredictionSettings.lineWidth;

        lines.addVertex(
                matrix,
                (float) (from.x - camera.x),
                (float) (from.y - camera.y),
                (float) (from.z - camera.z)
        ).setColor(r, g, b, 1.0f)
         .setNormal(0, 1, 0)
         .setLineWidth(width);

        lines.addVertex(
                matrix,
                (float) (to.x - camera.x),
                (float) (to.y - camera.y),
                (float) (to.z - camera.z)
        ).setColor(r, g, b, 1.0f)
         .setNormal(0, 1, 0)
         .setLineWidth(width);
    }

    private static int heldKind(ItemStack stack) {
        if (stack.is(Items.ENDER_PEARL)) return 0;
        if (stack.is(Items.SNOWBALL)) return 1;

        if (stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION)) return 2;

        if (stack.is(Items.BOW)
                || stack.is(Items.CROSSBOW)) return 3;

        return -1;
    }

    private static int projectileKind(Projectile p) {
        if (p.getType() == net.minecraft.world.entity.EntityType.ENDER_PEARL) return 0;
        if (p.getType() == net.minecraft.world.entity.EntityType.SNOWBALL) return 1;

        if (p.getType() == net.minecraft.world.entity.EntityType.SPLASH_POTION
                || p.getType() == net.minecraft.world.entity.EntityType.LINGERING_POTION) {
            return 2;
        }

        if (p.getType() == net.minecraft.world.entity.EntityType.ARROW
                || p.getType() == net.minecraft.world.entity.EntityType.SPECTRAL_ARROW
                || p.getType() == net.minecraft.world.entity.EntityType.TRIDENT) {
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
