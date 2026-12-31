```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'NodeHasChildren' and 'NodeHasDuplicateChildren' join 'Node' to itself with the same relationship.[m

At (DuplicateAssociationRelationshipErrorTest.klass:58:18)

[39m 1║ [35mpackage [39mdummy
[39m53║ [35massociation [39mNodeHasChildren
[39m54║ [36m{
[39m55║     [39mparent  [36m: [39mNode[36m[[34m0[36m..[34m1[36m][36m;
[39m56║     [39mchildren[36m: [39mNode[36m[[34m0[36m..[34m*[36m][36m;
[39m58║     [35mrelationship [32mthis[36m.[39mid [35m== [39mNode[36m.[39mparentId
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^
[39m59║ [36m}
[39m61║ [35massociation [39mNodeHasDuplicateChildren
[39m62║ [36m{
[39m63║     [39mduplicateParent  [36m: [39mNode[36m[[34m0[36m..[34m1[36m][36m;
[39m64║     [39mduplicateChildren[36m: [39mNode[36m[[34m0[36m..[34m*[36m][36m;
[39m66║     [35mrelationship [32mthis[36m.[39mid [35m== [39mNode[36m.[39mparentId
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^
[39m67║ [36m}
[m
[36mLocation:  [mDuplicateAssociationRelationshipErrorTest.klass:58:18[m
[36mFile:      [mDuplicateAssociationRelationshipErrorTest.klass[m
[36mLine:      [m58[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
