```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasStartsWithTargets' cannot use the operator 'startsWith'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:128:16)

[39m  1║ [35mpackage [39mdummy
[39m122║ [35massociation [39mSourceHasStartsWithTargets
[39m123║ [36m{
[39m124║     [39mstartsWithSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m125║     [39mstartsWithTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m127║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mFilterTarget[36m.[39msourceKey
[39m128║             [35m&& [39mFilterTarget[36m.[39mstatus [35mstartsWith [34m"a"
[39m   ║ [31m               ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m129║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:128:16[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m128[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
