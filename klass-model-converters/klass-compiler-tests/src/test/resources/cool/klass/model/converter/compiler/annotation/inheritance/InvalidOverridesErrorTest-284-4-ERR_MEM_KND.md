```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithFourKinds' has members named 'fourKinds' of different kinds: parameterized property 'SubClassWithFourKinds.fourKinds', association end 'SubClassWithFourKinds.fourKinds', inherited data type property 'SuperClassWithFourKinds.fourKinds' and inherited association end signature 'InterfaceWithFourKinds.fourKinds'.[m

At (InvalidOverridesErrorTest.klass:284:5)

[39m  1║ [35mpackage [39mexample
[39m266║ [35mclass [39mSuperClassWithFourKinds
[39m   ║ [31m      [38;5;8m-----------------------
[39m267║     [35mabstract
[39m268║ [36m{
[39m270║     [39mfourKinds[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^
[39m271║ [36m}
[39m273║ [35minterface [39mInterfaceWithFourKinds
[39m   ║ [31m          [38;5;8m----------------------
[39m274║ [36m{
[39m275║     [39mfourKinds[36m: [39mTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^^^^^
[39m276║ [36m}
[39m278║ [35mclass [39mSubClassWithFourKinds
[39m279║     [35mextends [39mSuperClassWithFourKinds
[39m   ║ [31m            [38;5;8m-----------------------
[39m280║     [35mimplements [39mInterfaceWithFourKinds
[39m   ║ [31m               [38;5;8m----------------------
[39m281║ [36m{
[39m284║     [39mfourKinds[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m   ║ [31m    ^^^^^^^^^
[39m285║     [36m{
[39m286║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m287║     [36m}
[39m288║ [36m}
[39m290║ [35massociation [39mSubClassWithFourKindsHasTarget
[39m291║ [36m{
[39m292║     [39msubClassesWithFourKinds[36m: [39mSubClassWithFourKinds[36m[[34m0[36m..[34m*[36m][36m;
[39m293║     [39mfourKinds[36m: [39mTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m    ^^^^^^^^^
[39m296║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:284:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m284[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
