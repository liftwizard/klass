```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [lastUpdatedBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:23:30)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m23║     [39mlastUpdatedById1[36m: [35mString [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                             ^^^^^^^^^^^^^
[39m24║     [39mlastUpdatedById2[36m: [35mString [32mlastUpdatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                             ^^^^^^^^^^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:23:30[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
