```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'GoodClass.ambiguousAssociationEnd'.[m

At (AmbiguousTypesErrorTest.klass:106:5)

[39m  1║ [35mpackage [39mdummy
[39m103║ [35massociation [39mIrrelevantGoodAssociation1
[39m104║ [36m{
[39m105║     [39mparent4[36m: [39mGoodClass[36m[[34m0[36m..[34m1[36m][36m;
[39m106║     [39mambiguousAssociationEnd[36m: [39mGoodClass[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m109║ [36m}
[39m111║ [35massociation [39mIrrelevantGoodAssociation2
[39m112║ [36m{
[39m113║     [39mparent5[36m: [39mGoodClass[36m[[34m0[36m..[34m1[36m][36m;
[39m114║     [39mambiguousAssociationEnd[36m: [39mGoodClass[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^^
[39m117║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:106:5[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m106[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
