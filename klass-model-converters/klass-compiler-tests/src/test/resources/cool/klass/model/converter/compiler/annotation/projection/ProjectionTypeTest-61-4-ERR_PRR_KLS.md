```ansi
════════════════════════════════════════ [35mERR_PRR_KLS[m ════════════════════════════════════════
[31mError: Type mismatch: 'Parent.children' has type 'Child' but 'ParentProjection' has type 'Parent'.[m

At (ProjectionTypeTest.klass:61:5)

[39m 1║ [35mpackage [39mdummy
[39m21║ [35massociation [39mParentHasChild
[39m22║ [36m{
[39m23║     [39mparent[36m: [39mParent[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m            [38;5;8m------
[39m24║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    [38;5;8m--------  [31m^^^^^
[39m25║ [36m}
[39m54║ [35mprojection [39mParentProjection [35mon [39mParent
[39m  ║ [31m           [38;5;8m----------------    [31m^^^^^^
[39m55║ [36m{
[39m57║ [36m}
[39m59║ [35mprojection [39mProjection3 [35mon [39mParent
[39m  ║ [31m                          [38;5;8m------
[39m60║ [36m{
[39m61║     [39mchildren[36m: [39mParentProjection[36m,
[39m  ║ [31m    [38;5;8m--------  ----------------
[39m62║ [36m}
[m
[36mLocation:  [mProjectionTypeTest.klass:61:5[m
[36mFile:      [mProjectionTypeTest.klass[m
[36mLine:      [m61[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
