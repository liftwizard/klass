```ansi
════════════════════════════════════════ [35mERR_REL_STR[m ════════════════════════════════════════
[31mError: Relationship in association 'LabeledSourceHasEscapedFirstWideTargets' compares with string literal "\u0100", but a string literal in a relationship can only hold characters up to U+00FF.[m

At (RelationshipStringLiteralErrorTest.klass:60:80)

[39m 1║ [35mpackage [39mdummy
[39m55║ [35massociation [39mLabeledSourceHasEscapedFirstWideTargets
[39m56║ [36m{
[39m57║     [39mescapedFirstWideSource[36m: [39mLabeledSource[36m[[34m0[36m..[34m1[36m][36m;
[39m58║     [39mescapedFirstWideTargets[36m: [39mLabeledTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m60║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mLabeledTarget[36m.[39msourceKey [35m&& [39mLabeledTarget[36m.[39mlabel [35m== [34m"\u0100"
[39m  ║ [31m                                                                               ^^^^^^^^
[39m61║ [36m}
[m
[36mLocation:  [mRelationshipStringLiteralErrorTest.klass:60:80[m
[36mFile:      [mRelationshipStringLiteralErrorTest.klass[m
[36mLine:      [m60[m
[36mCharacter: [m80
═════════════════════════════════════════════════════════════════════════════════════════════
```
