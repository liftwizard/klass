```ansi
════════════════════════════════════════ [35mERR_LUB_NFI[m ════════════════════════════════════════
[31mError: Expected lastUpdatedBy property 'LastUpdatedByInKey.lastUpdatedBy' to not be final.[m

At (AuditAssociationTypeErrorTest.klass:99:31)

[39m  1║ [35mpackage [39mcom[36m.[39merrors
[39m 91║ [35mclass [39mLastUpdatedByInKey
[39m   ║ [31m      [38;5;8m------------------
[39m 92║ [36m{
[39m 93║     [39mlastUpdatedById[36m: [35mString [32mkey [32mprivate [32mmaximumLength[36m([34m256[36m)[36m;
[39m   ║ [31m    [38;5;8m---------------         [32m^^^
[39m 94║ [36m}
[39m 96║ [35massociation [39mLastUpdatedByInKeyHasUser
[39m 97║ [36m{
[39m 98║     [39mlastUpdatedByInKeys[36m: [39mLastUpdatedByInKey[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                         [38;5;8m------------------
[39m 99║     [39mlastUpdatedBy[36m: [39mUser[36m[[34m1[36m..[34m1[36m] [32mfinal [32mlastUpdatedBy[36m;
[39m   ║ [31m                              +++++ ^^^^^^^^^^^^^
[39m101║     [35mrelationship [32mthis[36m.[39mlastUpdatedById [35m== [39mUser[36m.[39mid
[39m   ║ [31m                      [38;5;8m---------------
[39m102║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:99:31[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m99[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
