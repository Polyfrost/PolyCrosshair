package org.polyfrost.crosshair.render

//? if >=1.21 {
object BlendShader {
    const val NEUTRAL = "POLYFROST_BLEND_NEUTRAL"

    @JvmStatic
    fun patch(source: String): String {
        if (NEUTRAL in source || "void main()" !in source || "out vec4 fragColor" !in source) return source
        //? if >=1.21.6 {
        return source.replaceFirst("void main()", "#ifdef $NEUTRAL\n#define main polyfrost_main\n#endif\nvoid main()") + """

#ifdef $NEUTRAL
#undef main
void main() {
    polyfrost_main();
    fragColor.rgb = mix(vec3($NEUTRAL), fragColor.rgb, fragColor.a);
}
#endif
"""
        //?} else {
        /*return source.replaceFirst("void main()", "void polyfrost_main()") + """
uniform int $NEUTRAL;

void main() {
    polyfrost_main();
    if ($NEUTRAL != 0) fragColor.rgb = mix(vec3(float($NEUTRAL - 1)), fragColor.rgb, fragColor.a);
}
"""
        *///?}
    }
}
//?}
