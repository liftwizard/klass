```ansi
════════════════════════════════════════ [35mERR_DUP_PAR[m ════════════════════════════════════════
[31mError: Duplicate parameter: 'ambiguousParameter'.[m

At (AmbiguousTypesErrorTest.klass:188:12)

[39m  1║ [35mpackage [39mdummy
[39m179║ [35mservice [39mGoodClassResource [35mon [39mGoodClass
[39m180║ [36m{
[39m188║     [36m/[39murl2[36m/[36m{[39mambiguousParameter[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}[36m/[36m{[39mambiguousParameter[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}
[39m   ║ [31m           ^^^^^^^^^^^^^^^^^^                 ^^^^^^^^^^^^^^^^^^
[39m202║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:188:12[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m188[m
[36mCharacter: [m12
═════════════════════════════════════════════════════════════════════════════════════════════
```
