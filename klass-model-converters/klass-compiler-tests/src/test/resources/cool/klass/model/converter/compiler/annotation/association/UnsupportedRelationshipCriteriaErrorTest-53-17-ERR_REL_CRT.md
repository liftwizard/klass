```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasEdgePointTargets' needs a join between a property of 'this' and a property of 'EdgePointTarget'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:53:18)

[39m 1║ [35mpackage [39mdummy
[39m48║ [35massociation [39mSourceHasEdgePointTargets
[39m49║ [36m{
[39m50║     [39msource[36m: [39mSource[36m[[34m1[36m..[34m1[36m][36m;
[39m51║     [39medgePointTargets[36m: [39mEdgePointTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m53║     [35mrelationship [39mEdgePointTarget[36m.[39msystem [35mequalsEdgePoint
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m54║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:53:18[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
