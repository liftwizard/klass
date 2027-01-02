```ansi
════════════════════════════════════════ [35mERR_DSP_HOP[m ════════════════════════════════════════
[31mError: Association end 'Child.distantDisplayParent' may not display a property reached through association ends [Parent.category].[m

At (AssociationEndDisplayErrorTest.klass:60:61)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m28║ [35massociation [39mCategoryHasParents
[39m29║ [36m{
[39m30║     [39mcategory[36m: [39mCategory[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mname[36m)[36m;
[39m  ║ [31m    [38;5;8m--------
[39m31║     [39mparents [36m: [39mParent[36m[[34m0[36m..[34m*[36m] [32mdisplay[36m([32mthis[36m.[39mtitle[36m) [35morderBy[36m: [32mthis[36m.[39mid [35mascending[36m;
[39m  ║ [31m              [38;5;8m------
[39m32║ [36m}
[39m58║ [35massociation [39mDistantDisplayParentHasChildren
[39m59║ [36m{
[39m60║     [39mdistantDisplayParent        [36m: [39mParent[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39mcategory[36m.[39mname[36m)[36m;
[39m  ║ [31m                                  [38;5;8m------                    [31m^^^^^^^^
[39m61║     [39mdistantDisplayParentChildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m64║ [36m}
[m
[36mLocation:  [mAssociationEndDisplayErrorTest.klass:60:61[m
[36mFile:      [mAssociationEndDisplayErrorTest.klass[m
[36mLine:      [m60[m
[36mCharacter: [m61
═════════════════════════════════════════════════════════════════════════════════════════════
```
