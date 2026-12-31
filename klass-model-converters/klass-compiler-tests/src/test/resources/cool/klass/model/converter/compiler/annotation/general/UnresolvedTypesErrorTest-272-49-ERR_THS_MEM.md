```ansi
════════════════════════════════════════ [35mERR_THS_MEM[m ════════════════════════════════════════
[31mError: Cannot find member '.irrelevantProperty'.[m

At (UnresolvedTypesErrorTest.klass:272:50)

[39m  1║ [35mpackage [39mdummy
[39m102║ [35massociation [39mParentDoesNotHaveUnresolvedClass
[39m103║ [36m{
[39m104║     [39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m][36m;
[39m105║     [39munresolvedClasses[36m: [39mUnresolvedClass[36m[[34m0[36m..[34m*[36m][36m;
[39m108║ [36m}
[39m266║ [35mservice [39mParentResource [35mon [39mParent
[39m267║ [36m{
[39m268║     [36m/[39mparentsThroughUnresolvedClass
[39m269║         [32mGET
[39m270║         [36m{
[39m272║             [35mcriteria    [36m: [32mthis[36m.[39munresolvedClasses[36m.[39mirrelevantProperty [35m== [34m"irrelevant"[36m;
[39m   ║ [31m                                                 ^^^^^^^^^^^^^^^^^^
[39m274║         [36m}
[39m282║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:272:50[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m272[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
