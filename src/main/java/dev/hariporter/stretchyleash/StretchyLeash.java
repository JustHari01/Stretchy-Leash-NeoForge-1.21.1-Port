package dev.hariporter.stretchyleash;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Leashable;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** NeoForge loader adaptation of Estecka's MIT Stretchy Leash. */
@Mod("stretchyleash")
public final class StretchyLeash {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue GRACE = BUILDER.comment("Break after this many continuous over-limit ticks plus one.").defineInRange("graceTicks",35,0,1200);
    private static final ModConfigSpec.DoubleValue LENGTH = BUILDER.comment("Blocks before the over-stretch countdown begins.").defineInRange("lengthMax",Leashable.LEASH_TOO_FAR_DIST,0.0,128.0);
    private static final ModConfigSpec.DoubleValue PULL = BUILDER.comment("Multiplier for vanilla elastic acceleration, on each axis.").defineInRange("pullStrength",2.0,0.0,16.0);
    private static final ModConfigSpec.DoubleValue STEP = BUILDER.comment("Minimum step in blocks while a native holder exists.").defineInRange("stepHeight",1.0,0.0,4.0);
    private static final ModConfigSpec SPEC = BUILDER.build();

    public StretchyLeash(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON,SPEC,"stretchy-leash.toml");
        NeoForge.EVENT_BUS.addListener(StretchyLeash::registerCommands);
    }
    public static int graceTicks(){ return SPEC.isLoaded()?GRACE.get():35; }
    public static double lengthMax(){ return SPEC.isLoaded()?LENGTH.get():Leashable.LEASH_TOO_FAR_DIST; }
    public static double pullStrength(){ return SPEC.isLoaded()?PULL.get():2.0; }
    public static float stepHeight(){ return SPEC.isLoaded()?STEP.get().floatValue():1.0F; }

    private static void registerCommands(RegisterCommandsEvent event) {
        var root=Commands.literal("stretchy-leash").requires(source->source.hasPermission(3));
        var config=Commands.literal("config");
        config.then(Commands.literal("graceTicks").executes(c->show(c.getSource(),"graceTicks",GRACE.get()))
              .then(Commands.argument("value",IntegerArgumentType.integer(0,1200))
              .executes(c->set(c.getSource(),"graceTicks",GRACE,IntegerArgumentType.getInteger(c,"value")))));
        config.then(decimal("lengthMax",LENGTH,128.0)).then(decimal("pullStrength",PULL,16.0)).then(decimal("stepHeight",STEP,4.0));
        event.getDispatcher().register(root.then(config));
    }
    private static LiteralArgumentBuilder<CommandSourceStack> decimal(String key,ModConfigSpec.DoubleValue setting,double limit) {
        return Commands.literal(key).executes(c->show(c.getSource(),key,setting.get()))
              .then(Commands.argument("value",DoubleArgumentType.doubleArg(0.0,limit))
              .executes(c->set(c.getSource(),key,setting,DoubleArgumentType.getDouble(c,"value"))));
    }
    private static int show(CommandSourceStack source,String key,Number value) {
        source.sendSuccess(()->Component.literal(key+"="+value),false);
        return 1;
    }
    private static <T extends Number> int set(CommandSourceStack source,String key,ModConfigSpec.ConfigValue<T> setting,T value) {
        if(!Double.isFinite(value.doubleValue())) {
            source.sendFailure(Component.literal("Stretchy Leash does not accept non-finite values."));
            return 0;
        }
        T before=setting.get();
        try { setting.set(value); SPEC.save(); }
        catch(RuntimeException e) {
            setting.set(before);
            source.sendFailure(Component.literal("Stretchy Leash could not save this setting."));
            return 0;
        }
        return show(source,key,value);
    }
    public static void playAtHolder(Entity holder,SoundEvent sound) {
        if(!holder.level().isClientSide){
            holder.playSound(sound,1.0F,1.0F);
            if(holder instanceof ServerPlayer player)player.playNotifySound(sound,SoundSource.NEUTRAL,1.5F,1.0F);
        }
    }
}
