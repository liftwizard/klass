```ansi
════════════════════════════════════════ [35mERR_PRJ_PRV[m ════════════════════════════════════════
[31mError: Projection 'ProjectionOnInferredPrivateProperty' includes private property 'AuditedClass.createdById'.[m

At (PrivatePropertyInProjectionErrorTest.klass:73:5)

[39m 1║ [35mpackage [39mdummy
[39m63║ [35mclass [39mAuditedClass
[39m  ║ [31m      [38;5;8m------------
[39m64║     [32msystemTemporal
[39m65║     [32maudited
[39m  ║ [31m    [32m^^^^^^^
[39m66║ [36m{
[39m +║     [39mcreatedById[36m: [35mString [32mcreatedBy [32mprivate [32muserId [32mfinal[36m;
[39m  ║ [31m    [38;5;8m+++++++++++                   [31m+++++++
[39m68║ [36m}
[39m70║ [35mprojection [39mProjectionOnInferredPrivateProperty [35mon [39mAuditedClass
[39m  ║ [31m                                                  [38;5;8m------------
[39m71║ [36m{
[39m73║     [39mcreatedById[36m: [34m"createdById"[36m,
[39m  ║ [31m    ^^^^^^^^^^^
[39m74║ [36m}
[m
[36mLocation:  [mPrivatePropertyInProjectionErrorTest.klass:73:5[m
[36mFile:      [mPrivatePropertyInProjectionErrorTest.klass[m
[36mLine:      [m73[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
