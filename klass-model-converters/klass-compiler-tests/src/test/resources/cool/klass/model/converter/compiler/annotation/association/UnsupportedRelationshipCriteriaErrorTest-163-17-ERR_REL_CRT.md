```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasOtherClassJoinTargets' can only reference 'this' and 'FilterTarget'.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:163:18)

[39m  1║ [35mpackage [39mdummy
[39m158║ [35massociation [39mSourceHasOtherClassJoinTargets
[39m159║ [36m{
[39m160║     [39motherClassJoinSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m161║     [39motherClassJoinTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m163║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mAllTarget[36m.[39mkey
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^
[39m164║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:163:18[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m163[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
