package pigcart.puddleflood;

import java.util.Collection;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/// Keeps puddles in place when they use the shader pack's water material.
///
/// Shader packs (and mods like Waves) move the vertices of anything with the water material, which pushes
/// the paper thin puddles through the ground. The terrain vertex shader is wrapped so that it runs twice for puddles:
/// once as an unmapped block, which gives the position without waves (but with e.g. TAA jitter),
/// and once as water, which gives everything the fragment shader needs to shade it as water.
public final class StillPuddleShader {
    private static final Pattern MAIN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)");
    private static final Pattern DECLARATION = Pattern.compile("\\b(?:attribute|in)\\s+(?:(?:lowp|mediump|highp)\\s+)?(float|u?int|[iu]?vec[234])\\s+mc_Entity\\s*;");
    private static final Pattern ENTITY = Pattern.compile("\\bmc_Entity\\b");
    private static final Pattern COMMENT = Pattern.compile("//[^\\n]*|/\\*.*?\\*/", Pattern.DOTALL);
    // the call added to the vertex shader by Waves, which also tilts the normals of water
    private static final String WAVES_CALL = "waves_displace(gl_Vertex, gl_Normal, ";

    private StillPuddleShader() {}

    /// @param materials the material ids that puddles may have in this shader pack
    /// @return the patched source, or the same source if it doesn't use block ids or isn't understood
    public static String patch(String source, Collection<Integer> materials) {
        if (source == null || materials.isEmpty() || source.contains("puddleflood_main")) return source;
        String code = COMMENT.matcher(source).replaceAll(" ");
        Matcher declaration = DECLARATION.matcher(code);
        if (!declaration.find()) return source;
        String type = declaration.group(1);
        String before = code.substring(0, declaration.start());
        String after = code.substring(declaration.end());
        // something unusual, e.g. declared twice
        if (ENTITY.matcher(before).find() || DECLARATION.matcher(after).find()) return source;

        after = after.replace(WAVES_CALL + "mc_Entity", WAVES_CALL + "puddleflood_wavesEntity");
        after = ENTITY.matcher(after).replaceAll("puddleflood_entity");
        Matcher main = MAIN.matcher(after);
        if (!main.find()) return source;
        after = main.replaceAll("void puddleflood_main()");

        String isPuddle = materials.stream()
                .map(id -> "abs(mc_Entity.x - " + id + ".0) < 0.5")
                .collect(Collectors.joining(" || "));
        return before
                + "attribute vec4 mc_Entity;\n".replace("attribute", declaration.group().startsWith("in") ? "in" : "attribute")
                + type + " puddleflood_entity = " + type + "(mc_Entity);\n"
                + type + " puddleflood_wavesEntity = " + type + "(mc_Entity);\n"
                + after
                // mc_Entity.y is 1 for actual fluids and 0 for block models
                + "\nvoid main() {\n"
                + "  if (mc_Entity.y < 0.5 && (" + isPuddle + ")) {\n"
                + "    puddleflood_entity = " + type + "(vec4(-1.0, mc_Entity.yzw));\n"
                + "    puddleflood_wavesEntity = puddleflood_entity;\n"
                + "    puddleflood_main();\n"
                + "    vec4 puddleflood_position = gl_Position;\n"
                + "    puddleflood_entity = " + type + "(mc_Entity);\n"
                + "    puddleflood_main();\n"
                + "    gl_Position = puddleflood_position;\n"
                + "  } else {\n"
                + "    puddleflood_main();\n"
                + "  }\n"
                + "}\n";
    }
}
