```ansi
════════════════════════════════════════ [35mERR_MTM_TMP[m ════════════════════════════════════════
[31mError: Many-to-many associations between validTemporal classes are not supported yet, but association 'ValidTemporalEnd' relates 'Shift'.[m

At (ManyToManyAssociationErrorTest.klass:130:5)

[39m  1║ [35mpackage [39mdummy
[39m129║ [35mclass [39mShift
[39m130║     [32mvalidTemporal
[39m   ║ [31m    ^^^^^^^^^^^^^
[39m131║ [36m{
[39m133║ [36m}
[39m140║ [35massociation [39mValidTemporalEnd
[39m141║ [36m{
[39m142║     [39mshifts [36m: [39mShift[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m             ^^^^^
[39m143║     [39mworkers[36m: [39mWorker[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m144║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:130:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m130[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
