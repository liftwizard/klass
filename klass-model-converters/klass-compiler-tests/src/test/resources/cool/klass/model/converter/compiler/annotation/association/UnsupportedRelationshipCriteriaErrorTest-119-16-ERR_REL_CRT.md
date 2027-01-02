```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasMixedSideOrTargets' filters both classes inside one '||', and every filter inside one '||' has to be on the same class.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:119:17)

[39m  1║ [35mpackage [39mdummy
[39m113║ [35massociation [39mSourceHasMixedSideOrTargets
[39m114║ [36m{
[39m115║     [39mmixedSideOrSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m116║     [39mmixedSideOrTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m118║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mFilterTarget[36m.[39msourceKey
[39m119║             [35m&& [36m([32mthis[36m.[39mkey [35m== [34m"a" [35m|| [39mFilterTarget[36m.[39mstatus [35m== [34m"b"[36m)
[39m   ║ [31m                ^^^^^^^^^^^^^^^    ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m120║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:119:17[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m119[m
[36mCharacter: [m17
═════════════════════════════════════════════════════════════════════════════════════════════
```
