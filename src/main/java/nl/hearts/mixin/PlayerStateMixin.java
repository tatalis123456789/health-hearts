package nl.hearts.mixin;

import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import nl.hearts.HealthState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerEntityRenderState.class)
public class PlayerStateMixin implements HealthState {
    @Unique private float health, max, absorption;

    public void hearts$set(float h, float m, float a) { health = h; max = m; absorption = a; }
    public float hearts$health() { return health; }
    public float hearts$max() { return max; }
    public float hearts$absorption() { return absorption; }
}
