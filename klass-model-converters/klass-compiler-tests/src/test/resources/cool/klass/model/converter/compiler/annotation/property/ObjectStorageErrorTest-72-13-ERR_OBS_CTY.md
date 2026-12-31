```ansi
════════════════════════════════════════ [35mERR_OBS_CTY[m ════════════════════════════════════════
[31mError: Expected 'objectStorage' property 'NonStringContent.content' to have type 'String' but found 'Long'.[m

At (ObjectStorageErrorTest.klass:72:14)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m68║ [35mclass [39mNonStringContent
[39m69║ [36m{
[39m72║     [39mcontent[36m: [35mLong [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m  ║ [31m             ^^^^ ^^^^^^^^^^^^^
[39m73║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:72:14[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m72[m
[36mCharacter: [m14
═════════════════════════════════════════════════════════════════════════════════════════════
```
