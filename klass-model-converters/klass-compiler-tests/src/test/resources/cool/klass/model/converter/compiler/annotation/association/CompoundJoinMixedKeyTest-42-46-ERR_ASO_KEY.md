```ansi
════════════════════════════════════════ [35mERR_ASO_KEY[m ════════════════════════════════════════
[31mError: Association 'RepeatedMatchJoin' has foreign keys on both sides: 'RepeatedMatchTarget.sourceId' and 'RepeatedMatchSource.targetId'.[m

At (CompoundJoinMixedKeyTest.klass:42:47)

[39m 1║ [35mpackage [39mdummy
[39m23║ [35mclass [39mRepeatedMatchSource
[39m  ║ [31m      [38;5;8m-------------------
[39m24║ [36m{
[39m25║     [39mid[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m--       ---
[39m26║     [39mtargetId[36m: [35mLong[36m?[36m;
[39m  ║ [31m    [38;5;8m--------
[39m27║ [36m}
[39m29║ [35mclass [39mRepeatedMatchTarget
[39m  ║ [31m      [38;5;8m-------------------
[39m30║ [36m{
[39m31║     [39mid[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m--       ---
[39m32║     [39msourceId[36m: [35mLong[36m?[36m;
[39m  ║ [31m    [38;5;8m--------
[39m33║ [36m}
[39m35║ [35massociation [39mRepeatedMatchJoin
[39m36║ [36m{
[39m37║     [39mrepeatedMatchSource[36m: [39mRepeatedMatchSource[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m                         [38;5;8m-------------------
[39m38║     [39mrepeatedMatchTarget[36m: [39mRepeatedMatchTarget[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                         [38;5;8m-------------------
[39m40║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mRepeatedMatchTarget[36m.[39mid
[39m  ║ [31m                      ^^^^^^^^                        [38;5;8m--
[39m41║             [35m&& [32mthis[36m.[39mtargetId [35m== [39mRepeatedMatchTarget[36m.[39mid
[39m  ║ [31m                    ^^^^^^^^                        [38;5;8m--
[39m42║             [35m&& [32mthis[36m.[39mid [35m== [39mRepeatedMatchTarget[36m.[39msourceId
[39m  ║ [31m                    [38;5;8m--                        [31m^^^^^^^^
[39m43║ [36m}
[m
[36mLocation:  [mCompoundJoinMixedKeyTest.klass:42:47[m
[36mFile:      [mCompoundJoinMixedKeyTest.klass[m
[36mLine:      [m42[m
[36mCharacter: [m47
═════════════════════════════════════════════════════════════════════════════════════════════
```
