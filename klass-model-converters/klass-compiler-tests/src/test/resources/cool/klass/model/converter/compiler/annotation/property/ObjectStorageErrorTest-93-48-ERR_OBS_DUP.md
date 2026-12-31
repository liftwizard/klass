```ansi
════════════════════════════════════════ [35mERR_OBS_DUP[m ════════════════════════════════════════
[31mError: Expected property 'ReusedDigest.digest' to be the digest of one 'objectStorage' property, but several name it.[m

At (ObjectStorageErrorTest.klass:93:49)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m89║ [35mclass [39mReusedDigest
[39m90║ [36m{
[39m92║     [39mdigest          [36m: [35mString [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m  ║ [31m    [38;5;8m------
[39m93║     [39mcontent         [36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m  ║ [31m                                                ^^^^^^
[39m94║     [39mduplicateContent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m  ║ [31m                                                ^^^^^^
[39m95║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:93:49[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m93[m
[36mCharacter: [m49
═════════════════════════════════════════════════════════════════════════════════════════════
```
