```ansi
════════════════════════════════════════ [35mERR_MTM_COL[m ════════════════════════════════════════
[31mError: Ends 'persons' and 'person' of many-to-many association 'SameSingularEndNames' both store a value in [SAME_SINGULAR_END_NAMES.PERSON_ID].[m

At (ManyToManyAssociationErrorTest.klass:175:5)

[39m  1║ [35mpackage [39mdummy
[39m173║ [35massociation [39mSameSingularEndNames
[39m174║ [36m{
[39m175║     [39mpersons[36m: [39mPerson[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^^^
[39m176║     [39mperson [36m: [39mClub[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m   ║ [31m    ^^^^^^
[39m177║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:175:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m175[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
