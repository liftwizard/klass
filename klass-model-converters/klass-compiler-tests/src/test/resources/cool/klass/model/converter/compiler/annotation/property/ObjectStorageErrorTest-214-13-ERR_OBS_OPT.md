```ansi
════════════════════════════════════════ [35mERR_OBS_OPT[m ════════════════════════════════════════
[31mError: Expected 'objectStorage' property 'OptionalDigestRequiredContent.content' and its digest 'OptionalDigestRequiredContent.digest' to be both optional or both required.[m

At (ObjectStorageErrorTest.klass:214:14)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m210║ [35mclass [39mOptionalDigestRequiredContent
[39m211║ [36m{
[39m213║     [39mdigest [36m: [35mString[36m? [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m------         [31m^
[39m214║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m             ^^^^^^                    [38;5;8m------
[39m215║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:214:14[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m214[m
[36mCharacter: [m14
═════════════════════════════════════════════════════════════════════════════════════════════
```
