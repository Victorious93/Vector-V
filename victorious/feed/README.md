# Victorious module feed

`modules.json` here is a third source for the manager's module Store, beside the public LSPosed
catalogue. The Store reads it from:

```
https://raw.githubusercontent.com/Victorious93/Vector-V/master/victorious/feed/modules.json
```

It uses the same format as `https://backup.modules.lsposed.org/modules.json`: a JSON array of module
entries. A feed entry is only added under a package name the public catalogue does not already use,
so it can never shadow or replace a public module. An empty array (`[]`) changes nothing.

## A minimal entry

```json
[
  {
    "name": "com.victorious.example",
    "description": "Example Xposed module",
    "summary": "One line shown in the list",
    "url": "https://github.com/Victorious93/example",
    "sourceUrl": "https://github.com/Victorious93/example",
    "scope": ["com.android.systemui"],
    "latestRelease": "1-1.0",
    "latestReleaseTime": "2026-12-23T00:00:00Z",
    "releases": [
      {
        "name": "1.0",
        "tagName": "1-1.0",
        "url": "https://github.com/Victorious93/example/releases/tag/1-1.0",
        "descriptionHTML": "<p>First release</p>",
        "publishedAt": "2026-12-23T00:00:00Z",
        "isPrerelease": false,
        "releaseAssets": [
          {"name": "example-1.0.apk", "contentType": "application/vnd.android.package-archive",
           "downloadUrl": "https://github.com/Victorious93/example/releases/download/1-1.0/example-1.0.apk"}
        ]
      }
    ]
  }
]
```

`latestRelease` and `tagName` follow the public catalogue's `versionCode-versionName` form.

## Trust

Android checks a module's signature when it updates an installed copy, so a feed entry cannot
replace an installed module signed with a different key. Sign every module with the fleet key and
publish only release assets you built. Download checksums are not checked by the Store yet.
