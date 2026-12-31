```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithForwardReferences' has a forward reference to property 'ClassWithEnumerationProperty.enumerationProperty' on line 24, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 29.[m

At (ForwardReferenceErrorTest.klass:24:5)

[39m 1║ [35mpackage [39mdummy
[39m22║ [35mprojection [39mProjectionWithForwardReferences [35mon [39mClassWithEnumerationProperty
[39m  ║ [31m                                              [38;5;8m----------------------------
[39m23║ [36m{
[39m24║     [39menumerationProperty[36m: [34m"Key"[36m,
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^
[39m25║ [36m}
[39m27║ [35mclass [39mClassWithEnumerationProperty
[39m  ║ [31m      [38;5;8m----------------------------
[39m28║ [36m{
[39m29║     [39menumerationProperty[36m: [39mExampleEnumeration [32mkey[36m;
[39m  ║ [31m    [38;5;8m-------------------
[39m31║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:24:5[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m24[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
