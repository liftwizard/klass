```ansi
════════════════════════════════════════ [35mERR_ASO_KEY[m ════════════════════════════════════════
[31mError: Association 'MixedKeyJoin' has foreign keys on both sides: 'Target.sourceId' and 'Source.targetId'.[m

At (CompoundJoinMixedKeyTest.klass:20:36)

[39m 1║ [35mpackage [39mdummy
[39m 3║ [35mclass [39mSource
[39m  ║ [31m      [38;5;8m------
[39m 4║ [36m{
[39m 5║     [39mid[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m--       ---
[39m 6║     [39mtargetId[36m: [35mLong[36m?[36m;
[39m  ║ [31m    [38;5;8m--------
[39m 7║ [36m}
[39m 9║ [35mclass [39mTarget
[39m  ║ [31m      [38;5;8m------
[39m10║ [36m{
[39m11║     [39mid[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m--       ---
[39m12║     [39msourceId[36m: [35mLong[36m?[36m;
[39m  ║ [31m    [38;5;8m--------
[39m13║ [36m}
[39m15║ [35massociation [39mMixedKeyJoin
[39m16║ [36m{
[39m17║     [39mmixedSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m                 [38;5;8m------
[39m18║     [39mmixedTarget[36m: [39mTarget[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                 [38;5;8m------
[39m20║     [35mrelationship [32mthis[36m.[39mid [35m== [39mTarget[36m.[39msourceId [35m&& [32mthis[36m.[39mtargetId [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                      [38;5;8m--           [31m^^^^^^^^         ^^^^^^^^           [38;5;8m--
[39m21║ [36m}
[m
[36mLocation:  [mCompoundJoinMixedKeyTest.klass:20:36[m
[36mFile:      [mCompoundJoinMixedKeyTest.klass[m
[36mLine:      [m20[m
[36mCharacter: [m36
═════════════════════════════════════════════════════════════════════════════════════════════
```
