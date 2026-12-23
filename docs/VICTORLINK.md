# VictorLink

VictorLink is how VictorLaunch reads and changes Vector-V without opening the manager. It is a thin,
versioned layer over the CLI the module already ships, so the daemon and the hooking engine stay as
upstream wrote them.

## Calling it

The CLI runs only as root, so VictorLaunch calls it through its root shell (Magisk, KernelSU or
APatch `su`):

```sh
/data/adb/modules/zygisk_vector/cli victorlink version
/data/adb/modules/zygisk_vector/cli victorlink snapshot
```

Both print one JSON object on stdout and exit 0 on success, non-zero on failure (with an `error`
field).

## `snapshot` (schema 1)

```json
{
  "schema": 1,
  "framework": {"name": "Vector-V", "versionName": "2.2", "versionCode": 3120, "apiVersion": 101, "enabledModules": 2},
  "modules": [
    {"package": "com.example.module", "uid": 10234, "enabled": true,
     "scope": [{"package": "com.android.chrome", "userId": 0}], "scopeError": null}
  ]
}
```

Fields may be added within a schema. A rename, removal or change of meaning bumps `schema`, and
VictorLaunch should refuse a schema it does not know.

## Changing things

Use the existing commands with `--json`:

| Action | Command |
| :-- | :-- |
| Turn modules on | `cli --json modules enable PKG...` |
| Turn modules off | `cli --json modules disable PKG...` |
| Replace a module's apps | `cli --json scope set MODULE_PKG app.pkg/0 ...` |
| Add apps | `cli --json scope add MODULE_PKG app.pkg/0 ...` |
| Remove apps | `cli --json scope rm MODULE_PKG app.pkg/0 ...` |

Each returns `{"success": true|false, "data": ..., "error": ...}`. Changes apply when the target app
next starts.

## Security

Nothing new is exposed. The CLI refuses to run unless it is root, and the daemon accepts only
connections to its root-owned socket that carry the build's compiled-in token. An app without root
cannot reach VictorLink.
