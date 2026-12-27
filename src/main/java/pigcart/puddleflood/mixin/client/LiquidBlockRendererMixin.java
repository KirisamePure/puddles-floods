package pigcart.puddleflood.mixin.client;

import net.minecraft./*?>=26.1{*//*client.renderer.block*//*?}else{*/world.level/*?}*/.BlockAndTintGetter;
//? >=1.21.9 <1.21.11 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
*///?}
import net.minecraft.client.renderer.block./*?>=26.1{*//*FluidRenderer*//*?}else{*/LiquidBlockRenderer/*?}*/;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pigcart.puddleflood.PuddleFlood;

import static pigcart.puddleflood.config.ConfigManager.config;

@Mixin(/*?>=26.1{*//*FluidRenderer*//*?}else{*/LiquidBlockRenderer/*?}*/.class)
public class LiquidBlockRendererMixin {

    @Inject(method = "getHeight(" +
            //? >=26.1 {
            /*"Lnet/minecraft/client/renderer/block/BlockAndTintGetter;" +
            *///?} else {
            "Lnet/minecraft/world/level/BlockAndTintGetter;" +
            //?}
            "Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F",at = @At("HEAD"), cancellable = true)
    public void getHeight(BlockAndTintGetter level, Fluid fluid, BlockPos pos, BlockState blockState, FluidState fluidState, CallbackInfoReturnable<Float> cir) {
        //? >=1.21.9 <1.21.11 {
        /*// fluids are handled below, reusing the lookup vanilla already does
        if (fluid.isSame(fluidState.getType())) return;
        *///?}
        if (config.raiseWaterHeight && level.getBlockState(pos.above()).is(PuddleFlood.PUDDLE_BLOCK)) {
            cir.setReturnValue(1.0F);
        }
    }

    //? >=1.21.9 <1.21.11 {
    /*@WrapOperation(method = "getHeight(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/material/Fluid;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/material/FluidState;)F",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/BlockAndTintGetter;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState treatPuddleAboveAsFluid(BlockAndTintGetter level, BlockPos above, Operation<BlockState> original, @Local(argsOnly = true) BlockState blockState) {
        BlockState stateAbove = original.call(level, above);
        return config.raiseWaterHeight && stateAbove.is(PuddleFlood.PUDDLE_BLOCK) ? blockState : stateAbove;
    }
    *///?}
}
