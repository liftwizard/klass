```ansi
════════════════════════════════════════ [35mERR_DUP_MOD[m ════════════════════════════════════════
[31mError: Duplicate modifier 'owned'.[m

At (DuplicateModifierErrorTest.klass:17:32)

[39m 1║ [35mpackage [39mdummy
[39m14║ [35massociation [39mDummyAssociation
[39m15║ [36m{
[39m16║     [39mparent[36m: [39mDummyParent[36m[[34m1[36m..[34m1[36m][36m;
[39m17║     [39mchildren[36m: [39mDummyChild[36m[[34m0[36m..[34m*[36m] [32mowned [32mowned[36m;
[39m  ║ [31m                               ^^^^^ ^^^^^
[39m20║ [36m}
[m
[36mLocation:  [mDuplicateModifierErrorTest.klass:17:32[m
[36mFile:      [mDuplicateModifierErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
