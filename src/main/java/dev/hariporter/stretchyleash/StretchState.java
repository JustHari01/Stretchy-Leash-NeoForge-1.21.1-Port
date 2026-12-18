package dev.hariporter.stretchyleash;
import net.minecraft.world.entity.Leashable;

/** Transient per-native-leash state, not an additional saved-data field. */
public final class StretchState {
    public int grace=StretchyLeash.graceTicks();
    public boolean stretching;
    public interface Holder { StretchState stretchyLeash$state(); }
    public static StretchState of(Leashable.LeashData data){return ((Holder)(Object)data).stretchyLeash$state();}
}
