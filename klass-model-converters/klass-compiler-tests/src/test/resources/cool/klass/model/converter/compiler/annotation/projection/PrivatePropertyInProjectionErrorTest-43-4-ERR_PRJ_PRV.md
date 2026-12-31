```ansi
════════════════════════════════════════ [35mERR_PRJ_PRV[m ════════════════════════════════════════
[31mError: Projection 'ProjectionReferenceOnPrivateAssociationEnd' includes private property 'ClassWithPrivateProperty.privateEnd'.[m

At (PrivatePropertyInProjectionErrorTest.klass:43:5)

[39m 1║ [35mpackage [39mdummy
[39m14║ [35massociation [39mClassWithPrivatePropertyHasPrivateEnd
[39m15║ [36m{
[39m16║     [39msource[36m: [39mClassWithPrivateProperty[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m            [38;5;8m------------------------
[39m17║     [39mprivateEnd[36m: [39mRelatedClass[36m[[34m0[36m..[34m*[36m] [32mprivate[36m;
[39m  ║ [31m    [38;5;8m----------                     [31m^^^^^^^
[39m18║ [36m}
[39m40║ [35mprojection [39mProjectionReferenceOnPrivateAssociationEnd [35mon [39mClassWithPrivateProperty
[39m  ║ [31m                                                         [38;5;8m------------------------
[39m41║ [36m{
[39m43║     [39mprivateEnd[36m: [39mRelatedClassProjection[36m,
[39m  ║ [31m    ^^^^^^^^^^
[39m44║ [36m}
[m
[36mLocation:  [mPrivatePropertyInProjectionErrorTest.klass:43:5[m
[36mFile:      [mPrivatePropertyInProjectionErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
