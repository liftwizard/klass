```ansi
════════════════════════════════════════ [35mERR_PPR_TYP[m ════════════════════════════════════════
[31mError: Projection reference 'ChildProjection' requires a reference property, but found a data type property 'Parent.key' with type 'String'.[m

At (ProjectionTypeTest.klass:51:5)

[39m 1║ [35mpackage [39mdummy
[39m 7║ [35mclass [39mParent
[39m  ║ [31m      [38;5;8m------
[39m 8║ [36m{
[39m 9║     [39mkey[36m: [35mString [32mkey[36m;
[39m  ║ [31m         ^^^^^^
[39m12║ [36m}
[39m47║ [35mprojection [39mProjection2 [35mon [39mParent
[39m  ║ [31m                          [38;5;8m------
[39m48║ [36m{
[39m51║     [39mkey[36m: [39mChildProjection[36m,
[39m  ║ [31m         ^^^^^^^^^^^^^^^
[39m52║ [36m}
[m
[36mLocation:  [mProjectionTypeTest.klass:51:5[m
[36mFile:      [mProjectionTypeTest.klass[m
[36mLine:      [m51[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
