package pigcart.puddleflood.mixin.sodium;


//? >=1.21.9 <1.21.11 {
/*import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
*///?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
//~ if >=26.1 'world.level' -> 'client.renderer.block'
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pigcart.puddleflood.PuddleFlood;
import me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline./*?>=1.21.1{*//*DefaultFluidRenderer*//*?}else{*/FluidRenderer/*?}*/;

import static pigcart.puddleflood.config.ConfigManager.config;


@Mixin(/*? >=1.21.1 {*//*DefaultFluidRenderer*//*?}else{*/FluidRenderer/*?}*/.class)
public abstract class DefaultFluidRendererMixin {
    
    //? >=1.21.9 <1.21.11 {
    /*// fluid: reuse the lookup of the block above that Sodium already does
    @WrapOperation(method = "fluidHeight", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockAndTintGetter;getFluidState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/material/FluidState;", remap = true), remap = false)
    private FluidState treatPuddleAboveAsFluid(BlockAndTintGetter level, BlockPos above, Operation<FluidState> original, @Local(argsOnly = true) Fluid fluid) {
        if (!config.raiseWaterHeight) return original.call(level, above);
        BlockState stateAbove = level.getBlockState(above);
        return stateAbove.is(PuddleFlood.PUDDLE_BLOCK) ? fluid.defaultFluidState() : stateAbove.getFluidState();
    }

    // not a fluid (height is 0 or -1): Sodium doesn't look at the block above
    @ModifyReturnValue(method = "fluidHeight", at = @At("RETURN"), remap = false)
    private float raiseHeightBelowPuddle(float height, @Local(argsOnly = true) BlockAndTintGetter level, @Local(argsOnly = true) BlockPos pos) {
        return height <= 0.0F && config.raiseWaterHeight && level.getBlockState(pos.above()).is(PuddleFlood.PUDDLE_BLOCK) ? 1.0F : height;
    }
    *///?}

    //? <1.21.9 || >=1.21.11 {
    @Inject(method = /*?<1.21.11{*/"fluidHeight"
            /*?}else if <26.1{*//*"sampleFluidHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)F"
            *//*?}else{*//*"sampleFluidHeight(Lnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;)F"
            *//*?}*/, at = @At("HEAD"), cancellable = true, remap = false)
    public void fluidHeight(BlockAndTintGetter level,
                            Fluid fluid,
                            BlockPos pos,
                            /*?<1.21.11{*/Direction direction,/*?}*/
                            CallbackInfoReturnable<Float> cir
    ) {
        if (config.raiseWaterHeight && level.getBlockState(pos.above()).is(PuddleFlood.PUDDLE_BLOCK)) {
            cir.setReturnValue(1.0F);
        }
    }
    //?}

    //? >=1.21.11 {
    /*@Inject(method = "fluidCornerHeight", at = @At("HEAD"), cancellable = true, remap = false)
    public void fluidCornerHeight(BlockAndTintGetter level, BlockPos origin, Fluid fluid, float fluidHeight, Direction dirA, Direction dirB, float fluidHeightA, float fluidHeightB, boolean exposedA, boolean exposedB, CallbackInfoReturnable<Float> cir
    ) {
        if (level.getBlockState(origin.above().relative(dirA)).is(PuddleFlood.PUDDLE_BLOCK)) {
            cir.setReturnValue(1.0F);
        }
        if (level.getBlockState(origin.above().relative(dirB)).is(PuddleFlood.PUDDLE_BLOCK)) {
            cir.setReturnValue(1.0F);
        }
    }
    *///?}
}