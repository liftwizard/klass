```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Class 'SuperClassWithUnrelatedInterfaces' inherits properties [FirstUnrelatedInterface.unrelatedKey, SecondUnrelatedInterface.unrelatedKey] from unrelated interfaces. Expected 'SuperClassWithUnrelatedInterfaces' to declare [unrelatedKey].[m

At (CriteriaTypeMismatchErrorTest.klass:142:16)

[39m  1║ [35mpackage [39mdummy
[39m 64║ [35minterface [39mFirstUnrelatedInterface
[39m   ║ [31m          [38;5;8m-----------------------
[39m 65║ [36m{
[39m 66║     [39munrelatedKey[36m: [35mString[36m?[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m 67║ [36m}
[39m 69║ [35minterface [39mSecondUnrelatedInterface
[39m   ║ [31m          [38;5;8m------------------------
[39m 70║ [36m{
[39m 71║     [39munrelatedKey[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^^^^^^^^
[39m 72║ [36m}
[39m140║ [35mclass [39mSuperClassWithUnrelatedInterfaces
[39m141║     [35mabstract
[39m142║     [35mimplements [39mFirstUnrelatedInterface[36m, [39mSecondUnrelatedInterface
[39m   ║ [31m               [38;5;8m-----------------------  ------------------------
[39m143║ [36m{
[39m145║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:142:16[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m142[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
