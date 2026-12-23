# Vector-V (LSPosed-V)

Victorious fork of [JingMatrix/Vector](https://github.com/JingMatrix/Vector), the maintained open-source
successor of LSPosed. It is the "LSPosed-V" of the Victorious Framework: a Zygisk module (Magisk,
KernelSU or APatch) that VictorLaunch downloads and hands to the root manager.

## Rules
- License is GPL-3.0. Keep `LICENSE`, upstream copyright headers and credits intact. Never copy this
  code into VictorLaunch or any non-GPL app; they talk to it only as a separate install.
- Why not LSPosed/LSPosed: since v2.x its core is closed source (see that repo's NOTICE), and its
  open code ends at v1.9.2 (2023). Do not present builds from this fork as official LSPosed.
- Releases are gated: `.github/workflows/core.yml` publishes canaries and tagged releases only when
  the repository variable `PUBLISH_RELEASES` is `true`. It stays unset until the owner says yes.
- Signing: with no `KEY_STORE` secret, CI signs the manager with a throwaway debug key. The daemon
  embeds the certificate it was built with, so each zip is self-consistent, but builds from
  different runs carry different keys.
- Sync upstream regularly (merge `JingMatrix/Vector` master); keep fork changes small and in their
  own commits so merges stay easy.
- Build: `./gradlew zipAll` (JDK 21, Android SDK, ninja, submodules recursive). Output:
  `zygisk/release/Vector-v*-{Release,Debug}.zip`.
