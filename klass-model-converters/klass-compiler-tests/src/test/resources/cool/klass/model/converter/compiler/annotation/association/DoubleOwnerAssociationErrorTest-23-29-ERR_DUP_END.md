```ansi
════════════════════════════════════════ [35mERR_DUP_END[m ════════════════════════════════════════
[33mWarning: Multiple owned association ends point at 'OwnedClass'.[m

At (DoubleOwnerAssociationErrorTest.klass:23:30)

[39m 1║ [35mpackage [39mdummy
[39m20║ [35massociation [39mOwner1HasOwnedAssociation
[39m21║ [36m{
[39m22║     [39mowner1[36m: [39mOwnerClass1[36m[[34m1[36m..[34m1[36m][36m;
[39m23║     [39mowned [36m: [39mOwnedClass[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m  ║ [33m                             ^^^^^
[39m26║ [36m}
[39m28║ [35massociation [39mOwner2HasOwnedAssociation
[39m29║ [36m{
[39m30║     [39mowner2[36m: [39mOwnerClass2[36m[[34m1[36m..[34m1[36m][36m;
[39m31║     [39mowned [36m: [39mOwnedClass[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m  ║ [33m                             ^^^^^
[39m34║ [36m}
[m
[36mLocation:  [mDoubleOwnerAssociationErrorTest.klass:23:30[m
[36mFile:      [mDoubleOwnerAssociationErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
