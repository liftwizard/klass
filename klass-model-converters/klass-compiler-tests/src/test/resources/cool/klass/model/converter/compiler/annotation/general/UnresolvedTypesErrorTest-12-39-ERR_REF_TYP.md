```ansi
════════════════════════════════════════ [35mERR_REF_TYP[m ════════════════════════════════════════
[31mError: Cannot find class 'UnresolvedClass'.[m

At (UnresolvedTypesErrorTest.klass:12:40)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mClassWithUnresolved [35mextends [39mUnresolvedClass [35mimplements [39mUnresolvedInterface1[36m, [39mUnresolvedInterface2
[39m 9║ [36m{
[39m12║     [39munresolvedParameterizedProperty[36m([36m)[36m: [39mUnresolvedClass[36m[[34m1[36m..[34m1[36m]
[39m  ║ [31m                                       ^^^^^^^^^^^^^^^
[39m13║     [36m{
[39m14║         [32mthis[36m.[39munresolvedEnumerationProperty [35m== [39mUnresolvedEnumeration[36m.[39munresolvedEnumerationLiteral
[39m15║     [36m}
[39m16║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:12:40[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m12[m
[36mCharacter: [m40
═════════════════════════════════════════════════════════════════════════════════════════════
```
