```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [system, from].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:17:40)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m17║     [39msystemFrom1     [36m: [35mTemporalInstant[36m? [32msystem [32mfrom[36m;
[39m  ║ [31m                                       ^^^^^^ ^^^^
[39m18║     [39msystemFrom2     [36m: [35mTemporalInstant[36m? [32msystem [32mfrom[36m;
[39m  ║ [31m                                       ^^^^^^ ^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:17:40[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
