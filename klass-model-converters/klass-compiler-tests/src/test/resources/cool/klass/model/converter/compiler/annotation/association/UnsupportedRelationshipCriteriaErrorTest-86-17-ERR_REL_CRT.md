```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'EnumerationLiteralSourceHasTargets' needs a join between a property of 'this' and a property of 'EnumerationLiteralTarget'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:86:18)

[39m 1║ [35mpackage [39mdummy
[39m81║ [35massociation [39mEnumerationLiteralSourceHasTargets
[39m82║ [36m{
[39m83║     [39menumerationLiteralSource[36m: [39mEnumerationLiteralSource[36m[[34m0[36m..[34m1[36m][36m;
[39m84║     [39menumerationLiteralTargets[36m: [39mEnumerationLiteralTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m86║     [35mrelationship [32mthis[36m.[39mdirection [35m== [39mDirection[36m.[39mUP
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m87║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:86:18[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m86[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
