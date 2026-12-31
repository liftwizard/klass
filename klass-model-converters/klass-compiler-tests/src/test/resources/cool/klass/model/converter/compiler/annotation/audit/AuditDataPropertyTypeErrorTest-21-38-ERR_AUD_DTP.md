```ansi
════════════════════════════════════════ [35mERR_AUD_DTP[m ════════════════════════════════════════
[31mError: Expected type 'String' but was 'DummyEnumeration' for 'lastUpdatedBy' property 'DummyClass.lastUpdatedById'.[m

At (AuditDataPropertyTypeErrorTest.klass:21:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m13║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m14║ [36m{
[39m21║     [39mlastUpdatedById[36m: [39mDummyEnumeration [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                     ^^^^^^^^^^^^^^^^ ^^^^^^^^^^^^^
[39m22║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:21:39[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m21[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
