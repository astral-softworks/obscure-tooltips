package dev.obscuria.tooltips.client;

import dev.obscuria.tooltips.client.tooltip.particle.TooltipParticle;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public abstract class ParticleData {

    public final Object source;
    public final float startTime;
    public final Vec2 origin;
    public final Vec2 destination;

    protected ParticleData(Object source, float startTime, Vec2 origin, Vec2 destination) {
        this.source = source;
        this.startTime = startTime;
        this.origin = origin;
        this.destination = destination;
    }

    public ParticleStatus status = ParticleStatus.ALIVE;

    public void render(GuiGraphicsExtractor graphics, TooltipState state, TooltipParticle particle, int x, int y) {

        if (state.timeInSeconds() - startTime >= 1f) {
            status = ParticleStatus.EXPIRED;
            return;
        }
        final var progress = computeProgress(state);
        final var translation = computeTranslation(state, progress);
        final var scale = Math.max(0f,  computeScale(state, progress));
        final var rotation = computeRotation(state, progress);

        graphics.pose().pushMatrix();
        graphics.pose().translate(x + origin.x + translation.x, y + origin.y + translation.y);
        graphics.pose().scale(scale, scale);
        graphics.pose().rotate(rotation);
        particle.render(graphics, state, this);
        graphics.pose().popMatrix();

    }

    public float computeProgress(TooltipState state) {
        return Mth.clamp(state.timeInSeconds() - startTime, 0f, 1f);
    }

    public Vec2 computeTranslation(TooltipState state, float progress) {
        return new Vec2(
                (destination.x - origin.x) * progress,
                (destination.y - origin.y) * progress);
    }

    public float computeScale(TooltipState state, float progress) {
        return 1f;
    }

    public float computeRotation(TooltipState state, float progress) {
        return 0f;
    }

    public boolean isExpired() {
        return status == ParticleStatus.EXPIRED;
    }
}
