```ansi
════════════════════════════════════════ [35mERR_VAR_REF[m ════════════════════════════════════════
[31mError: Cannot find parameter 'irrelevantParameter'.[m

At (UnresolvedTypesErrorTest.klass:171:54)

[39m  1║ [35mpackage [39mdummy
[39m165║ [35mservice [39mUnresolvedClassResource [35mon [39mUnresolvedClass
[39m166║ [36m{
[39m167║     [36m/[39mfake
[39m168║         [32mGET
[39m169║         [36m{
[39m171║             [35mcriteria    [36m: [32mthis[36m.[39mirrelevantProperty [35m== [39mirrelevantParameter[36m;
[39m   ║ [31m                                                     ^^^^^^^^^^^^^^^^^^^
[39m174║         [36m}
[39m175║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:171:54[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m171[m
[36mCharacter: [m54
═════════════════════════════════════════════════════════════════════════════════════════════
```
