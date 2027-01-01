```ansi
════════════════════════════════════════ [35mERR_PRP_MOD[m ════════════════════════════════════════
[31mError: Multiple properties on 'ExampleClass' with modifiers [version].[m

At (DuplicateVersionClassErrorTest.klass:22:39)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m19║ [35massociation [39mExampleClassHasVersion
[39m20║ [36m{
[39m21║     [39mexampleClass[36m: [39mExampleClass[36m[[34m1[36m..[34m1[36m][36m;
[39m22║     [39mversion[36m: [39mSecondClassVersion[36m[[34m1[36m..[34m1[36m] [32mversion[36m;
[39m  ║ [31m                                      ^^^^^^^
[39m25║ [36m}
[39m33║ [35massociation [39mExampleClassHasOtherVersion
[39m34║ [36m{
[39m35║     [39motherExampleClass[36m: [39mExampleClass[36m[[34m1[36m..[34m1[36m][36m;
[39m36║     [39motherVersion[36m: [39mThirdClassVersion[36m[[34m1[36m..[34m1[36m] [32mversion[36m;
[39m  ║ [31m                                          ^^^^^^^
[39m39║ [36m}
[m
[36mLocation:  [mDuplicateVersionClassErrorTest.klass:22:39[m
[36mFile:      [mDuplicateVersionClassErrorTest.klass[m
[36mLine:      [m22[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
