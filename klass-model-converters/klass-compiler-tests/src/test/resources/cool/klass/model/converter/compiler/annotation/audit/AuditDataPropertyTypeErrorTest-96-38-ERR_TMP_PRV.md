```ansi
════════════════════════════════════════ [35mERR_TMP_PRV[m ════════════════════════════════════════
[31mError: Primitive properties with type TemporalRange may not be private.[m

At (AuditDataPropertyTypeErrorTest.klass:96:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m93║ [35mclass [39mPrivateTemporalRange
[39m94║ [36m{
[39m96║     [39msystem    [36m: [35mTemporalRange[36m? [32msystem [32mprivate[36m;
[39m  ║ [31m                                      ^^^^^^^
[39m99║ [36m}
[m
[36mLocation:  [mAuditDataPropertyTypeErrorTest.klass:96:39[m
[36mFile:      [mAuditDataPropertyTypeErrorTest.klass[m
[36mLine:      [m96[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
