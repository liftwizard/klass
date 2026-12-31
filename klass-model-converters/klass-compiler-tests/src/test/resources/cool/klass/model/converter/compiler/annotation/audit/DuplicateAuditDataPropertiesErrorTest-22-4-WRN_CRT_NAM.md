```ansi
════════════════════════════════════════ [35mWRN_CRT_NAM[m ════════════════════════════════════════
[33mWarning: Expected createdBy property 'DummyClass.createdById2' to be named 'createdById'.[m

At (DuplicateAuditDataPropertiesErrorTest.klass:22:5)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m22║     [39mcreatedById2    [36m: [35mString [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [33m    ^^^^^^^^^^^^             ^^^^^^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:22:5[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m22[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
