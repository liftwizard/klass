```ansi
════════════════════════════════════════ [35mERR_OVR_AMB[m ════════════════════════════════════════
[31mError: Class 'SubClassInheritingUnrelatedItems' inherits properties [FirstInterfaceWithItems.items, SecondInterfaceWithItems.items] from unrelated interfaces. Expected 'SubClassInheritingUnrelatedItems' to declare [items].[m

At (ProjectionOnAmbiguousReferencePropertyTest.klass:138:13)

[39m  1║ [35mpackage [39mdummy
[39m 73║ [35minterface [39mFirstInterfaceWithItems
[39m   ║ [31m          [38;5;8m-----------------------
[39m 74║ [36m{
[39m 75║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^
[39m 76║ [36m}
[39m 78║ [35minterface [39mSecondInterfaceWithItems
[39m   ║ [31m          [38;5;8m------------------------
[39m 79║ [36m{
[39m 80║     [39mitems[36m: [39mItem[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^
[39m 81║ [36m}
[39m130║ [35mclass [39mSuperClassInheritingItems
[39m   ║ [31m      [38;5;8m-------------------------
[39m131║     [35mabstract
[39m132║     [35mimplements [39mFirstInterfaceWithItems
[39m   ║ [31m               [38;5;8m-----------------------
[39m133║ [36m{
[39m135║ [36m}
[39m137║ [35mclass [39mSubClassInheritingUnrelatedItems
[39m138║     [35mextends [39mSuperClassInheritingItems
[39m   ║ [31m            [38;5;8m-------------------------
[39m139║     [35mimplements [39mSecondInterfaceWithItems
[39m   ║ [31m               [38;5;8m------------------------
[39m140║ [36m{
[39m141║ [36m}
[m
[36mLocation:  [mProjectionOnAmbiguousReferencePropertyTest.klass:138:13[m
[36mFile:      [mProjectionOnAmbiguousReferencePropertyTest.klass[m
[36mLine:      [m138[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
