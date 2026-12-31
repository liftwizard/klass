```ansi
════════════════════════════════════════ [35mERR_AUD_DTP[m ════════════════════════════════════════
[31mError: Expected type 'String' but was 'DummyEnumeration' for 'createdBy' property 'DummyClass.createdById'.[m

At (AuditDataPropertyTypeErrorTest.klass:19:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m13║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m14║ [36m{
[39m19║     [39mcreatedById    [36m: [39mDummyEnumeration [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                     ^^^^^^^^^^^^^^^^ ^^^^^^^^^
[39m22║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:19:39[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
