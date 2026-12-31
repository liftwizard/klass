```ansi
════════════════════════════════════════ [35mERR_PRJ_QNF[m ════════════════════════════════════════
[31mError: Cannot find classifier 'UnresolvedClass' that qualifies projection member 'irrelevantProperty'.[m

At (UnresolvedTypesErrorTest.klass:46:5)

[39m 1║ [35mpackage [39mdummy
[39m35║ [35mprojection [39mProjectionWithUnresolved [35mon [39mClassWithUnresolved
[39m36║ [36m{
[39m46║     [39mUnresolvedClass[36m.[39mirrelevantProperty[36m: [34m"Header"[36m,
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m47║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:46:5[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m46[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
