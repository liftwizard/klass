```ansi
════════════════════════════════════════ [35mERR_PRJ_TYP[m ════════════════════════════════════════
[31mError: Leaf projection nodes require a data type property, but found a reference property 'Parent.children' with type 'Child'[m

At (ProjectionTypeTest.klass:38:5)

[39m 1║ [35mpackage [39mdummy
[39m21║ [35massociation [39mParentHasChild
[39m22║ [36m{
[39m23║     [39mparent[36m: [39mParent[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m            [38;5;8m------
[39m24║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m              ^^^^^
[39m25║ [36m}
[39m27║ [35mprojection [39mProjection1 [35mon [39mParent
[39m  ║ [31m                          [38;5;8m------
[39m28║ [36m{
[39m38║     [39mchildren[36m: [34m"Header"[36m,
[39m  ║ [31m              ^^^^^^^^
[39m39║ [36m}
[m
[36mLocation:  [mProjectionTypeTest.klass:38:5[m
[36mFile:      [mProjectionTypeTest.klass[m
[36mLine:      [m38[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
