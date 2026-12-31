```ansi
════════════════════════════════════════ [35mERR_NME_PAT[m ════════════════════════════════════════
[31mError: Name must match pattern ^[a-z][a-zA-Z0-9]*$ but was 'BadAssociationEndTarget'.[m

At (InvalidNamesErrorTest.klass:43:5)

[39m 1║ [35mpackage [39mBADPACKAGE
[39m40║ [35massociation [39mbadAssociation
[39m41║ [36m{
[39m42║     [39mBadAssociationEndSource[36m: [39mbadClass[36m[[34m1[36m..[34m1[36m][36m;
[39m43║     [39mBadAssociationEndTarget[36m: [39mbadClass[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m46║ [36m}
[m
[36mLocation:  [mInvalidNamesErrorTest.klass:43:5[m
[36mFile:      [mInvalidNamesErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
