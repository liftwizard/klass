```ansi
════════════════════════════════════════ [35mERR_PRJ_PPR[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithUnresolved' includes parameterized properties [ClassWithUnresolved.unresolvedParameterizedProperty]. Projections with parameterized properties are not supported yet.[m

At (UnresolvedTypesErrorTest.klass:39:5)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mClassWithUnresolved [35mextends [39mUnresolvedClass [35mimplements [39mUnresolvedInterface1[36m, [39mUnresolvedInterface2
[39m  ║ [31m      [38;5;8m-------------------
[39m 9║ [36m{
[39m12║     [39munresolvedParameterizedProperty[36m([36m)[36m: [39mUnresolvedClass[36m[[34m1[36m..[34m1[36m]
[39m13║     [36m{
[39m14║         [32mthis[36m.[39munresolvedEnumerationProperty [35m== [39mUnresolvedEnumeration[36m.[39munresolvedEnumerationLiteral
[39m15║     [36m}
[39m16║ [36m}
[39m35║ [35mprojection [39mProjectionWithUnresolved [35mon [39mClassWithUnresolved
[39m  ║ [31m                                       [38;5;8m-------------------
[39m36║ [36m{
[39m39║     [39munresolvedParameterizedProperty[36m: [36m{
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m41║     [36m}[36m,
[39m47║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:39:5[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m39[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
