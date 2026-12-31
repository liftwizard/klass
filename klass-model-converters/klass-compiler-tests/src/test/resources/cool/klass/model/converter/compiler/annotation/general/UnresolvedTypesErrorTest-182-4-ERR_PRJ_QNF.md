```ansi
════════════════════════════════════════ [35mERR_PRJ_QNF[m ════════════════════════════════════════
[31mError: Cannot find classifier 'ThirdUnresolvedSubclass' that qualifies projection member 'other'.[m

At (UnresolvedTypesErrorTest.klass:182:5)

[39m  1║ [35mpackage [39mdummy
[39m177║ [35mprojection [39mProjectionWithUnresolvedQualifiers [35mon [39mParent
[39m178║ [36m{
[39m182║     [39mThirdUnresolvedSubclass[36m.[39mother [36m: [34m"Other"[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m188║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:182:5[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m182[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
