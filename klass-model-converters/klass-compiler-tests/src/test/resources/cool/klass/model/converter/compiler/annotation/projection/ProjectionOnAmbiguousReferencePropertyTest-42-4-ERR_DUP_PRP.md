```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'Owner.items'.[m

At (ProjectionOnAmbiguousReferencePropertyTest.klass:42:5)

[39m 1║ [35mpackage [39mdummy
[39m39║ [35minterface [39mOwner
[39m40║ [36m{
[39m42║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^
[39m43║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^
[39m44║ [36m}
[m
[36mLocation:  [mProjectionOnAmbiguousReferencePropertyTest.klass:42:5[m
[36mFile:      [mProjectionOnAmbiguousReferencePropertyTest.klass[m
[36mLine:      [m42[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
