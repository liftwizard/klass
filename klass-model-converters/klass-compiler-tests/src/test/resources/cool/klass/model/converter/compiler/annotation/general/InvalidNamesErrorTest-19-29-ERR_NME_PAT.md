```ansi
════════════════════════════════════════ [35mERR_NME_PAT[m ════════════════════════════════════════
[31mError: Name must match pattern ^[a-z][a-zA-Z0-9]*$ but was 'BadParameter'.[m

At (InvalidNamesErrorTest.klass:19:30)

[39m 1║ [35mpackage [39mBADPACKAGE
[39m14║ [35mclass [39mbadClass
[39m15║ [36m{
[39m19║     [39mBadParameterizedProperty[36m([39mBadParameter[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mbadClass[36m[[34m1[36m..[34m1[36m]
[39m  ║ [31m                             ^^^^^^^^^^^^
[39m20║     [36m{
[39m21║         [32mthis[36m.[39mBadPrimitiveProperty [35m== [39mBadParameter
[39m22║     [36m}
[39m38║ [36m}
[m
[36mLocation:  [mInvalidNamesErrorTest.klass:19:30[m
[36mFile:      [mInvalidNamesErrorTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m30
═════════════════════════════════════════════════════════════════════════════════════════════
```
