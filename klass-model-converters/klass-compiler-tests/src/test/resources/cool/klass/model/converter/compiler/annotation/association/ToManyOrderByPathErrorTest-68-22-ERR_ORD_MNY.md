```ansi
════════════════════════════════════════ [35mERR_ORD_MNY[m ════════════════════════════════════════
[31mError: Association ends [ToManyPathTarget.tags] are to-many, but an order-by path may only go through to-one association ends.[m

At (ToManyOrderByPathErrorTest.klass:68:23)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mtest
[39m56║ [35massociation [39mToManyPathTargetHasTags
[39m57║ [36m{
[39m58║     [39mtarget[36m: [39mToManyPathTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m59║     [39mtags[36m: [39mToManyPathTag[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    [38;5;8m----               [31m^^^^^^
[39m62║ [36m}
[39m64║ [35massociation [39mToManyPath
[39m65║ [36m{
[39m66║     [39msource[36m: [39mToManyPathSource[36m[[34m1[36m..[34m1[36m][36m;
[39m67║     [39mtargets[36m: [39mToManyPathTarget[36m[[34m0[36m..[34m*[36m]
[39m68║         [35morderBy[36m: [32mthis[36m.[39mtags[36m.[39mrank [35mascending[36m;
[39m  ║ [31m                      ^^^^
[39m71║ [36m}
[m
[36mLocation:  [mToManyOrderByPathErrorTest.klass:68:23[m
[36mFile:      [mToManyOrderByPathErrorTest.klass[m
[36mLine:      [m68[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
