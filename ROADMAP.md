# Vector-V roadmap

## Modification Center integration

Coordinate with [VictorRoot’s implementation plan](https://github.com/Victorious93/VictorRoot/pull/23). These milestones describe planned work. Keep the existing standalone behavior available.

1. Record upstream revision, submodule pins, ABI, Android range, build provenance and artifact digest. Retain license notices and corresponding source for distributed builds.
2. Expose read-only version and runtime activation evidence through an authenticated interface. Distinguish installed, reboot pending, active, disabled and unknown. Never infer activity from a folder alone.
3. Test Magisk with Zygisk and KernelSU with a compatible provider independently. Record exact provider versions. Keep APatch unverified until separately demonstrated.
4. On a recoverable test device, scope a sample module to one test app. Verify isolation, disable, reboot, failed update rollback and safe mode before testing System UI. VictorRoot owns orchestration. VictorLaunch provides optional shortcuts.
