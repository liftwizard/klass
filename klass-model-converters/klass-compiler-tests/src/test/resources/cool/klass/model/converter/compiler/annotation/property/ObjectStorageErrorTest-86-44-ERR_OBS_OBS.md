```ansi
════════════════════════════════════════ [35mERR_OBS_OBS[m ════════════════════════════════════════
[31mError: Expected property 'ObjectStorageDigest.digest' to either be a digest or have one, but it is the digest of 'ObjectStorageDigest.content' and has its own 'objectStorage'.[m

At (ObjectStorageErrorTest.klass:86:45)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m81║ [35mclass [39mObjectStorageDigest
[39m82║ [36m{
[39m85║     [39mdigest      [36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigestDigest[36m, [34m"sha256"[36m) [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m  ║ [31m    [38;5;8m------               [31m^^^^^^^^^^^^^
[39m86║     [39mcontent     [36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m  ║ [31m                         ^^^^^^^^^^^^^      [38;5;8m------
[39m87║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:86:45[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m86[m
[36mCharacter: [m45
═════════════════════════════════════════════════════════════════════════════════════════════
```
