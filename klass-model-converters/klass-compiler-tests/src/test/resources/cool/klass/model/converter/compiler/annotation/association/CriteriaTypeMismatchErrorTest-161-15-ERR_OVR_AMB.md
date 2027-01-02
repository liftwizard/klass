```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Interface 'InterfaceWithUnrelatedInterfaces' inherits properties [FirstUnrelatedInterface.unrelatedKey, SecondUnrelatedInterface.unrelatedKey] from unrelated interfaces. Expected 'InterfaceWithUnrelatedInterfaces' to declare [unrelatedKey].[m

At (CriteriaTypeMismatchErrorTest.klass:161:16)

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
[39m160║ [35minterface [39mInterfaceWithUnrelatedInterfaces
[39m161║     [35mimplements [39mFirstUnrelatedInterface[36m, [39mSecondUnrelatedInterface
[39m   ║ [31m               [38;5;8m-----------------------  ------------------------
[39m162║ [36m{
[39m163║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:161:16[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m161[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
