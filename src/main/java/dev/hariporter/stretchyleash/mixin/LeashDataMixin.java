package dev.hariporter.stretchyleash.mixin;
import dev.hariporter.stretchyleash.StretchState;
import net.minecraft.world.entity.Leashable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Leashable.LeashData.class)
public abstract class LeashDataMixin implements StretchState.Holder {
    @Unique private final StretchState stretchyLeash$ownState=new StretchState();
    @Override public StretchState stretchyLeash$state(){return this.stretchyLeash$ownState;}
}
