```ansi
════════════════════════════════════════ [35mERR_REL_STR[m ════════════════════════════════════════
[31mError: Relationship in association 'LabeledSourceHasPointingTargets' compares with string literal "pointing ☝", but a string literal in a relationship can only hold characters up to U+00FF.[m

At (RelationshipStringLiteralErrorTest.klass:52:80)

[39m 1║ [35mpackage [39mdummy
[39m47║ [35massociation [39mLabeledSourceHasPointingTargets
[39m48║ [36m{
[39m49║     [39mpointingSource[36m: [39mLabeledSource[36m[[34m0[36m..[34m1[36m][36m;
[39m50║     [39mpointingTargets[36m: [39mLabeledTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m52║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mLabeledTarget[36m.[39msourceKey [35m&& [39mLabeledTarget[36m.[39mlabel [35m== [34m"pointing ☝"
[39m  ║ [31m                                                                               ^^^^^^^^^^^^
[39m53║ [36m}
[m
[36mLocation:  [mRelationshipStringLiteralErrorTest.klass:52:80[m
[36mFile:      [mRelationshipStringLiteralErrorTest.klass[m
[36mLine:      [m52[m
[36mCharacter: [m80
═════════════════════════════════════════════════════════════════════════════════════════════
```
