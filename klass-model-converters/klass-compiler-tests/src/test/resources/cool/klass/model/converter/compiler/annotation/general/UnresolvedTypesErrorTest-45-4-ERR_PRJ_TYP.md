```ansi
════════════════════════════════════════ [35mERR_PRJ_TYP[m ════════════════════════════════════════
[31mError: Leaf projection nodes require a data type property, but found a reference property 'ClassWithUnresolved.associationEndToUnresolvedClass' with type 'UnresolvedClass'[m

At (UnresolvedTypesErrorTest.klass:45:5)

[39m 1║ [35mpackage [39mdummy
[39m27║ [35massociation [39mAssociationWithUnresolved2
[39m28║ [36m{
[39m29║     [39mclassWithUnresolved[36m: [39mClassWithUnresolved[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m                         [38;5;8m-------------------
[39m30║     [39massociationEndToUnresolvedClass[36m: [39mUnresolvedClass[36m[[34m0[36m..[34m*[36m] [32mdisplay[36m([32mthis[36m.[39mirrelevantProperty[36m)[36m;
[39m  ║ [31m                                     ^^^^^^^^^^^^^^^
[39m33║ [36m}
[39m35║ [35mprojection [39mProjectionWithUnresolved [35mon [39mClassWithUnresolved
[39m  ║ [31m                                       [38;5;8m-------------------
[39m36║ [36m{
[39m45║     [39massociationEndToUnresolvedClass[36m: [34m"Header"[36m,
[39m  ║ [31m                                     ^^^^^^^^
[39m47║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:45:5[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m45[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
