```ansi
════════════════════════════════════════ [35mERR_DSP_PRV[m ════════════════════════════════════════
[31mError: Association end 'Child.privateDisplayParent' may not display private property 'Parent.secretTitle'.[m

At (AssociationEndDisplayErrorTest.klass:52:48)

[39m 1║ [35mpackage [39mcool[36m.[39mklass[36m.[39mmodel[36m.[39mconverter[36m.[39mcompiler[36m.[39mannotation[36m.[39massociation
[39m 9║ [35mclass [39mParent
[39m  ║ [31m      [38;5;8m------
[39m10║ [36m{
[39m14║     [39msecretTitle[36m: [35mString [32mprivate[36m;
[39m  ║ [31m    [38;5;8m-----------         [31m^^^^^^^
[39m15║ [36m}
[39m50║ [35massociation [39mPrivateDisplayParentHasChildren
[39m51║ [36m{
[39m52║     [39mprivateDisplayParent        [36m: [39mParent[36m[[34m1[36m..[34m1[36m] [32mdisplay[36m([32mthis[36m.[39msecretTitle[36m)[36m;
[39m  ║ [31m                                  [38;5;8m------       [31m^^^^^^^      [38;5;8m-----------
[39m53║     [39mprivateDisplayParentChildren[36m: [39mChild[36m[[34m0[36m..[34m*[36m][36m;
[39m56║ [36m}
[m
[36mLocation:  [mAssociationEndDisplayErrorTest.klass:52:48[m
[36mFile:      [mAssociationEndDisplayErrorTest.klass[m
[36mLine:      [m52[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
