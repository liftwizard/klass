```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyValidClass' with modifiers [valid].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:95:38)

[39m  1║ [35mpackage [39mcom[36m.[39merrors
[39m 91║ [35mclass [39mDummyValidClass
[39m 92║     [32mvalidTemporal
[39m 93║ [36m{
[39m 95║     [39mvalid1          [36m: [35mTemporalRange[36m? [32mvalid[36m;
[39m   ║ [31m                                     ^^^^^
[39m 96║     [39mvalid2          [36m: [35mTemporalRange[36m? [32mvalid[36m;
[39m   ║ [31m                                     ^^^^^
[39m104║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:95:38[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m95[m
[36mCharacter: [m38
═════════════════════════════════════════════════════════════════════════════════════════════
```
