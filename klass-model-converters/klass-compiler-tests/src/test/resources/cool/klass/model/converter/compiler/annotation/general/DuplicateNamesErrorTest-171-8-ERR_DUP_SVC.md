```ansi
════════════════════════════════════════ [35mERR_DUP_SVC[m ════════════════════════════════════════
[31mError: Multiple service groups for class: 'dummy.DuplicateServiceGroupClass'.[m

At (DuplicateNamesErrorTest.klass:171:9)

[39m  1║ [35mpackage [39mdummy
[39m171║ [35mservice [39mFirstDuplicateServiceGroupResource [35mon [39mDuplicateServiceGroupClass
[39m   ║ [31m        ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m172║ [36m{
[39m180║ [36m}
[39m182║ [35mservice [39mSecondDuplicateServiceGroupResource [35mon [39mDuplicateServiceGroupClass
[39m   ║ [31m        ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m183║ [36m{
[39m191║ [36m}
[39m193║ [35mservice [39mThirdDuplicateServiceGroupResource [35mon [39mDuplicateServiceGroupClass
[39m   ║ [31m        ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m194║ [36m{
[39m202║ [36m}
[m
[36mLocation:  [mDuplicateNamesErrorTest.klass:171:9[m
[36mFile:      [mDuplicateNamesErrorTest.klass[m
[36mLine:      [m171[m
[36mCharacter: [m9
═════════════════════════════════════════════════════════════════════════════════════════════
```
