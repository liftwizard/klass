```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Interface 'InterfaceWithTwoAmbiguousKeys' inherits property 'firstKey' from unrelated interfaces 'FirstInterfaceWithTwoKeys' and 'SecondInterfaceWithTwoKeys', and property 'secondKey' from unrelated interfaces 'FirstInterfaceWithTwoKeys' and 'SecondInterfaceWithTwoKeys'. Expected 'InterfaceWithTwoAmbiguousKeys' to declare them.[m

At (CriteriaTypeMismatchErrorTest.klass:178:16)

[39m  1║ [35mpackage [39mdummy
[39m165║ [35minterface [39mFirstInterfaceWithTwoKeys
[39m   ║ [31m          [38;5;8m-------------------------
[39m166║ [36m{
[39m167║     [39mfirstKey[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^^^^
[39m168║     [39msecondKey[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^^^^^
[39m169║ [36m}
[39m171║ [35minterface [39mSecondInterfaceWithTwoKeys
[39m   ║ [31m          [38;5;8m--------------------------
[39m172║ [36m{
[39m173║     [39mfirstKey[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^^^^
[39m174║     [39msecondKey[36m: [35mLong[36m?[36m;
[39m   ║ [31m    ^^^^^^^^^
[39m175║ [36m}
[39m177║ [35minterface [39mInterfaceWithTwoAmbiguousKeys
[39m178║     [35mimplements [39mFirstInterfaceWithTwoKeys[36m, [39mSecondInterfaceWithTwoKeys
[39m   ║ [31m               [38;5;8m-------------------------  --------------------------
[39m179║ [36m{
[39m180║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:178:16[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m178[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
