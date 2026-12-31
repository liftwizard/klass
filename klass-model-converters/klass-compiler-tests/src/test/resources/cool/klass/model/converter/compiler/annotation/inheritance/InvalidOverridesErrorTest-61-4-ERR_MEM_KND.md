```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithAssociationEnds' has multiple association ends named 'inheritedAssociationEnd': association end 'SubClassWithAssociationEnds.inheritedAssociationEnd' and inherited association end 'SuperClassWithMembers.inheritedAssociationEnd'.[m

At (InvalidOverridesErrorTest.klass:61:5)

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
[39m42║ [35mclass [39mSubClassWithAssociationEnds
[39m  ║ [31m      [38;5;8m---------------------------
[39m43║     [35mextends [39mSuperClassWithMembers
[39m  ║ [31m            [38;5;8m---------------------
[39m44║ [36m{
[39m48║ [36m}
[39m58║ [35massociation [39mSubClassWithAssociationEndsHasInheritedAssociationEnd
[39m59║ [36m{
[39m60║     [39msubClassesWithInheritedAssociationEnd[36m: [39mSubClassWithAssociationEnds[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m                                           [38;5;8m---------------------------
[39m61║     [39minheritedAssociationEnd[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m64║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:61:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m61[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
