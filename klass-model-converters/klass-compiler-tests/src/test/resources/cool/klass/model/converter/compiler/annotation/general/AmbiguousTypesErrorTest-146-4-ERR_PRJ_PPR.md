```ansi
════════════════════════════════════════ [35mERR_PRJ_PPR[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithGoodClass' includes parameterized properties [GoodClass.goodParameterizedProperty3]. Projections with parameterized properties are not supported yet.[m

At (AmbiguousTypesErrorTest.klass:146:5)

[39m  1║ [35mpackage [39mdummy
[39m 19║ [35mclass [39mGoodClass
[39m   ║ [31m      [38;5;8m---------
[39m 20║ [36m{
[39m 37║     [39mgoodParameterizedProperty3[36m([36m)[36m: [39mGoodClass[36m[[34m1[36m..[34m1[36m]
[39m 38║     [36m{
[39m 39║         [32mthis[36m.[39mgoodProperty [35m== [39mGoodClass[36m.[39mgoodProperty
[39m 40║     [36m}
[39m 41║ [36m}
[39m140║ [35mprojection [39mProjectionWithGoodClass [35mon [39mGoodClass
[39m   ║ [31m                                      [38;5;8m---------
[39m141║ [36m{
[39m146║     [39mgoodParameterizedProperty3[36m: [34m"Header"[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m172║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:146:5[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m146[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
