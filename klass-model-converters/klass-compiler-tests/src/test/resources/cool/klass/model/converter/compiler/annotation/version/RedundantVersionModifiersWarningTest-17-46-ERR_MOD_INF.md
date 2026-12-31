```ansi
════════════════════════════════════════ [35mERR_MOD_INF[m ════════════════════════════════════════
[33mWarning: Modifiers 'owned' and 'final' on version association end 'ExampleClass.exampleClassVersion' are inferred and can be removed.[m

At (RedundantVersionModifiersWarningTest.klass:17:47)

[39m 1║ [35mpackage [39mexample
[39m14║ [35massociation [39mExampleAssociation
[39m15║ [36m{
[39m16║     [39mexampleClass[36m: [39mExampleClass[36m[[34m1[36m..[34m1[36m][36m;
[39m17║     [39mexampleClassVersion[36m: [39mExampleVersion[36m[[34m0[36m..[34m1[36m] [32mowned [32mfinal [32mversion[36m;
[39m  ║ [33m                                              ^^^^^ ^^^^^ [38;5;8m-------
[39m20║ [36m}
[m
[36mLocation:  [mRedundantVersionModifiersWarningTest.klass:17:47[m
[36mFile:      [mRedundantVersionModifiersWarningTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m47
═════════════════════════════════════════════════════════════════════════════════════════════
```
