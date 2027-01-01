```ansi
════════════════════════════════════════ [35mERR_FOR_ABS[m ════════════════════════════════════════
[31mError: Association end 'Person.passport' may not be final because it has no foreign keys. The foreign keys [Passport.personId] of association 'PersonHasPassport' belong to association end 'Passport.person'.[m

At (FinalAssociationEndWithoutForeignKeyErrorTest.klass:17:30)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mPassport
[39m  ║ [31m      [38;5;8m--------
[39m 9║ [36m{
[39m11║     [39mpersonId[36m: [35mLong [32mprivate [32mfinal[36m;
[39m  ║ [31m    [38;5;8m--------
[39m12║ [36m}
[39m14║ [35massociation [39mPersonHasPassport
[39m15║ [36m{
[39m16║     [39mperson[36m: [39mPerson[36m[[34m1[36m..[34m1[36m] [32mfinal[36m;
[39m17║     [39mpassport[36m: [39mPassport[36m[[34m0[36m..[34m1[36m] [32mfinal[36m;
[39m  ║ [31m              [38;5;8m--------       [31m^^^^^
[39m19║     [35mrelationship [32mthis[36m.[39mpersonId [35m== [39mPassport[36m.[39mpersonId
[39m  ║ [31m                                           [38;5;8m--------
[39m20║ [36m}
[m
[36mLocation:  [mFinalAssociationEndWithoutForeignKeyErrorTest.klass:17:30[m
[36mFile:      [mFinalAssociationEndWithoutForeignKeyErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
