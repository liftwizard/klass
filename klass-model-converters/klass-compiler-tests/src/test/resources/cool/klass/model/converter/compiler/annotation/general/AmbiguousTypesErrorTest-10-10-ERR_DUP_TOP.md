```ansi
════════════════════════════════════════ [35mERR_DUP_TOP[m ════════════════════════════════════════
[31mError: Duplicate top level item name: 'AmbiguousInterface'.[m

At (AmbiguousTypesErrorTest.klass:10:11)

[39m 1║ [35mpackage [39mdummy
[39m10║ [35minterface [39mAmbiguousInterface [36m{[36m}
[39m  ║ [31m          ^^^^^^^^^^^^^^^^^^
[39m11║ [35minterface [39mAmbiguousInterface [36m{[36m}
[39m  ║ [31m          ^^^^^^^^^^^^^^^^^^
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:10:11[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m10[m
[36mCharacter: [m11
═════════════════════════════════════════════════════════════════════════════════════════════
```
