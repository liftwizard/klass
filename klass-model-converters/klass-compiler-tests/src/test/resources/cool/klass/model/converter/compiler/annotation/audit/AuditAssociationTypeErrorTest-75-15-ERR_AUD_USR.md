```ansi
════════════════════════════════════════ [35mERR_AUD_USR[m ════════════════════════════════════════
[31mError: Expected createdBy parameterized property 'ParameterizedCreatedBy.creator' to have user type, but was NotUserClass.[m

At (AuditAssociationTypeErrorTest.klass:75:16)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m71║ [35mclass [39mParameterizedCreatedBy
[39m72║ [36m{
[39m75║     [39mcreator[36m([36m)[36m: [39mNotUserClass[36m[[34m1[36m..[34m1[36m] [32mcreatedBy
[39m  ║ [31m               ^^^^^^^^^^^^       ^^^^^^^^^
[39m76║     [36m{
[39m77║         [32mthis[36m.[39mid [35m== [39mNotUserClass[36m.[39mid
[39m78║     [36m}
[39m84║ [36m}
[m
[36mLocation:  [mAuditAssociationTypeErrorTest.klass:75:16[m
[36mFile:      [mAuditAssociationTypeErrorTest.klass[m
[36mLine:      [m75[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
