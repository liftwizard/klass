```ansi
════════════════════════════════════════ [35mERR_OBS_MOD[m ════════════════════════════════════════
[31mError: Expected digest 'AuditedDigest.createdById' of 'AuditedDigest.content' to be computed from the content, but it is computed as 'createdBy', 'userId'.[m

At (ObjectStorageErrorTest.klass:179:40)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mproperty
[39m175║ [35mclass [39mAuditedDigest
[39m176║     [32maudited
[39m   ║ [31m    [32m^^^^^^^
[39m177║ [36m{
[39m179║     [39mcontent[36m: [35mString [32mobjectStorage[36m([32mthis[36m.[39mcreatedById[36m, [34m"sha256"[36m)[36m;
[39m   ║ [31m                    ^^^^^^^^^^^^^      [38;5;8m-----------
[39m  +║     [39mcreatedById[36m: [35mString [32mcreatedBy [32mprivate [32muserId [32mfinal [32mminLength[36m([34m64[36m) [32mmaxLength[36m([34m64[36m)[36m;
[39m   ║ [31m    [38;5;8m+++++++++++         [31m+++++++++         ++++++
[39m180║ [36m}
[m
[36mLocation:  [mObjectStorageErrorTest.klass:179:40[m
[36mFile:      [mObjectStorageErrorTest.klass[m
[36mLine:      [m179[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
