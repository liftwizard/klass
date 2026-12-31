```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [system, to].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:19:40)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m19║     [39msystemTo1       [36m: [35mTemporalInstant[36m? [32msystem [32mto[36m;
[39m  ║ [31m                                       ^^^^^^ ^^
[39m20║     [39msystemTo2       [36m: [35mTemporalInstant[36m? [32msystem [32mto[36m;
[39m  ║ [31m                                       ^^^^^^ ^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:19:40[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
