```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasLessThanNullTargets' compares with null using '<', and only [==, !=] can compare with null.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:146:16)

[39m  1║ [35mpackage [39mdummy
[39m140║ [35massociation [39mSourceHasLessThanNullTargets
[39m141║ [36m{
[39m142║     [39mlessThanNullSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m143║     [39mlessThanNullTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m145║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mFilterTarget[36m.[39msourceKey
[39m146║             [35m&& [39mFilterTarget[36m.[39mstatus [35m< [35mnull
[39m   ║ [31m               ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m147║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:146:16[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m146[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
