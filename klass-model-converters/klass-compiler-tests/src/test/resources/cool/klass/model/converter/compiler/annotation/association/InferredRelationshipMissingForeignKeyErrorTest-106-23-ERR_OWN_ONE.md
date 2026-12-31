```ansi
════════════════════════════════════════ [35mERR_OWN_ONE[m ════════════════════════════════════════
[31mError: Association end 'DraftComment.draft' is owned, but is on the to-one end of a one-to-many association.[m

At (InferredRelationshipMissingForeignKeyErrorTest.klass:106:24)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m104║ [35massociation [39mDraftHasComments
[39m105║ [36m{
[39m106║     [39mdraft[36m: [39mDraft[36m[[34m0[36m..[34m1[36m] [32mowned[36m;
[39m   ║ [31m                [38;5;8m------ [31m^^^^^
[39m107║     [39mcomments[36m: [39mDraftComment[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                          ^^^^^^
[39m110║ [36m}
[m
[36mLocation:  [mInferredRelationshipMissingForeignKeyErrorTest.klass:106:24[m
[36mFile:      [mInferredRelationshipMissingForeignKeyErrorTest.klass[m
[36mLine:      [m106[m
[36mCharacter: [m24
═════════════════════════════════════════════════════════════════════════════════════════════
```
