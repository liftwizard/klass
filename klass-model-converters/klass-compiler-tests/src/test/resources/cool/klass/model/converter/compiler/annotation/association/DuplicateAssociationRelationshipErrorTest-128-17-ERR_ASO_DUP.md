```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'TripleSourceHasTarget', 'TripleSourceHasReorderedTarget' and 'TripleSourceHasRegroupedTarget' join 'TripleSource' and 'TripleTarget' with the same relationship.[m

At (DuplicateAssociationRelationshipErrorTest.klass:128:18)

[39m  1║ [35mpackage [39mdummy
[39m123║ [35massociation [39mTripleSourceHasTarget
[39m124║ [36m{
[39m125║     [39mtripleSources[36m: [39mTripleSource[36m[[34m0[36m..[34m*[36m][36m;
[39m126║     [39mtripleTarget [36m: [39mTripleTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m128║     [35mrelationship [32mthis[36m.[39mfirstTargetId [35m== [39mTripleTarget[36m.[39mfirstId [35m&& [32mthis[36m.[39msecondTargetId [35m== [39mTripleTarget[36m.[39msecondId [35m&& [32mthis[36m.[39mthirdTargetId [35m== [39mTripleTarget[36m.[39mthirdId
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m129║ [36m}
[39m131║ [35massociation [39mTripleSourceHasReorderedTarget
[39m132║ [36m{
[39m133║     [39mreorderedTripleSources[36m: [39mTripleSource[36m[[34m0[36m..[34m*[36m][36m;
[39m134║     [39mreorderedTripleTarget [36m: [39mTripleTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m136║     [35mrelationship [32mthis[36m.[39mthirdTargetId [35m== [39mTripleTarget[36m.[39mthirdId [35m&& [32mthis[36m.[39mfirstTargetId [35m== [39mTripleTarget[36m.[39mfirstId [35m&& [32mthis[36m.[39msecondTargetId [35m== [39mTripleTarget[36m.[39msecondId
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m137║ [36m}
[39m139║ [35massociation [39mTripleSourceHasRegroupedTarget
[39m140║ [36m{
[39m141║     [39mregroupedTripleSources[36m: [39mTripleSource[36m[[34m0[36m..[34m*[36m][36m;
[39m142║     [39mregroupedTripleTarget [36m: [39mTripleTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m144║     [35mrelationship [32mthis[36m.[39mfirstTargetId [35m== [39mTripleTarget[36m.[39mfirstId [35m&& [36m([32mthis[36m.[39msecondTargetId [35m== [39mTripleTarget[36m.[39msecondId [35m&& [32mthis[36m.[39mthirdTargetId [35m== [39mTripleTarget[36m.[39mthirdId[36m)
[39m   ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m145║ [36m}
[m
[36mLocation:  [mDuplicateAssociationRelationshipErrorTest.klass:128:18[m
[36mFile:      [mDuplicateAssociationRelationshipErrorTest.klass[m
[36mLine:      [m128[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
