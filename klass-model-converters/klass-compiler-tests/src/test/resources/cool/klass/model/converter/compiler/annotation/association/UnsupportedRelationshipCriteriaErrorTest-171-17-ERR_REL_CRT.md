```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasMixedSideOrWithoutJoinTargets' filters both classes inside one '||', and every filter inside one '||' has to be on the same class.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:171:18)

[39m  1║ [35mpackage [39mdummy
[39m166║ [35massociation [39mSourceHasMixedSideOrWithoutJoinTargets
[39m167║ [36m{
[39m168║     [39mmixedSideOrWithoutJoinSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m169║     [39mmixedSideOrWithoutJoinTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m171║     [35mrelationship [32mthis[36m.[39mkey [35m== [34m"a" [35m|| [39mFilterTarget[36m.[39mstatus [35m== [34m"b"
[39m   ║ [31m                 ^^^^^^^^^^^^^^^    ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m172║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:171:18[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m171[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
