```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithAssociationEnds' has members named 'inheritedParameterizedProperty' of different kinds: association end 'SubClassWithAssociationEnds.inheritedParameterizedProperty' and inherited parameterized property 'SuperClassWithMembers.inheritedParameterizedProperty'.[m

At (InvalidOverridesErrorTest.klass:69:5)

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
[39m42║ [35mclass [39mSubClassWithAssociationEnds
[39m  ║ [31m      [38;5;8m---------------------------
[39m43║     [35mextends [39mSuperClassWithMembers
[39m  ║ [31m            [38;5;8m---------------------
[39m44║ [36m{
[39m48║ [36m}
[39m66║ [35massociation [39mSubClassWithAssociationEndsHasInheritedParameterizedProperty
[39m67║ [36m{
[39m68║     [39msubClassesWithInheritedParameterizedProperty[36m: [39mSubClassWithAssociationEnds[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                                                  [38;5;8m---------------------------
[39m69║     [39minheritedParameterizedProperty[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m72║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:69:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m69[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
