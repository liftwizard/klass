```ansi
════════════════════════════════════════ [35mERR_MEM_EXP[m ════════════════════════════════════════
[31mError: Cannot find member '.irrelevantEnd'.[m

At (UnresolvedTypesErrorTest.klass:290:32)

[39m  1║ [35mpackage [39mdummy
[39m284║ [35mservice [39mUnresolvedClassThroughEndResource [35mon [39mUnresolvedClass
[39m285║ [36m{
[39m286║     [36m/[39munresolvedClassThroughEnd
[39m287║         [32mGET
[39m288║         [36m{
[39m290║             [35mcriteria    [36m: [32mthis[36m.[39mirrelevantEnd[36m.[39mirrelevantProperty [35m== [34m"irrelevant"[36m;
[39m   ║ [31m                               ^^^^^^^^^^^^^
[39m292║         [36m}
[39m293║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:290:32[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m290[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
