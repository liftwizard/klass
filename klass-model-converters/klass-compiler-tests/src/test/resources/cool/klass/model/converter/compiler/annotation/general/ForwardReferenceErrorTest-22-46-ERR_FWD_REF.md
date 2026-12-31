```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithForwardReferences' has a forward reference to classifier 'ClassWithEnumerationProperty' on line 22, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 27.[m

At (ForwardReferenceErrorTest.klass:22:47)

[39m 1║ [35mpackage [39mdummy
[39m22║ [35mprojection [39mProjectionWithForwardReferences [35mon [39mClassWithEnumerationProperty
[39m  ║ [31m                                              ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m23║ [36m{
[39m25║ [36m}
[39m27║ [35mclass [39mClassWithEnumerationProperty
[39m  ║ [31m      [38;5;8m----------------------------
[39m28║ [36m{
[39m31║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:22:47[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m22[m
[36mCharacter: [m47
═════════════════════════════════════════════════════════════════════════════════════════════
```
