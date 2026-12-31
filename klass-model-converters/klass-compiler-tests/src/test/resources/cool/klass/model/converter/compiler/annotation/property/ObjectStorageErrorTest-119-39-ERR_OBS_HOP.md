```ansi
════════════════════════════════════════ [35mERR_OBS_HOP[m ════════════════════════════════════════
[31mError: Expected the digest of 'ToManyHopDigest.content' to be a property of its own class, not one reached through an association end.[m

At (ObjectStorageErrorTest.klass:119:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m116║ [35mclass [39mToManyHopDigest
[39m   ║ [31m      [38;5;8m---------------
[39m117║ [36m{
[39m119║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mtoManyHopTargets[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                                       ^^^^^^^^^^^^^^^^
[39m120║ [36m}
[39m129║ [35massociation [39mToManyHopDigestHasTargets
[39m130║ [36m{
[39m131║     [39mtoManyHopDigest [36m: [39mToManyHopDigest[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                      [38;5;8m---------------
[39m132║     [39mtoManyHopTargets[36m: [39mToManyHopTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    [38;5;8m----------------
[39m133║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:119:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m119[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
