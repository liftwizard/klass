```ansi
════════════════════════════════════════ [35mERR_OBS_LEN[m ════════════════════════════════════════
[31mError: Expected digest 'MinLengthOnlyDigest.digest' of 'MinLengthOnlyDigest.content' to declare minLength(64) maxLength(64), the length of a hex sha256 digest, but found minLength(64).[m

At (ObjectStorageErrorTest.klass:200:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m196║ [35mclass [39mMinLengthOnlyDigest
[39m197║ [36m{
[39m199║     [39mdigest [36m: [35mString [32mminLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m------          [31m^^^^^^^^^^^^^
[39m200║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                    ^^^^^^^^^^^^^      [38;5;8m------
[39m201║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:200:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m200[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
