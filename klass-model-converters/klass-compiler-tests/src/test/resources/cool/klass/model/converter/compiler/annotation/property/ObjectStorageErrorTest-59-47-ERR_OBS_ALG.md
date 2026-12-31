```ansi
════════════════════════════════════════ [35mERR_OBS_ALG[m ════════════════════════════════════════
[31mError: Expected the algorithm of 'UnknownAlgorithm.content' to be one of ["sha256"] but found "md5".[m

At (ObjectStorageErrorTest.klass:59:48)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m55║ [35mclass [39mUnknownAlgorithm
[39m56║ [36m{
[39m59║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"md5"[36m)[36m;
[39m  ║ [31m                                               ^^^^^
[39m60║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:59:48[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m59[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
