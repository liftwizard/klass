```ansi
════════════════════════════════════════ [35mERR_OBS_LEN[m ════════════════════════════════════════
[31mError: Expected digest 'NoLengthDigest.digest' of 'NoLengthDigest.content' to declare minLength(64) maxLength(64), the length of a hex sha256 digest, but found neither.[m

At (ObjectStorageErrorTest.klass:193:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m189║ [35mclass [39mNoLengthDigest
[39m190║ [36m{
[39m192║     [39mdigest [36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^
[39m193║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                    ^^^^^^^^^^^^^      [38;5;8m------
[39m194║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:193:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m193[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
