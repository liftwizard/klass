```ansi
════════════════════════════════════════ [35mERR_ASO_OWN[m ════════════════════════════════════════
[31mError: Both association ends are owned in 'DoubleOwnedAssociation'. At most one end may be owned.[m

At (DoubleOwnedAssociationErrorTest.klass:15:33)

[39m 1║ [35mpackage [39mdummy
[39m13║ [35massociation [39mDoubleOwnedAssociation
[39m14║ [36m{
[39m15║     [39msource[36m: [39mExampleClass1[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                                ^^^^^
[39m16║     [39mtarget[36m: [39mExampleClass2[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m                                ^^^^^
[39m19║ [36m}
[m
[36mLocation:  [mDoubleOwnedAssociationErrorTest.klass:15:33[m
[36mFile:      [mDoubleOwnedAssociationErrorTest.klass[m
[36mLine:      [m15[m
[36mCharacter: [m33
═════════════════════════════════════════════════════════════════════════════════════════════
```
