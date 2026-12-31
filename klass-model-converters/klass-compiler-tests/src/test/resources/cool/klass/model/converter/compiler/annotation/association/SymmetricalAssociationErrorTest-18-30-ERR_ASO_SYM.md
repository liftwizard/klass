```ansi
════════════════════════════════════════ [35mERR_ASO_SYM[m ════════════════════════════════════════
[31mError: Association 'DummyAssociationWithoutRelationship' is perfectly symmetrical, so foreign keys cannot be inferred. To break the symmetry, make one end owned, or make one end required and the other end optional.[m

At (SymmetricalAssociationErrorTest.klass:18:31)

[39m 1║ [35mpackage [39mdummy
[39m16║ [35massociation [39mDummyAssociationWithoutRelationship
[39m17║ [36m{
[39m18║     [39moptionalSource[36m: [39mDummyClass[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m                              ^^^^^^
[39m19║     [39moptionalTarget[36m: [39mDummyClass[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m                              ^^^^^^
[39m20║ [36m}
[m
[36mLocation:  [mSymmetricalAssociationErrorTest.klass:18:31[m
[36mFile:      [mSymmetricalAssociationErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
