```ansi
════════════════════════════════════════ [35mERR_REL_CRT[m ════════════════════════════════════════
[31mError: Relationship in association 'SourceHasLeftNullTargets' compares with null on the left, and null has to be on the right.[m

At (UnsupportedRelationshipCriteriaErrorTest.klass:137:16)

[39m  1║ [35mpackage [39mdummy
[39m131║ [35massociation [39mSourceHasLeftNullTargets
[39m132║ [36m{
[39m133║     [39mleftNullSource[36m: [39mSource[36m[[34m0[36m..[34m1[36m][36m;
[39m134║     [39mleftNullTargets[36m: [39mFilterTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m136║     [35mrelationship [32mthis[36m.[39mkey [35m== [39mFilterTarget[36m.[39msourceKey
[39m137║             [35m&& [35mnull [35m== [39mFilterTarget[36m.[39mstatus
[39m   ║ [31m               ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m138║ [36m}
[m
[36mLocation:  [mUnsupportedRelationshipCriteriaErrorTest.klass:137:16[m
[36mFile:      [mUnsupportedRelationshipCriteriaErrorTest.klass[m
[36mLine:      [m137[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
