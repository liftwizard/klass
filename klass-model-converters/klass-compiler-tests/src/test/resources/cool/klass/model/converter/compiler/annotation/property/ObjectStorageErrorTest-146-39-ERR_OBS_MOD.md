```ansi
════════════════════════════════════════ [35mERR_OBS_MOD[m ════════════════════════════════════════
[31mError: Expected digest 'DerivedDigest.digest' of 'DerivedDigest.content' to be computed from the content, but it is computed as 'derived'.[m

At (ObjectStorageErrorTest.klass:146:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m142║ [35mclass [39mDerivedDigest
[39m143║ [36m{
[39m145║     [39mdigest [36m: [35mString [32mderived [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m------          [31m^^^^^^^
[39m146║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                    ^^^^^^^^^^^^^      [38;5;8m------
[39m147║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:146:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m146[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
