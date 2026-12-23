plugins {
    id("org.polyfrost.mod")
    kotlin("jvm")
    kotlin("plugin.compose")
}

polyfrost {
    fabricApi = false
    oneconfig()
}

dependencies {
    val compose = polyfrost.prop("deps.compose")
    compileOnly("org.jetbrains.compose.runtime:runtime-desktop:$compose")
    compileOnly("org.jetbrains.compose.foundation:foundation-desktop:$compose")
    compileOnly("org.jetbrains.compose.ui:ui-desktop:$compose")
    compileOnly("org.jetbrains.compose.ui:ui-util-desktop:$compose")
}
