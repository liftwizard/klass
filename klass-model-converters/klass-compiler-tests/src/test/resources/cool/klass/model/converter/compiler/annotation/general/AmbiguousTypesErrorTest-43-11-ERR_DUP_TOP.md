```ansi
════════════════════════════════════════ [35mERR_DUP_TOP[m ════════════════════════════════════════
[31mError: Duplicate top level item name: 'AmbiguousProjection'.[m

At (AmbiguousTypesErrorTest.klass:43:12)

[39m 1║ [35mpackage [39mdummy
[39m43║ [35mprojection [39mAmbiguousProjection [35mon [39mGoodClass [36m{[36m}
[39m  ║ [31m           ^^^^^^^^^^^^^^^^^^^
[39m44║ [35mprojection [39mAmbiguousProjection [35mon [39mGoodClass [36m{[36m}
[39m  ║ [31m           ^^^^^^^^^^^^^^^^^^^
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:43:12[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m12
═════════════════════════════════════════════════════════════════════════════════════════════
```
