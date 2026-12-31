```ansi
════════════════════════════════════════ [35mERR_PRJ_PRV[m ════════════════════════════════════════
[31mError: Projection 'ProjectionOnPrivateProperty' includes private property 'RelatedClass.classWithPrivatePropertyId'.[m

At (PrivatePropertyInProjectionErrorTest.klass:23:5)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mRelatedClass
[39m  ║ [31m      [38;5;8m------------
[39m 9║ [36m{
[39m11║     [39mclassWithPrivatePropertyId[36m: [35mLong [32mprivate[36m;
[39m  ║ [31m    [38;5;8m--------------------------       [31m^^^^^^^
[39m12║ [36m}
[39m20║ [35mprojection [39mProjectionOnPrivateProperty [35mon [39mRelatedClass
[39m  ║ [31m                                          [38;5;8m------------
[39m21║ [36m{
[39m23║     [39mclassWithPrivatePropertyId[36m: [34m"classWithPrivatePropertyId"[36m,
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m24║ [36m}
[m
[36mLocation:  [mPrivatePropertyInProjectionErrorTest.klass:23:5[m
[36mFile:      [mPrivatePropertyInProjectionErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
