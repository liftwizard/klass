```ansi
════════════════════════════════════════ [35mERR_ADT_MOD[m ════════════════════════════════════════
[31mError: Modifiers [userId] require one 'user' class in the domain model.[m

At (ModifiersWithoutUserClassErrorTest.klass:16:24)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m14║ [35mclass [39mUser
[39m15║ [36m{
[39m16║     [39muserId[36m: [35mString [32mkey [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                       ^^^^^^
[39m17║ [36m}
[m
[36mLocation:  [mModifiersWithoutUserClassErrorTest.klass:16:24[m
[36mFile:      [mModifiersWithoutUserClassErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m24
═════════════════════════════════════════════════════════════════════════════════════════════
```
