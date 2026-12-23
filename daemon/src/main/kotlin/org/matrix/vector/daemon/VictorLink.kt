package org.matrix.vector.daemon

import java.util.concurrent.Callable
import picocli.CommandLine.Command
import picocli.CommandLine.ParentCommand

/*
 * Victorious fork: VictorLink, the private contract VictorLaunch reads Vector-V through.
 *
 * It lives entirely on the CLI's client side and only combines requests the daemon already
 * answers (`status`, `modules ls`, `scope ls`), so the daemon and the hooking engine are untouched
 * and upstream merges stay easy. Access control is the CLI's: it must run as root, and it reaches
 * the daemon only through the root-owned socket with the build's compiled-in token.
 *
 * VictorLaunch calls, through its root shell:
 *   /data/adb/modules/zygisk_vector/cli victorlink snapshot
 * and switches things with the existing commands, all with --json:
 *   cli --json modules enable|disable PKG...
 *   cli --json scope set|add|rm MODULE_PKG app/user_id...
 *
 * The snapshot's shape is versioned by SCHEMA. Add fields freely; bump SCHEMA only when a field is
 * renamed, removed or changes meaning. See docs/VICTORLINK.md.
 */
@Command(
    name = "victorlink",
    description = ["Machine-readable view for VictorLaunch (always JSON)"],
    subcommands = [VictorLinkSnapshot::class, VictorLinkVersion::class])
class VictorLinkCommand : Callable<Int> {
  @ParentCommand lateinit var parent: Cli

  override fun call(): Int {
    println(VectorIPC.gson.toJson(mapOf("schema" to VictorLink.SCHEMA, "error" to "missing subcommand")))
    return 2
  }
}

object VictorLink {
  const val SCHEMA = 1
}

@Command(name = "version", description = ["Print the VictorLink schema and framework version"])
class VictorLinkVersion : Callable<Int> {
  override fun call(): Int {
    println(
        VectorIPC.gson.toJson(
            mapOf(
                "schema" to VictorLink.SCHEMA,
                "framework" to "Vector-V",
                "versionName" to BuildConfig.VERSION_NAME,
                "versionCode" to BuildConfig.VERSION_CODE)))
    return 0
  }
}

@Command(name = "snapshot", description = ["Framework status, every module, and each module's scope"])
class VictorLinkSnapshot : Callable<Int> {
  @Suppress("UNCHECKED_CAST")
  override fun call(): Int {
    val status = VectorIPC.transmit(CliRequest(command = "status"))
    if (!status.success) return fail("status", status.error)

    val modules = VectorIPC.transmit(CliRequest(command = "modules", action = "ls"))
    if (!modules.success) return fail("modules", modules.error)

    val rows = (modules.data as? List<Map<String, Any?>>).orEmpty()
    val out =
        rows.map { row ->
          val pkg = row["PACKAGE"] as? String ?: ""
          val scope = VectorIPC.transmit(CliRequest(command = "scope", action = "ls", targets = listOf(pkg)))
          val apps =
              (scope.data as? List<Map<String, Any?>>).orEmpty().map { app ->
                mapOf("package" to app["APP_PACKAGE"], "userId" to app["USER_ID"])
              }
          mapOf(
              "package" to pkg,
              "uid" to row["UID"],
              "enabled" to (row["STATUS"] == "enabled"),
              "scope" to apps,
              "scopeError" to (if (scope.success) null else scope.error))
        }

    val statusMap = status.data as? Map<String, Any?> ?: emptyMap()
    println(
        VectorIPC.gson.toJson(
            mapOf(
                "schema" to VictorLink.SCHEMA,
                "framework" to
                    mapOf(
                        "name" to "Vector-V",
                        "versionName" to statusMap["Framework Version"],
                        "versionCode" to statusMap["Version Code"],
                        "apiVersion" to statusMap["API Version"],
                        "enabledModules" to statusMap["Enabled Modules"]),
                "modules" to out)))
    return 0
  }

  private fun fail(step: String, error: String?): Int {
    println(VectorIPC.gson.toJson(mapOf("schema" to VictorLink.SCHEMA, "error" to "$step: ${error ?: "unknown"}")))
    return 1
  }
}
