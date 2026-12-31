```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'SourceHasTarget', 'SourceHasDuplicateTarget' and 'SourceHasReversedDuplicateTarget' join 'Source' and 'Target' with the same relationship.[m

At (DuplicateAssociationRelationshipErrorTest.klass:20:18)

[39m 1║ [35mpackage [39mdummy
[39m15║ [35massociation [39mSourceHasTarget
[39m16║ [36m{
[39m17║     [39msources[36m: [39mSource[36m[[34m0[36m..[34m*[36m][36m;
[39m18║     [39mtarget [36m: [39mTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m20║     [35mrelationship [32mthis[36m.[39mprimaryTargetId [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m21║ [36m}
[39m23║ [35massociation [39mSourceHasDuplicateTarget
[39m24║ [36m{
[39m25║     [39mduplicateSources[36m: [39mSource[36m[[34m0[36m..[34m*[36m][36m;
[39m26║     [39mduplicateTarget [36m: [39mTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m28║     [35mrelationship [32mthis[36m.[39mprimaryTargetId [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m29║ [36m}
[39m31║ [35massociation [39mSourceHasReversedDuplicateTarget
[39m32║ [36m{
[39m33║     [39mreversedSources[36m: [39mSource[36m[[34m0[36m..[34m*[36m][36m;
[39m34║     [39mreversedTarget [36m: [39mTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m36║     [35mrelationship [39mTarget[36m.[39mid [35m== [32mthis[36m.[39mprimaryTargetId
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m37║ [36m}
[m
[36mLocation:  [mDuplicateAssociationRelationshipErrorTest.klass:20:18[m
[36mFile:      [mDuplicateAssociationRelationshipErrorTest.klass[m
[36mLine:      [m20[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
