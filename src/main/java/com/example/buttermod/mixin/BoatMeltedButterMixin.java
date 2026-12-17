package com.example.buttermod.mixin;

import com.example.buttermod.entity.ButterBoatEntity;
import com.example.buttermod.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Boat.class)
public abstract class BoatMeltedButterMixin {
    @Shadow private boolean inputUp;
    @Shadow private boolean inputDown;
    @Shadow private Boat.Status status;

    @Inject(method = "controlBoat", at = @At("TAIL"))
    private void buttermod$adjustMeltedButterSpeed(CallbackInfo ci) {
        Boat self = (Boat) (Object) this;
        if (this.status != Boat.Status.IN_WATER || !buttermod$isInMeltedButter(self)) {
            return;
        }

        float extraThrust = 0.0F;
        if (self instanceof ButterBoatEntity) {
            // Vanilla forward thrust is 0.04F -> +0.02F gives exact 1.5x water boat speed
            if (this.inputUp) {
                extraThrust += 0.02F;
            }
            if (this.inputDown) {
                extraThrust -= 0.0025F;
            }
        } else {
            // Regular wooden boats drag slower through thick melted butter (0.6x water speed)
            if (this.inputUp) {
                extraThrust -= 0.016F;
            }
            if (this.inputDown) {
                extraThrust += 0.002F;
            }
        }

        if (extraThrust != 0.0F) {
            float rad = -self.getYRot() * ((float) Math.PI / 180.0F);
            self.setDeltaMovement(self.getDeltaMovement().add(
                    Mth.sin(rad) * extraThrust,
                    0.0,
                    Mth.cos(rad) * extraThrust));
        }
    }

    @Unique
    private boolean buttermod$isInMeltedButter(Boat boat) {
        BlockPos pos = BlockPos.containing(boat.getX(), boat.getY() + 0.1, boat.getZ());
        return boat.level().getFluidState(pos).is(ModTags.Fluids.MELTED_BUTTER)
                || boat.level().getFluidState(pos.below()).is(ModTags.Fluids.MELTED_BUTTER);
    }
}