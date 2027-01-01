```ansi
════════════════════════════════════════ [35mERR_MTM_COL[m ════════════════════════════════════════
[31mError: End 'Meter.systems' of many-to-many association 'LinkColumnMatchesSystemColumn' stores a value in [LINK_COLUMN_MATCHES_SYSTEM_COLUMN.SYSTEM_FROM], which holds the system time range.[m

At (ManyToManyAssociationErrorTest.klass:193:5)

[39m  1║ [35mpackage [39mdummy
[39m191║ [35massociation [39mLinkColumnMatchesSystemColumn
[39m192║ [36m{
[39m193║     [39msystems[36m: [39mSystem[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^^^
[39m194║     [39mmeters [36m: [39mMeter[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m195║ [36m}
[m
[36mLocation:  [mManyToManyAssociationErrorTest.klass:193:5[m
[36mFile:      [mManyToManyAssociationErrorTest.klass[m
[36mLine:      [m193[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
