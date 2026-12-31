```ansi
════════════════════════════════════════ [35mERR_DSP_HOP[m ════════════════════════════════════════
[31mError: Association end 'Grandchild.twoHopChild' may not display a property reached through association end 'Child.validParent' and association end 'Parent.category'.[m

At (AssociationEndDisplayErrorTest.klass:89:56)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m28║ [35massociation [39mCategoryHasParents
[39m29║ [36m{
[39m30║     [39mcategory[36m: [39mCategory[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mname[36m)[36m;
[39m  ║ [31m    [38;5;8m--------
[39m31║     [39mparents [36m: [39mParent[36m[[34m0[36m..[34m*[36m] [32mdisplay[36m([32mthis[36m.[39mtitle[36m) [35morderBy[36m: [32mthis[36m.[39mid [35mascending[36m;
[39m  ║ [31m              [38;5;8m------
[39m32║ [36m}
[39m34║ [35massociation [39mValidParentHasChildren
[39m35║ [36m{
[39m36║     [39mvalidParent        [36m: [39mParent[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mtitle[36m) [32mfinal[36m;
[39m  ║ [31m    [38;5;8m-----------          ------
[39m37║     [39mvalidParentChildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m] [32mdisplay[36m([32mthis[36m.[39mdisplay[36m)[36m;
[39m  ║ [31m                         [38;5;8m-----
[39m40║ [36m}
[39m87║ [35massociation [39mTwoHopChildHasGrandchildren
[39m88║ [36m{
[39m89║     [39mtwoHopChild             [36m: [39mChild[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mvalidParent[36m.[39mcategory[36m.[39mname[36m)[36m;
[39m  ║ [31m                              [38;5;8m-----                    [31m^^^^^^^^^^^ ^^^^^^^^
[39m90║     [39mtwoHopChildGrandchildren[36m: [39mGrandchild[36m[[34m0[36m..[34m*[36m][36m;
[39m93║ [36m}
[m
[36mLocation:  [mAssociationEndDisplayErrorTest.klass:89:56[m
[36mFile:      [mAssociationEndDisplayErrorTest.klass[m
[36mLine:      [m89[m
[36mCharacter: [m56
═════════════════════════════════════════════════════════════════════════════════════════════
```
