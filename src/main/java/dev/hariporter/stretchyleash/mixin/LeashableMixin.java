package dev.hariporter.stretchyleash.mixin;

import dev.hariporter.stretchyleash.StretchState;
import dev.hariporter.stretchyleash.StretchyLeash;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

/** Mojang-mapped port of Estecka's exact v2.1.2 leash gates. */
@Mixin(Leashable.class)
public interface LeashableMixin {
    @Inject(method="dropLeash(Lnet/minecraft/world/entity/Entity;ZZ)V",at=@At("HEAD"),require=1,allow=1)
    private static void stretchyLeash$breakCue(Entity mob,boolean broadcast,boolean drop,CallbackInfo ci){
        Entity owner=((Leashable)mob).getLeashHolder();
        if(owner!=null&&!mob.level().isClientSide)StretchyLeash.playAtHolder(owner,SoundEvents.LEASH_KNOT_BREAK);
    }

    @Inject(method="tickLeash(Lnet/minecraft/world/entity/Entity;)V",
       at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Leashable;handleLeashAtDistance(Lnet/minecraft/world/entity/Entity;F)Z"),
       locals=LocalCapture.CAPTURE_FAILHARD,require=1,allow=1)
    private static void stretchyLeash$tickGrace(Entity mob,CallbackInfo ci,Leashable.LeashData data,Entity holder,float length){
        StretchState custom=StretchState.of(data);
        if(holder==null){custom.grace=StretchyLeash.graceTicks();return;}
        boolean stressed=StretchyLeash.lengthMax()<length;
        if(stressed){
            --custom.grace;
            if(!custom.stretching)StretchyLeash.playAtHolder(holder,SoundEvents.CROSSBOW_LOADING_MIDDLE.value());
        }else custom.grace=StretchyLeash.graceTicks();
        custom.stretching=stressed;
    }

    @ModifyConstant(method="tickLeash(Lnet/minecraft/world/entity/Entity;)V",constant=@Constant(doubleValue=10.0),require=1,allow=1)
    private static double stretchyLeash$delayOnlyDistanceDetach(double nativeLength,Entity mob){
        var data=((Leashable)mob).getLeashData();
        return data==null?nativeLength:StretchState.of(data).grace<0?0.0:Double.POSITIVE_INFINITY;
    }

    @ModifyConstant(method="legacyElasticRangeLeashBehaviour(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;F)V",
        constant=@Constant(doubleValue=0.4),require=3,allow=3)
    private static double stretchyLeash$pullStrength(double nativeFactor){return nativeFactor*StretchyLeash.pullStrength();}
}
