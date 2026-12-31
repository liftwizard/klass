```ansi
════════════════════════════════════════ [35mERR_OBS_DTY[m ════════════════════════════════════════
[31mError: Expected digest 'NonStringDigest.digest' of 'NonStringDigest.content' to have type 'String' but found 'Long'.[m

At (ObjectStorageErrorTest.klass:139:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m135║ [35mclass [39mNonStringDigest
[39m136║ [36m{
[39m138║     [39mdigest [36m: [35mLong[36m;
[39m   ║ [31m    [38;5;8m------   [31m^^^^
[39m139║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                    ^^^^^^^^^^^^^      [38;5;8m------
[39m140║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:139:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m139[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
