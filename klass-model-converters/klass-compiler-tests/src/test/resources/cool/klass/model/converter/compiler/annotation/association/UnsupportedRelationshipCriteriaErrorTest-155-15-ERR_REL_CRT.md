```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasUserTargets' cannot use 'user'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:155:16)

[39m  1║ [35mpackage [39mdummy
[39m149║ [35massociation [39mSourceHasUserTargets
[39m150║ [36m{
[39m151║     [39muserSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m152║     [39muserTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m154║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mFilterTarget[36m.[39msourceKey
[39m155║             [35m&& [39mFilterTarget[36m.[39mstatus [35m== [32muser
[39m   ║ [31m               ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m156║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:155:16[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m155[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
