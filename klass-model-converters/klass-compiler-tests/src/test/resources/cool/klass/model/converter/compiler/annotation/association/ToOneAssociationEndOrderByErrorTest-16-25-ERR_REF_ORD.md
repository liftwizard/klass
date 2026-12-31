```ansi
════════════════════════════════════════ [35mERR_REF_ORD[m ════════════════════════════════════════
[31mError: Reference property 'Child.parent' is to-one but has an order-by clause. Order by clauses are only valid for to-many properties.[m

At (ToOneAssociationEndOrderByErrorTest.klass:16:26)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39mtest
[39m14║ [35massociation [39mParentHasChildren
[39m15║ [36m{
[39m16║     [39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m] [35morderBy[36m: [32mthis[36m.[39mkey [35mascending[36m;
[39m  ║ [31m                  ^^^^^^ ^^^^^^^
[39m17║     [39mchildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m18║ [36m}
[m
[36mLocation:  [mToOneAssociationEndOrderByErrorTest.klass:16:26[m
[36mFile:      [mToOneAssociationEndOrderByErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m26
═════════════════════════════════════════════════════════════════════════════════════════════
```
