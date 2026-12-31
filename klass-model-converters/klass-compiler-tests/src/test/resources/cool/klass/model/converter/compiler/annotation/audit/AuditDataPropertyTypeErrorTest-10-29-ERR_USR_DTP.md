```ansi
════════════════════════════════════════ [35mERR_USR_DTP[m ════════════════════════════════════════
[31mError: Expected type 'String' but was 'DummyEnumeration' for 'userId' property 'User.id'.[m

At (AuditDataPropertyTypeErrorTest.klass:10:30)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m 8║ [35muser [39mUser [32msystemTemporal [32mversioned
[39m 9║ [36m{
[39m10║     [39mid[36m: [39mDummyEnumeration [32mkey [32muserId [32mmaximumLength[36m([34m256[36m)[36m;
[39m  ║ [31m        ^^^^^^^^^^^^^^^^     ^^^^^^
[39m11║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:10:30[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m10[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
