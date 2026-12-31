```ansi
════════════════════════════════════════ [35mERR_DUP_TOP[m ════════════════════════════════════════
[31mError: Duplicate top level item name: 'DuplicateServiceGroupName'.[m

At (DuplicateNamesErrorTest.klass:98:9)

[39m  1║ [35mpackage [39mdummy
[39m 98║ [35mservice [39mDuplicateServiceGroupName [35mon [39mFirstClassWithService
[39m   ║ [31m        ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m 99║ [36m{
[39m105║ [36m}
[39m107║ [35mservice [39mDuplicateServiceGroupName [35mon [39mSecondClassWithService
[39m   ║ [31m        ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m108║ [36m{
[39m114║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:98:9[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m98[m
[36mCharacter: [m9
═════════════════════════════════════════════════════════════════════════════════════════════
```
