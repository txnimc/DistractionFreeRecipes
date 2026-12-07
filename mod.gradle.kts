// This mod's own build logic, applied to every target after its build.<toolchain>.gradle.kts. The other build files
// (build.*.gradle.kts, buildSrc/, settings.gradle.kts, stonecutter.gradle.kts) belong to the template and are replaced
// by a template sync (dev/template.json), so anything only this mod needs goes here or in the gradle.properties files.
//
// Most dependencies on other mods need no code: list maven coordinates in versions/<target>/gradle.properties as
// deps.compile_mods (compile against), deps.dev_mods (present in runClient / runServer and the playtests) and
// deps.dev_mods_client (runClient only: client-only mods such as Sodium).
//
// Loader plugins have no typed accessors in this file, so name configurations as strings; `t` knows the right ones.

val t = extra["target"] as ModTarget

// One recipe viewer per dev run: JEI by default, `DFR_VIEWER=emi` (environment, which the playtest runner passes on)
// or `-Pviewer=rei` picks another. Each target lists the viewer and its libraries as viewer.<name> in
// versions/<target>/gradle.properties; a target without that viewer runs with none.
val viewer = (providers.gradleProperty("viewer").orNull ?: System.getenv("DFR_VIEWER") ?: "jei").lowercase()
val viewerOn = providers.gradleProperty("dev.mods").orNull != "false"
val viewerCoords = (t.optional("viewer.$viewer") ?: "").split(",").map { it.trim() }.filter { it.isNotEmpty() }

if (t.loader == "forge") {
    // Forge dev runs use official names: the jars go on the remapped runtime classpath, like the template's dev mods
    if (viewerOn) viewerCoords.forEach { dependencies.add("modRuntimeOnly", it) }
} else {
    // as published, in run/mods, like the template's dev mods
    val viewerJars = configurations.detachedConfiguration(*viewerCoords.map { dependencies.create(it) }.toTypedArray())
        .apply { isTransitive = false }
    val modsDir = file("run/mods")
    val placed = modsDir.resolve(".viewer-mods")
    val viewerMods = tasks.register("viewerMods") {
        outputs.upToDateWhen { false }
        doLast {
            val want = if (viewerOn) viewerJars.files else emptySet()
            if (placed.isFile) placed.readLines().filter { it.isNotBlank() && want.none { f -> f.name == it } }
                .forEach { modsDir.resolve(it).delete() }
            modsDir.mkdirs()
            want.forEach { it.copyTo(modsDir.resolve(it.name), overwrite = true) }
            if (want.isEmpty()) placed.delete() else placed.writeText(want.joinToString(System.lineSeparator()) { it.name })
        }
    }
    tasks.matching { it.name == "runClient" }.configureEach { dependsOn(viewerMods) }
}
