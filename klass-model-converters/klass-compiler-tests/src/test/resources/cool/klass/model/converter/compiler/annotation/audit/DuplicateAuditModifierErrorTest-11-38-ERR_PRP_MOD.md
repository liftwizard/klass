```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [system].[m

At (DuplicateAuditModifierErrorTest.klass:11:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 8║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m 9║ [36m{
[39m11║     [39msystem         [36m: [35mTemporalRange[36m?   [32msystem [32msystem[36m;
[39m  ║ [31m                                      ^^^^^^ ^^^^^^
[39m12║     [39mrange          [36m: [35mTemporalRange[36m? [32msystem [32mvalid[36m;
[39m  ║ [31m                                    ^^^^^^
[39m19║ [36m}
[m
[36mLocation:  [mDuplicateAuditModifierErrorTest.klass:11:39[m
[36mFile:      [mDuplicateAuditModifierErrorTest.klass[m
[36mLine:      [m11[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
