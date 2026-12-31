```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'CompoundSourceHasTarget' and 'CompoundSourceHasReorderedTarget' join 'CompoundSource' and 'CompoundTarget' with the same relationship.[m

At (DuplicateAssociationRelationshipErrorTest.klass:88:18)

[39m 1║ [35mpackage [39mdummy
[39m83║ [35massociation [39mCompoundSourceHasTarget
[39m84║ [36m{
[39m85║     [39mcompoundSources[36m: [39mCompoundSource[36m[[34m0[36m..[34m*[36m][36m;
[39m86║     [39mcompoundTarget [36m: [39mCompoundTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m88║     [35mrelationship [32mthis[36m.[39mfirstTargetId [35m== [39mCompoundTarget[36m.[39mfirstId [35m&& [32mthis[36m.[39msecondTargetId [35m== [39mCompoundTarget[36m.[39msecondId
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m89║ [36m}
[39m91║ [35massociation [39mCompoundSourceHasReorderedTarget
[39m92║ [36m{
[39m93║     [39mreorderedCompoundSources[36m: [39mCompoundSource[36m[[34m0[36m..[34m*[36m][36m;
[39m94║     [39mreorderedCompoundTarget [36m: [39mCompoundTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m96║     [35mrelationship [39mCompoundTarget[36m.[39msecondId [35m== [32mthis[36m.[39msecondTargetId [35m&& [32mthis[36m.[39mfirstTargetId [35m== [39mCompoundTarget[36m.[39mfirstId
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m97║ [36m}
[m
[36mLocation:  [mDuplicateAssociationRelationshipErrorTest.klass:88:18[m
[36mFile:      [mDuplicateAssociationRelationshipErrorTest.klass[m
[36mLine:      [m88[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
