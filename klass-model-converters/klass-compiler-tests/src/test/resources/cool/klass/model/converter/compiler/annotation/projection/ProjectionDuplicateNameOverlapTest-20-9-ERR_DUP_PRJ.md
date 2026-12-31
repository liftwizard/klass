```ansi
════════════════════════════════════════ [35mERR_DUP_PRJ[m ════════════════════════════════════════
[31mError: Duplicate member: 'name'.[m

At (ProjectionDuplicateNameOverlapTest.klass:20:10)

[39m 1║ [35mpackage [39mdummy
[39m17║ [35mprojection [39mBaseProjection [35mon [39mBase
[39m18║ [36m{
[39m20║     [39mBase[36m.[39mname[36m: [34m"Name"[36m,
[39m  ║ [31m         ^^^^
[39m21║     [39mSub[36m.[39mname[36m: [34m"Name"[36m,
[39m  ║ [31m        ^^^^
[39m22║     [39mname[36m: [34m"Name"[36m,
[39m  ║ [31m    ^^^^
[39m23║ [36m}
[m
[36mLocation:  [mProjectionDuplicateNameOverlapTest.klass:20:10[m
[36mFile:      [mProjectionDuplicateNameOverlapTest.klass[m
[36mLine:      [m20[m
[36mCharacter: [m10
═════════════════════════════════════════════════════════════════════════════════════════════
```
