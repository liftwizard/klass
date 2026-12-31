```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Service group 'ClassWithEnumerationPropertyResource' has a forward reference to projection 'ProjectionWithForwardReferences' on line 18, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 22.[m

At (ForwardReferenceErrorTest.klass:18:27)

[39m 1║ [35mpackage [39mdummy
[39m11║ [35mservice [39mClassWithEnumerationPropertyResource [35mon [39mClassWithEnumerationProperty
[39m12║ [36m{
[39m13║     [36m/[39murl1[36m/[36m{[39menumerationProperty[36m: [39mExampleEnumeration[36m[[34m1[36m..[34m1[36m][36m}
[39m14║         [32mGET
[39m15║         [36m{
[39m18║             [35mprojection  [36m: [39mProjectionWithForwardReferences[36m;
[39m  ║ [31m                          ^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m19║         [36m}
[39m20║ [36m}
[39m22║ [35mprojection [39mProjectionWithForwardReferences [35mon [39mClassWithEnumerationProperty
[39m  ║ [31m           [38;5;8m-------------------------------
[39m23║ [36m{
[39m25║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:18:27[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
