```ansi
════════════════════════════════════════ [35mERR_DSP_MNY[m ════════════════════════════════════════
[31mError: Association ends [Category.parents] are to-many, but a display path may not go through a to-many association end.[m

At (AssociationEndDisplayErrorTest.klass:105:65)

[39m  1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m 28║ [35massociation [39mCategoryHasParents
[39m 29║ [36m{
[39m 30║     [39mcategory[36m: [39mCategory[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mname[36m)[36m;
[39m 31║     [39mparents [36m: [39mParent[36m[[34m0[36m..[34m*[36m] [32mdisplay[36m([32mthis[36m.[39mtitle[36m) [35morderBy[36m: [32mthis[36m.[39mid [35mascending[36m;
[39m   ║ [31m    [38;5;8m-------         [31m^^^^^^
[39m 32║ [36m}
[39m103║ [35massociation [39mToManyHopCategoryHasGrandchildren
[39m104║ [36m{
[39m105║     [39mtoManyHopCategory             [36m: [39mCategory[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mparents[36m.[39mtitle[36m)[36m;
[39m   ║ [31m                                                                ^^^^^^^
[39m106║     [39mtoManyHopCategoryGrandchildren[36m: [39mGrandchild[36m[[34m0[36m..[34m*[36m][36m;
[39m109║ [36m}
[m
[36mLocation:  [mAssociationEndDisplayErrorTest.klass:105:65[m
[36mFile:      [mAssociationEndDisplayErrorTest.klass[m
[36mLine:      [m105[m
[36mCharacter: [m65
═════════════════════════════════════════════════════════════════════════════════════════════
```
