```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithParameterizedProperties' has members named 'inheritedAssociationEnd' of different kinds: parameterized property 'SubClassWithParameterizedProperties.inheritedAssociationEnd' and inherited association end 'SuperClassWithMembers.inheritedAssociationEnd'.[m

At (InvalidOverridesErrorTest.klass:84:5)

[39m 1║ [35mpackage [39mexample
[39m21║ [35mclass [39mSuperClassWithMembers
[39m  ║ [31m      [38;5;8m---------------------
[39m22║     [35mabstract
[39m23║ [36m{
[39m32║ [36m}
[39m34║ [35massociation [39mSuperClassWithMembersHasInheritedAssociationEnd
[39m35║ [36m{
[39m36║     [39msuperClassesWithMembers[36m: [39mSuperClassWithMembers[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                             [38;5;8m---------------------
[39m37║     [39minheritedAssociationEnd[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m40║ [36m}
[39m81║ [35mclass [39mSubClassWithParameterizedProperties
[39m82║     [35mextends [39mSuperClassWithMembers
[39m  ║ [31m            [38;5;8m---------------------
[39m83║ [36m{
[39m84║     [39minheritedAssociationEnd[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m85║     [36m{
[39m86║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m87║     [36m}
[39m93║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:84:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m84[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
