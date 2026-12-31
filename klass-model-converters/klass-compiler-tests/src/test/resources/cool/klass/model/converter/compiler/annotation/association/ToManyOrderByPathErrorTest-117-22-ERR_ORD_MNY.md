```ansi
════════════════════════════════════════ [35mERR_ORD_MNY[m ════════════════════════════════════════
[31mError: Association ends 'TwoToManyPathsTarget.tags' and 'TwoToManyPathsTag.labels' are to-many, but an order-by path may only go through to-one association ends.[m

At (ToManyOrderByPathErrorTest.klass:117:23)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mtest
[39m 97║ [35massociation [39mTwoToManyPathsTargetHasTags
[39m 98║ [36m{
[39m 99║     [39mtarget[36m: [39mTwoToManyPathsTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m100║     [39mtags[36m: [39mTwoToManyPathsTag[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    [38;5;8m----                   [31m^^^^^^
[39m103║ [36m}
[39m105║ [35massociation [39mTwoToManyPathsTagHasLabels
[39m106║ [36m{
[39m107║     [39mtag[36m: [39mTwoToManyPathsTag[36m[[34m1[36m..[34m1[36m][36m;
[39m108║     [39mlabels[36m: [39mTwoToManyPathsLabel[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    [38;5;8m------                     [31m^^^^^^
[39m111║ [36m}
[39m113║ [35massociation [39mTwoToManyPaths
[39m114║ [36m{
[39m115║     [39msource[36m: [39mTwoToManyPathsSource[36m[[34m1[36m..[34m1[36m][36m;
[39m116║     [39mtargets[36m: [39mTwoToManyPathsTarget[36m[[34m0[36m..[34m*[36m]
[39m117║         [35morderBy[36m: [32mthis[36m.[39mtags[36m.[39mlabels[36m.[39mrank [35mascending[36m;
[39m   ║ [31m                      ^^^^ ^^^^^^
[39m120║ [36m}
[m
[36mLocation:  [mToManyOrderByPathErrorTest.klass:117:23[m
[36mFile:      [mToManyOrderByPathErrorTest.klass[m
[36mLine:      [m117[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
