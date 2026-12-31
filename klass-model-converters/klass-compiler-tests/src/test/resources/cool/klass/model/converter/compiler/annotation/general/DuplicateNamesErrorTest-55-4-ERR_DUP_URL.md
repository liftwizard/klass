```ansi
════════════════════════════════════════ [35mERR_DUP_URL[m ════════════════════════════════════════
[31mError: Duplicate URL: '/duplicate/duplicate/{duplicate:String[1..1]}/{duplicate:Long[0..*]}' in service group for class 'DuplicateTopLevelElement'.[m

At (DuplicateNamesErrorTest.klass:55:5)

[39m 1║ [35mpackage [39mdummy
[39m53║ [35mservice [39mDuplicateTopLevelElement [35mon [39mDuplicateTopLevelElement
[39m54║ [36m{
[39m55║     [36m/[39mduplicate[36m/[39mduplicate[36m/[36m{[39mduplicate[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}[36m/[36m{[39mduplicate[36m: [35mLong[36m[[34m0[36m..[34m*[36m][36m}
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m60║     [36m/[39mduplicate[36m/[39mduplicate[36m/[36m{[39mdifferent[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}[36m/[36m{[39mduplicate[36m: [35mString[36m[[34m1[36m..[34m1[36m][36m}
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m66║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:55:5[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m55[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
