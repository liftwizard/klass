```ansi
════════════════════════════════════════ [35mERR_OBS_MOD[m ════════════════════════════════════════
[31mError: Expected digest 'AggregateDigest.digest' of 'AggregateDigest.content' to be computed from the content, but it is computed as an aggregate.[m

At (ObjectStorageErrorTest.klass:153:41)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m149║ [35mclass [39mAggregateDigest
[39m150║ [36m{
[39m152║     [39mdigest [36m: [35mString[36m? [36m{ [35mmin[36m([32mthis[36m.[39mparts[36m.[39mname[36m) [36m}
[39m   ║ [31m    [38;5;8m------           [31m^^^^^^^^^^^^^^^^^^^^^^^^
[39m153║     [39mcontent[36m: [35mString[36m? [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                     ^^^^^^^^^^^^^      [38;5;8m------
[39m154║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:153:41[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m153[m
[36mCharacter: [m41
═════════════════════════════════════════════════════════════════════════════════════════════
```
