```ansi
════════════════════════════════════════ [35mERR_MTM_TRN[m ════════════════════════════════════════
[31mError: Many-to-many association 'TransientEnd' must not relate transient class 'Draft'.[m

At (ManyToManyAssociationErrorTest.klass:147:5)

[39m  1║ [35mpackage [39mdummy
[39m146║ [35mclass [39mDraft
[39m147║     [32mtransient
[39m   ║ [31m    ^^^^^^^^^
[39m148║ [36m{
[39m150║ [36m}
[39m157║ [35massociation [39mTransientEnd
[39m158║ [36m{
[39m159║     [39mdrafts   [36m: [39mDraft[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m               ^^^^^
[39m160║     [39mreviewers[36m: [39mReviewer[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m161║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:147:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m147[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
