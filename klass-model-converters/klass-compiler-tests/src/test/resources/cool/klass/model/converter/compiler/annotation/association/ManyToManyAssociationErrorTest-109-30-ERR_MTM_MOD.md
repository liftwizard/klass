```ansi
════════════════════════════════════════ [35mERR_MTM_MOD[m ════════════════════════════════════════
[31mError: Expected the modifiers of 'Actor.movies', an end of many-to-many association 'InvalidModifier', to be one of [owned] but found [final].[m

At (ManyToManyAssociationErrorTest.klass:109:31)

[39m  1║ [35mpackage [39mdummy
[39m106║ [35massociation [39mInvalidModifier
[39m107║ [36m{
[39m108║     [39mactors[36m: [39mActor[36m[[34m0[36m..[34m*[36m][36m;
[39m109║     [39mmovies[36m: [39mMovie[36m[[34m0[36m..[34m*[36m] [32mowned [32mfinal[36m;
[39m   ║ [31m                              ^^^^^
[39m110║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:109:31[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m109[m
[36mCharacter: [m31
═════════════════════════════════════════════════════════════════════════════════════════════
```
