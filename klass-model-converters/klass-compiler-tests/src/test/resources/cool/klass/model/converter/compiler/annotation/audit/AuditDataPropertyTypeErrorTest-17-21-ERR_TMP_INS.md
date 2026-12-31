```ansi
════════════════════════════════════════ [35mERR_TMP_INS[m ════════════════════════════════════════
[31mError: Expected type 'TemporalInstant' for temporal property but found 'DummyEnumeration'.[m

At (AuditDataPropertyTypeErrorTest.klass:17:22)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m13║ [35mclass [39mDummyClass [32msystemTemporal [32mversioned [32maudited
[39m14║ [36m{
[39m17║     [39msystemFrom     [36m: [39mDummyEnumeration [32msystem [32mfrom[36m;
[39m  ║ [31m                     ^^^^^^^^^^^^^^^^ ^^^^^^ ^^^^
[39m22║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:17:22[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m22
═════════════════════════════════════════════════════════════════════════════════════════════
```
