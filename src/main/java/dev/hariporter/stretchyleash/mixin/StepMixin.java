package dev.hariporter.stretchyleash.mixin;

import dev.hariporter.stretchyleash.StretchyLeash;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Leashable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class StepMixin {
    @Inject(method="maxUpStep()F",at=@At("RETURN"),cancellable=true,require=1,allow=1)
    private void stretchyLeash$minimumStep(CallbackInfoReturnable<Float> ci){
        if((Object)this instanceof Leashable leashable&&leashable.getLeashHolder()!=null){
            float base=ci.getReturnValueF();
            float step=StretchyLeash.stepHeight();
            if(step>base)ci.setReturnValue(step);
        }
    }
}
