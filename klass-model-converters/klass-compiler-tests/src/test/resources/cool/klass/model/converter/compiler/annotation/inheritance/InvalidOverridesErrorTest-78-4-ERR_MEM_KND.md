```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithDataTypeProperties' has members named 'inheritedParameterizedProperty' of different kinds: data type property 'SubClassWithDataTypeProperties.inheritedParameterizedProperty' and inherited parameterized property 'SuperClassWithMembers.inheritedParameterizedProperty'.[m

At (InvalidOverridesErrorTest.klass:78:5)

[39m 1║ [35mpackage [39mexample
[39m21║ [35mclass [39mSuperClassWithMembers
[39m  ║ [31m      [38;5;8m---------------------
[39m22║     [35mabstract
[39m23║ [36m{
[39m28║     [39minheritedParameterizedProperty[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m29║     [36m{
[39m30║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m31║     [36m}
[39m32║ [36m}
[39m74║ [35mclass [39mSubClassWithDataTypeProperties
[39m75║     [35mextends [39mSuperClassWithMembers
[39m  ║ [31m            [38;5;8m---------------------
[39m76║ [36m{
[39m78║     [39minheritedParameterizedProperty[36m: [35mString[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m79║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:78:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m78[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
