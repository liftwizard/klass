```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [system].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:15:38)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m15║     [39msystem1         [36m: [35mTemporalRange[36m? [32msystem[36m;
[39m  ║ [31m                                     ^^^^^^
[39m16║     [39msystem2         [36m: [35mTemporalRange[36m? [32msystem[36m;
[39m  ║ [31m                                     ^^^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:15:38[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m15[m
[36mCharacter: [m38
═════════════════════════════════════════════════════════════════════════════════════════════
```
