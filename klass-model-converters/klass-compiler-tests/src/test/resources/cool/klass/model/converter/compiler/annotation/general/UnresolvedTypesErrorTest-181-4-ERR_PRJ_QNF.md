```ansi
════════════════════════════════════════ [35mERR_PRJ_QNF[m ════════════════════════════════════════
[31mError: Cannot find classifier 'SecondUnresolvedSubclass' that qualifies projection member 'value'.[m

At (UnresolvedTypesErrorTest.klass:181:5)

[39m  1║ [35mpackage [39mdummy
[39m177║ [35mprojection [39mProjectionWithUnresolvedQualifiers [35mon [39mParent
[39m178║ [36m{
[39m181║     [39mSecondUnresolvedSubclass[36m.[39mvalue[36m: [34m"Value"[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^
[39m188║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:181:5[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m181[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
