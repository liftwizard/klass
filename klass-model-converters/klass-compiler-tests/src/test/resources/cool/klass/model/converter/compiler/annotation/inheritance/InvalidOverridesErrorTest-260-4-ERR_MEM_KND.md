```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithParameterizedPropertyNamedInBothParents' has members named 'sharedParameterizedProperty' of different kinds: parameterized property 'SubClassWithParameterizedPropertyNamedInBothParents.sharedParameterizedProperty', inherited parameterized property 'SuperClassWithSharedParameterizedProperty.sharedParameterizedProperty' and inherited data type property 'InterfaceWithSharedParameterizedPropertyName.sharedParameterizedProperty'.[m

At (InvalidOverridesErrorTest.klass:260:5)

[39m  1║ [35mpackage [39mexample
[39m240║ [35mclass [39mSuperClassWithSharedParameterizedProperty
[39m   ║ [31m      [38;5;8m-----------------------------------------
[39m241║     [35mabstract
[39m242║ [36m{
[39m245║     [39msharedParameterizedProperty[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m246║     [36m{
[39m247║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m248║     [36m}
[39m249║ [36m}
[39m251║ [35minterface [39mInterfaceWithSharedParameterizedPropertyName
[39m   ║ [31m          [38;5;8m--------------------------------------------
[39m252║ [36m{
[39m253║     [39msharedParameterizedProperty[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m254║ [36m}
[39m256║ [35mclass [39mSubClassWithParameterizedPropertyNamedInBothParents
[39m257║     [35mextends [39mSuperClassWithSharedParameterizedProperty
[39m   ║ [31m            [38;5;8m-----------------------------------------
[39m258║     [35mimplements [39mInterfaceWithSharedParameterizedPropertyName
[39m   ║ [31m               [38;5;8m--------------------------------------------
[39m259║ [36m{
[39m260║     [39msharedParameterizedProperty[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m261║     [36m{
[39m262║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m263║     [36m}
[39m264║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:260:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m260[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
