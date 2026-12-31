```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithAssociationEnds' has members named 'inheritedDataTypeProperty' of different kinds: association end 'SubClassWithAssociationEnds.inheritedDataTypeProperty' and inherited data type property 'SuperClassWithMembers.inheritedDataTypeProperty'.[m

At (InvalidOverridesErrorTest.klass:53:5)

[39m 1║ [35mpackage [39mexample
[39m21║ [35mclass [39mSuperClassWithMembers
[39m  ║ [31m      [38;5;8m---------------------
[39m22║     [35mabstract
[39m23║ [36m{
[39m26║     [39minheritedDataTypeProperty[36m: [35mString[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m32║ [36m}
[39m42║ [35mclass [39mSubClassWithAssociationEnds
[39m  ║ [31m      [38;5;8m---------------------------
[39m43║     [35mextends [39mSuperClassWithMembers
[39m  ║ [31m            [38;5;8m---------------------
[39m44║ [36m{
[39m48║ [36m}
[39m50║ [35massociation [39mSubClassWithAssociationEndsHasInheritedDataTypeProperty
[39m51║ [36m{
[39m52║     [39msubClassesWithInheritedDataTypeProperty[36m: [39mSubClassWithAssociationEnds[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                                             [38;5;8m---------------------------
[39m53║     [39minheritedDataTypeProperty[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m56║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:53:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
