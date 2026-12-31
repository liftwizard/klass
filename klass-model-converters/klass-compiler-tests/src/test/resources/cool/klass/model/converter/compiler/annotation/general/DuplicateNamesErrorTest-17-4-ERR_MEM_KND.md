```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'DuplicateTopLevelElement' has members named 'duplicateMember' of different kinds: data type property 'DuplicateTopLevelElement.duplicateMember', data type property 'DuplicateTopLevelElement.duplicateMember', parameterized property 'DuplicateTopLevelElement.duplicateMember', association end 'DuplicateTopLevelElement.duplicateMember' and association end 'DuplicateTopLevelElement.duplicateMember'.[m

At (DuplicateNamesErrorTest.klass:17:5)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35mclass [39mDuplicateTopLevelElement
[39m16║ [36m{
[39m17║     [39mduplicateMember[36m: [35mString [32mkey[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m18║     [39mduplicateMember[36m: [39mDuplicateTopLevelElement[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m20║     [39mduplicateMember[36m([39mduplicateParameter[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m, [39mduplicateParameter[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mDuplicateTopLevelElement[36m[[34m1[36m..[34m1[36m]
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m21║     [36m{
[39m22║         [32mthis[36m.[39mduplicateMember [35m== [39mduplicateParameter
[39m23║     [36m}
[39m24║ [36m}
[39m26║ [35massociation [39mDuplicateTopLevelElement
[39m27║ [36m{
[39m28║     [39mduplicateMember[36m: [39mDuplicateTopLevelElement[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m29║     [39mduplicateMember[36m: [39mDuplicateTopLevelElement[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^
[39m32║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:17:5[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
