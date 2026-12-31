```ansi
════════════════════════════════════════ [35mERR_AGG_MOD[m ════════════════════════════════════════
[31mError: Aggregate property 'AggregateContent.content' may not have modifier 'objectStorage'.[m

At (ObjectStorageErrorTest.klass:233:22)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m229║ [35mclass [39mAggregateContent
[39m230║ [36m{
[39m233║     [39mcontent[36m: [35mString[36m? [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m) [36m{ [35mmax[36m([32mthis[36m.[39mparts[36m.[39mname[36m) [36m}
[39m   ║ [31m                     ^^^^^^^^^^^^^                        ^^^^^^^^^^^^^^^^^^^^^^^^
[39m234║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:233:22[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m233[m
[36mCharacter: [m22
═════════════════════════════════════════════════════════════════════════════════════════════
```
