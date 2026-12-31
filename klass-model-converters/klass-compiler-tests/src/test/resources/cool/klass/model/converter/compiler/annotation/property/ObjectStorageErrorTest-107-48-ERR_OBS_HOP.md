```ansi
════════════════════════════════════════ [35mERR_OBS_HOP[m ════════════════════════════════════════
[31mError: Expected the digest of 'ToOneHopDigest.content' to be a property of its own class, not one reached through an association end.[m

At (ObjectStorageErrorTest.klass:107:49)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m103║ [35mclass [39mToOneHopDigest
[39m   ║ [31m      [38;5;8m--------------
[39m104║ [36m{
[39m107║     [39mcontent         [36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mtoOneHopTarget[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                                                ^^^^^^^^^^^^^^
[39m108║ [36m}
[39m110║ [35massociation [39mToOneHopDigestHasTarget
[39m111║ [36m{
[39m112║     [39mtoOneHopDigests[36m: [39mToOneHopDigest[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                     [38;5;8m--------------
[39m113║     [39mtoOneHopTarget [36m: [39mToOneHopTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m    [38;5;8m--------------
[39m114║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:107:49[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m107[m
[36mCharacter: [m49
═════════════════════════════════════════════════════════════════════════════════════════════
```
