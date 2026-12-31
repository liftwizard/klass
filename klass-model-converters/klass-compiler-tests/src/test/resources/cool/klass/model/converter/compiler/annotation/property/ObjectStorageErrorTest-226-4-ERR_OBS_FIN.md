```ansi
════════════════════════════════════════ [35mERR_OBS_FIN[m ════════════════════════════════════════
[31mError: Expected 'objectStorage' property 'KeyDigestNonFinalContent.content' to be final, because its digest 'KeyDigestNonFinalContent.digest' is a key.[m

At (ObjectStorageErrorTest.klass:226:5)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m223║ [35mclass [39mKeyDigestNonFinalContent
[39m224║ [36m{
[39m225║     [39mdigest [36m: [35mString [32mkey [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m------          ---
[39m226║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mdigest[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m    ^^^^^^^                            [38;5;8m------
[39m227║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:226:5[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m226[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
