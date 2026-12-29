package pigcart.puddleflood.mixin.iris;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? >=1.21.9 <1.21.11 {
/*import com.llamalad7.mixinextras.sugar.Local;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.shaderpack.materialmap.BlockEntry;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import pigcart.puddleflood.PuddleFlood;
import pigcart.puddleflood.StillPuddleShader;

import java.util.List;

import static pigcart.puddleflood.PuddleFlood.MOD_ID;
import static pigcart.puddleflood.config.ConfigManager.config;
*///?}

/// only implemented for the Iris version used by 1.21.9 and 1.21.10
// the priority makes this run after Waves has added its own displacement to the shader
@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.transform.TransformPatcher", priority = 1500, remap = false)
public class TransformPatcherMixin {
    //? >=1.21.9 <1.21.11 {
    /*// strings are name, vertex, geometry, tessControl, tessEval, fragment
    @ModifyVariable(method = "patchSodium", at = @At("HEAD"), argsOnly = true, ordinal = 1, remap = false)
    private static String puddleflood$keepPuddlesStill(String vertex, @Local(argsOnly = true, ordinal = 0) String name) {
        if (vertex == null || !config.useShaderpackWater) return vertex;
        List<Integer> materials = Iris.getCurrentPack().map(pack -> pack.getIdMap().getBlockProperties()
                .int2ObjectEntrySet().stream()
                .filter(entry -> entry.getValue().stream().anyMatch(TransformPatcherMixin::puddleflood$isPuddle))
                .map(entry -> entry.getIntKey())
                .toList()
        ).orElse(List.of());
        String patched = StillPuddleShader.patch(vertex, materials);
        if (!patched.equals(vertex)) {
            PuddleFlood.LOGGER.info("Keeping puddles still in shader '{}' (water material {})", name, materials);
        } else if (!materials.isEmpty() && vertex.contains("mc_Entity")) {
            PuddleFlood.LOGGER.warn("Couldn't keep puddles still in shader '{}', they may move with the waves", name);
        }
        return patched;
    }

    @org.spongepowered.asm.mixin.Unique
    private static boolean puddleflood$isPuddle(BlockEntry entry) {
        return entry.id().getNamespace().equals(MOD_ID) && entry.id().getName().equals("puddle");
    }
    *///?}
}
