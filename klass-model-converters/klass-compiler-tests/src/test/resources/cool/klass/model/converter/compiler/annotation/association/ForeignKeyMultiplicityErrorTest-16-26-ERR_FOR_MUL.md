```ansi
════════════════════════════════════════ [35mERR_FOR_MUL[m ════════════════════════════════════════
[31mError: Association end 'DummyOwned.ownerDummy' is required, with multiplicity [1..1], but foreign key 'DummyOwned.ownerId' is optional. The two properties must match.[m

At (ForeignKeyMultiplicityErrorTest.klass:16:27)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mDummyOwned
[39m  ║ [31m      [38;5;8m----------
[39m 9║ [36m{
[39m11║     [39mownerId[36m: [35mLong[36m? [32mprivate[36m;
[39m  ║ [31m    [38;5;8m-------      [31m^
[39m12║ [36m}
[39m14║ [35massociation [39mOwnedHasOwner
[39m15║ [36m{
[39m16║     [39mownerDummy[36m: [39mDummyOwner[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m                          ^^^^^^
[39m17║     [39mownedDummies[36m: [39mDummyOwned[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m  ║ [31m                  [38;5;8m----------
[39m19║     [35mrelationship [32mthis[36m.[39mid [35m== [39mDummyOwned[36m.[39mownerId
[39m  ║ [31m                                       [38;5;8m-------
[39m20║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:16:27[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
