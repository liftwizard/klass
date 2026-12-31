```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassInheritingUnrelatedNameThreeTimes' has members named 'unrelatedName' of different kinds: inherited association end 'SuperClassWithUnrelatedName.unrelatedName', inherited data type property 'InterfaceWithUnrelatedName.unrelatedName' and inherited data type property 'OtherInterfaceWithUnrelatedName.unrelatedName'.[m

At (InvalidOverridesErrorTest.klass:196:13)

[39m  1║ [35mpackage [39mexample
[39m156║ [35mclass [39mSuperClassWithUnrelatedName
[39m   ║ [31m      [38;5;8m---------------------------
[39m157║     [35mabstract
[39m158║ [36m{
[39m161║ [36m}
[39m163║ [35massociation [39mSuperClassWithUnrelatedNameHasTarget
[39m164║ [36m{
[39m165║     [39msuperClassesWithUnrelatedName[36m: [39mSuperClassWithUnrelatedName[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                   [38;5;8m---------------------------
[39m166║     [39munrelatedName[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m    ^^^^^^^^^^^^^
[39m169║ [36m}
[39m171║ [35minterface [39mInterfaceWithUnrelatedName
[39m   ║ [31m          [38;5;8m--------------------------
[39m172║ [36m{
[39m173║     [39munrelatedName[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^
[39m174║ [36m}
[39m190║ [35minterface [39mOtherInterfaceWithUnrelatedName
[39m   ║ [31m          [38;5;8m-------------------------------
[39m191║ [36m{
[39m192║     [39munrelatedName[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^^^
[39m193║ [36m}
[39m195║ [35mclass [39mSubClassInheritingUnrelatedNameThreeTimes
[39m196║     [35mextends [39mSuperClassWithUnrelatedName
[39m   ║ [31m            [38;5;8m---------------------------
[39m197║     [35mimplements [39mInterfaceWithUnrelatedName[36m, [39mOtherInterfaceWithUnrelatedName
[39m   ║ [31m               [38;5;8m--------------------------  -------------------------------
[39m198║ [36m{
[39m199║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:196:13[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m196[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
