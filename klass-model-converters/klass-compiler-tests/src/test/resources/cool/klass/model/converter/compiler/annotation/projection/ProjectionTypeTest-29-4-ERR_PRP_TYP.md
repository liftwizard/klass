```ansi
════════════════════════════════════════ [35mERR_PRP_TYP[m ════════════════════════════════════════
[31mError: Nested projection nodes require a reference property, but found a data type property 'Parent.enumProperty' with type 'ExampleEnumeration'.[m

At (ProjectionTypeTest.klass:29:5)

[39m 1║ [35mpackage [39mdummy
[39m 7║ [35mclass [39mParent
[39m  ║ [31m      [38;5;8m------
[39m 8║ [36m{
[39m10║     [39menumProperty[36m: [39mExampleEnumeration[36m;
[39m  ║ [31m                  ^^^^^^^^^^^^^^^^^^
[39m12║ [36m}
[39m27║ [35mprojection [39mProjection1 [35mon [39mParent
[39m  ║ [31m                          [38;5;8m------
[39m28║ [36m{
[39m29║     [39menumProperty[36m: [36m{
[39m  ║ [31m                  ^
[39m31║     [36m}[36m,
[39m  ║ [31m    ^
[39m39║ [36m}
[m
[36mLocation:  [mProjectionTypeTest.klass:29:5[m
[36mFile:      [mProjectionTypeTest.klass[m
[36mLine:      [m29[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
