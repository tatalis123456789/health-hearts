package nl.hearts.mixin;

import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import nl.hearts.HealthState;
import nl.hearts.Hearts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V", at = @At("TAIL"))
    private void hearts$read(PlayerLikeEntity entity, PlayerEntityRenderState state, float delta, CallbackInfo ci) {
        if ((Object) entity instanceof LivingEntity living) {
            ((HealthState) state).hearts$set(living.getHealth(), living.getMaxHealth(), living.getAbsorptionAmount());
        }
    }

    @Inject(method = "renderLabelIfPresent(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V", at = @At("TAIL"))
    private void hearts$draw(PlayerEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        if (!Hearts.enabled || state.nameLabelPos == null) return;
        HealthState h = (HealthState) state;

        // y is in text pixels; negative is higher
        int y = state.playerName != null ? -22 : -12;

        // red hearts: \uE000 full, \uE001 half, \uE002 empty
        y = hearts$rows(h.hearts$health(), h.hearts$max(), "\uE000", "\uE001", "\uE002", y, state, matrices, queue, camera);
        // blue absorption hearts
        float extra = h.hearts$absorption();
        hearts$rows(extra, extra, "\uE003", "\uE004", "\uE002", y, state, matrices, queue, camera);
    }

    private int hearts$rows(float value, float max, String full, String half, String empty, int y,
                            PlayerEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue, CameraRenderState camera) {
        int points = (int) Math.ceil(value);
        int total = (int) Math.ceil(max / 2.0f);
        Style style = Style.EMPTY.withFont(new StyleSpriteSource.Font(Identifier.of("hearts", "hearts")));
        for (int start = 0; start < total; start += 10) {
            StringBuilder row = new StringBuilder();
            for (int i = start; i < Math.min(start + 10, total); i++) {
                int left = points - i * 2;
                row.append(left >= 2 ? full : left == 1 ? half : empty);
            }
            queue.submitLabel(matrices, state.nameLabelPos, y, Text.literal(row.toString()).setStyle(style),
                    !state.sneaking, state.light, state.squaredDistanceToCamera, camera);
            y -= 10;
        }
        return y;
    }
}
