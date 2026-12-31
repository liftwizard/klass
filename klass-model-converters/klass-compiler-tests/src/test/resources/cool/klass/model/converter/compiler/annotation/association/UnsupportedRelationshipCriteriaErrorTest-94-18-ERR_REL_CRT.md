```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'ParenthesizedFilterSourceHasTargets' needs a join between a property of 'this' and a property of 'EnumerationLiteralTarget'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:94:19)

[39m 1║ [35mpackage [39mdummy
[39m89║ [35massociation [39mParenthesizedFilterSourceHasTargets
[39m90║ [36m{
[39m91║     [39mparenthesizedFilterSource[36m: [39mEnumerationLiteralSource[36m[[34m0[36m..[34m1[36m][36m;
[39m92║     [39mparenthesizedFilterTargets[36m: [39mEnumerationLiteralTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m94║     [35mrelationship [36m([32mthis[36m.[39mkey [35m== [34m"a"[36m)
[39m  ║ [31m                  ^^^^^^^^^^^^^^^
[39m95║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:94:19[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m94[m
[36mCharacter: [m19
═════════════════════════════════════════════════════════════════════════════════════════════
```
