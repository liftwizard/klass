```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'ClassWithParameterizedProperty' has members named 'interfaceDataTypeProperty' of different kinds: parameterized property 'ClassWithParameterizedProperty.interfaceDataTypeProperty' and inherited data type property 'InterfaceWithDataTypeProperty.interfaceDataTypeProperty'.[m

At (InvalidOverridesErrorTest.klass:128:5)

[39m  1║ [35mpackage [39mexample
[39m118║ [35minterface [39mInterfaceWithDataTypeProperty
[39m   ║ [31m          [38;5;8m-----------------------------
[39m119║ [36m{
[39m120║     [39minterfaceDataTypeProperty[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m121║ [36m}
[39m123║ [35mclass [39mClassWithParameterizedProperty
[39m124║     [35mimplements [39mInterfaceWithDataTypeProperty
[39m   ║ [31m               [38;5;8m-----------------------------
[39m125║ [36m{
[39m128║     [39minterfaceDataTypeProperty[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m129║     [36m{
[39m130║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m131║     [36m}
[39m132║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:128:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m128[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
