```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'DummyClass' with modifiers [createdBy].[m

At (DuplicateAuditDataPropertiesErrorTest.klass:21:30)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m10║ [35mclass [39mDummyClass
[39m11║     [32msystemTemporal
[39m12║     [32mversioned
[39m13║ [36m{
[39m21║     [39mcreatedById1    [36m: [35mString [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                             ^^^^^^^^^
[39m22║     [39mcreatedById2    [36m: [35mString [32mcreatedBy [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m                             ^^^^^^^^^
[39m25║ [36m}
[m
[36mLocation:  [mDuplicateAuditDataPropertiesErrorTest.klass:21:30[m
[36mFile:      [mDuplicateAuditDataPropertiesErrorTest.klass[m
[36mLine:      [m21[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
