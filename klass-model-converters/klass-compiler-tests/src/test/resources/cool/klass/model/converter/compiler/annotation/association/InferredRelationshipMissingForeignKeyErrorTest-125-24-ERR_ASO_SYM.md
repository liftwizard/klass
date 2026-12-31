```ansi
════════════════════════════════════════ [35mERR_ASO_SYM[m ════════════════════════════════════════
[31mError: Association 'MirrorSourceHasTarget' is perfectly symmetrical, so foreign keys cannot be inferred. To break the symmetry, make one end owned, or make one end required and the other end optional.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:125:25)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m123║ [35massociation [39mMirrorSourceHasTarget
[39m124║ [36m{
[39m125║     [39msource[36m: [39mMirrorSource[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                        ^^^^^^
[39m126║     [39mtarget[36m: [39mMirrorTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                        ^^^^^^
[39m129║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:125:25[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m125[m
[36mCharacter: [m25
═════════════════════════════════════════════════════════════════════════════════════════════
```
