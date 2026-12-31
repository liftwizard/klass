```ansi
════════════════════════════════════════ [35mERR_MOD_INF[m ════════════════════════════════════════
[33mWarning: Modifiers 'owned' and 'final' on version and createdBy association end 'ExampleUserVersionedClass.exampleUserVersion' are inferred and can be removed.[m

At (RedundantVersionModifiersWarningTest.klass:36:50)

[39m 1║ [35mpackage [39mexample
[39m33║ [35massociation [39mExampleUserVersionAssociation
[39m34║ [36m{
[39m35║     [39mexampleUserVersionedClass[36m: [39mExampleUserVersionedClass[36m[[34m1[36m..[34m1[36m][36m;
[39m36║     [39mexampleUserVersion[36m: [39mExampleUserVersion[36m[[34m0[36m..[34m1[36m] [32mowned [32mfinal [32mversion [32mcreatedBy[36m;
[39m  ║ [33m                                                 ^^^^^ ^^^^^ [38;5;8m------- ---------
[39m39║ [36m}
[m
[36mLocation:  [mRedundantVersionModifiersWarningTest.klass:36:50[m
[36mFile:      [mRedundantVersionModifiersWarningTest.klass[m
[36mLine:      [m36[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
