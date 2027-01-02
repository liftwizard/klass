```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Interface 'OwnerOfUnrelatedItems' inherits properties [FirstInterfaceWithItems.items, SecondInterfaceWithItems.items] from unrelated interfaces. Expected 'OwnerOfUnrelatedItems' to declare [items].[m

At (ProjectionOnAmbiguousReferencePropertyTest.klass:84:16)

[39m 1║ [35mpackage [39mdummy
[39m73║ [35minterface [39mFirstInterfaceWithItems
[39m  ║ [31m          [38;5;8m-----------------------
[39m74║ [36m{
[39m75║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^
[39m76║ [36m}
[39m78║ [35minterface [39mSecondInterfaceWithItems
[39m  ║ [31m          [38;5;8m------------------------
[39m79║ [36m{
[39m80║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^
[39m81║ [36m}
[39m83║ [35minterface [39mOwnerOfUnrelatedItems
[39m84║     [35mimplements [39mFirstInterfaceWithItems[36m, [39mSecondInterfaceWithItems
[39m  ║ [31m               [38;5;8m-----------------------  ------------------------
[39m85║ [36m{
[39m86║ [36m}
[m
[36mLocation:  [mProjectionOnAmbiguousReferencePropertyTest.klass:84:16[m
[36mFile:      [mProjectionOnAmbiguousReferencePropertyTest.klass[m
[36mLine:      [m84[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
