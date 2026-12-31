```ansi
════════════════════════════════════════ [35mERR_ASS_PLU[m ════════════════════════════════════════
[31mError: Expected to-many association end 'Parent.child' to have a plural name, but name exactly matched type association end type 'Child'.[m

At (PluralAssociationTest.klass:17:5)

[39m 1║ [35mpackage [39mdummy
[39m14║ [35massociation [39mParentHasChildren
[39m15║ [36m{
[39m16║     [39mparent[36m: [39mParent[36m[[34m1[36m..[34m1[36m][36m;
[39m17║     [39mchild[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    ^^^^^       [38;5;8m------
[39m18║ [36m}
[m
[36mLocation:  [mPluralAssociationTest.klass:17:5[m
[36mFile:      [mPluralAssociationTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
