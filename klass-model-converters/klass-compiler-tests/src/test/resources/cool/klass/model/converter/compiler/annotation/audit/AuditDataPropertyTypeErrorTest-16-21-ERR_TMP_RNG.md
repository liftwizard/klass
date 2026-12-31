```ansi
════════════════════════════════════════ [35mERR_TMP_RNG[m ════════════════════════════════════════
[31mError: Expected type 'TemporalRange' for temporal property but found 'DummyEnumeration'.[m

At (AuditDataPropertyTypeErrorTest.klass:16:22)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m13║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m14║ [36m{
[39m16║     [39msystem         [36m: [39mDummyEnumeration [32msystem[36m;
[39m  ║ [31m                     ^^^^^^^^^^^^^^^^ ^^^^^^
[39m22║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:16:22[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m22
═════════════════════════════════════════════════════════════════════════════════════════════
```
