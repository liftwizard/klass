```ansi
════════════════════════════════════════ [35mERR_OBS_OPT[m ════════════════════════════════════════
[31mError: Expected 'objectStorage' property 'RequiredDigestOptionalContent.content' to be required, because its digest 'RequiredDigestOptionalContent.digest' is a key.[m

At (ObjectStorageErrorTest.klass:220:20)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m217║ [35mclass [39mRequiredDigestOptionalContent
[39m218║ [36m{
[39m219║     [39mdigest [36m: [35mString [32mkey [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m------          ---
[39m220║     [39mcontent[36m: [35mString[36m? [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m) [32mfinal[36m;
[39m   ║ [31m                   ^                    [38;5;8m------
[39m221║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:220:20[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m220[m
[36mCharacter: [m20
═════════════════════════════════════════════════════════════════════════════════════════════
```
