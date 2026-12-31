```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'Parent.children'.[m

At (ProjectionOnAmbiguousReferencePropertyTest.klass:18:5)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35massociation [39mParentHasChild1
[39m16║ [36m{
[39m17║     [39mparent[36m: [39mParent[36m[[34m0[36m..[34m1[36m][36m;
[39m18║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^^^^
[39m21║ [36m}
[39m23║ [35massociation [39mParentHasChild2
[39m24║ [36m{
[39m25║     [39mparent2[36m: [39mParent[36m[[34m0[36m..[34m1[36m][36m;
[39m26║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^^^^
[39m29║ [36m}
[m
[36mLocation:  [mProjectionOnAmbiguousReferencePropertyTest.klass:18:5[m
[36mFile:      [mProjectionOnAmbiguousReferencePropertyTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
