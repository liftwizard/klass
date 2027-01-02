```ansi
════════════════════════════════════════ [35mERR_MEM_EXP[m ════════════════════════════════════════
[31mError: Cannot find member '.irrelevantEnd'.[m

At (UnresolvedTypesErrorTest.klass:279:50)

[39m  1║ [35mpackage [39mdummy
[39m102║ [35massociation [39mParentDoesNotHaveUnresolvedClass
[39m103║ [36m{
[39m104║     [39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m][36m;
[39m105║     [39munresolvedClasses[36m: [39mUnresolvedClass[36m[[34m0[36m..[34m*[36m][36m;
[39m108║ [36m}
[39m266║ [35mservice [39mParentResource [35mon [39mParent
[39m267║ [36m{
[39m275║     [36m/[39mparentsThroughUnresolvedClassTwice
[39m276║         [32mGET
[39m277║         [36m{
[39m279║             [35mcriteria    [36m: [32mthis[36m.[39munresolvedClasses[36m.[39mirrelevantEnd[36m.[39mirrelevantProperty [35m== [34m"irrelevant"[36m;
[39m   ║ [31m                                                 ^^^^^^^^^^^^^
[39m281║         [36m}
[39m282║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:279:50[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m279[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
