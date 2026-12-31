```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyValidClass' with modifiers [valid, to].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:99:40)

[39m  1║ [35mpackage [39mcom[36m.[39merrors
[39m 91║ [35mclass [39mDummyValidClass
[39m 92║     [32mvalidTemporal
[39m 93║ [36m{
[39m 99║     [39mvalidTo1        [36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m   ║ [31m                                       ^^^^^ ^^
[39m100║     [39mvalidTo2        [36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m   ║ [31m                                       ^^^^^ ^^
[39m101║     [39mvalidTo3        [36m: [35mTemporalInstant[36m? [32mvalid [32mto[36m;
[39m   ║ [31m                                       ^^^^^ ^^
[39m104║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:99:40[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m99[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
