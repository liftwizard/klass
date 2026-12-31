```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithForwardReferenceProperty' has a forward reference to property 'ClassWithForwardReferenceProperty.laterChildren' on line 76, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 84.[m

At (ForwardReferenceErrorTest.klass:76:5)

[39m 1║ [35mpackage [39mdummy
[39m74║ [35mprojection [39mProjectionWithForwardReferenceProperty [35mon [39mClassWithForwardReferenceProperty
[39m  ║ [31m                                                     [38;5;8m---------------------------------
[39m75║ [36m{
[39m76║     [39mlaterChildren[36m: [36m{
[39m  ║ [31m    ^^^^^^^^^^^^^
[39m78║     [36m}[36m,
[39m79║ [36m}
[39m81║ [35massociation [39mAssociationAfterProjection
[39m82║ [36m{
[39m83║     [39mlaterParent[36m: [39mClassWithForwardReferenceProperty[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m                 [38;5;8m---------------------------------
[39m84║     [39mlaterChildren[36m: [39mClassWithForwardReferenceProperty[36m[[34m0[36m..[34m*[36m][36m;
[39m  ║ [31m    [38;5;8m-------------
[39m87║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:76:5[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m76[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
