```ansi
════════════════════════════════════════ [35mERR_FOR_MUL[m ════════════════════════════════════════
[33mWarning: Association end 'DummyChild.parent' is optional, with multiplicity [0..1], so foreign keys [DummyChild.parentId] ought to be optional.[m

At (ForeignKeyMultiplicityErrorTest.klass:36:24)

[39m 1║ [35mpackage [39mdummy
[39m28║ [35mclass [39mDummyChild
[39m  ║ [33m      [38;5;8m----------
[39m29║ [36m{
[39m31║     [39mparentId[36m: [35mLong [32mprivate[36m;
[39m  ║ [33m    [38;5;8m--------  [33m^^^^
[39m32║ [36m}
[39m34║ [35massociation [39mForeignKeyMultiplicityOK
[39m35║ [36m{
[39m36║     [39mparent[36m: [39mDummyParent[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [33m                       ^^^^^^
[39m37║     [39mchildren[36m: [39mDummyChild[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [33m              [38;5;8m----------
[39m39║     [35mrelationship [32mthis[36m.[39mid [35m== [39mDummyChild[36m.[39mparentId
[39m  ║ [33m                                       [38;5;8m--------
[39m40║ [36m}
[m
[36mLocation:  [mForeignKeyMultiplicityErrorTest.klass:36:24[m
[36mFile:      [mForeignKeyMultiplicityErrorTest.klass[m
[36mLine:      [m36[m
[36mCharacter: [m24
═════════════════════════════════════════════════════════════════════════════════════════════
```
