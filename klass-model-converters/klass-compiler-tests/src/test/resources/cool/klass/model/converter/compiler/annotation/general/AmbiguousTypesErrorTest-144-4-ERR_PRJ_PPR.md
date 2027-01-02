```ansi
════════════════════════════════════════ [35mERR_PRJ_PPR[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithGoodClass' includes parameterized properties [GoodClass.goodParameterizedProperty1]. Projections with parameterized properties are not supported yet.[m

At (AmbiguousTypesErrorTest.klass:144:5)

[39m  1║ [35mpackage [39mdummy
[39m 19║ [35mclass [39mGoodClass
[39m   ║ [31m      [38;5;8m---------
[39m 20║ [36m{
[39m 29║     [39mgoodParameterizedProperty1[36m([36m)[36m: [39mAmbiguousClass[36m[[34m1[36m..[34m1[36m]
[39m 30║     [36m{
[39m 31║         [32mthis[36m.[39mirrelevant [35m== [39mIrrelevantClass[36m.[39mirrelevantDataTypeProperty
[39m 32║     [36m}
[39m 41║ [36m}
[39m140║ [35mprojection [39mProjectionWithGoodClass [35mon [39mGoodClass
[39m   ║ [31m                                      [38;5;8m---------
[39m141║ [36m{
[39m144║     [39mgoodParameterizedProperty1[36m: [34m"Header"[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m172║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:144:5[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m144[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
