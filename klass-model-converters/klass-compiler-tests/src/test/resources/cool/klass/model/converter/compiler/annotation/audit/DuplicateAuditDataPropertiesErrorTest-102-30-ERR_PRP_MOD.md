```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyValidClass' with modifiers [createdOn].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:102:31)

[39m  1║ [35mpackage [39mcom[36m.[39merrors
[39m 91║ [35mclass [39mDummyValidClass
[39m 92║     [32mvalidTemporal
[39m 93║ [36m{
[39m102║     [39mcreatedOn1      [36m: [35mInstant [32mcreatedOn[36m;
[39m   ║ [31m                              ^^^^^^^^^
[39m103║     [39mcreatedOn2      [36m: [35mInstant [32mcreatedOn[36m;
[39m   ║ [31m                              ^^^^^^^^^
[39m104║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:102:31[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m102[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
