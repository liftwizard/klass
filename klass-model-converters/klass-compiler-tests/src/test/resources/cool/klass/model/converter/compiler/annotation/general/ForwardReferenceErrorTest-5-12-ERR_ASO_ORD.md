```ansi
════════════════════════════════════════ [35mERR_ASO_ORD[m ════════════════════════════════════════
[31mError: Association end 'ClassWithEnumerationProperty.parent' has a forward reference to type 'ClassWithEnumerationProperty' on line 5, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 27.[m

At (ForwardReferenceErrorTest.klass:5:13)

[39m 1║ [35mpackage [39mdummy
[39m 3║ [35massociation [39mAssociationWithForwardReferences
[39m 4║ [36m{
[39m 5║     [39mparent[36m: [39mClassWithEnumerationProperty[36m[[34m0[36m..[34m1[36m][36m;
[39m  ║ [31m            ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m 6║     [39mchildren[36m: [39mClassWithEnumerationProperty[36m[[34m0[36m..[34m*[36m][36m;
[39m 9║ [36m}
[39m27║ [35mclass [39mClassWithEnumerationProperty
[39m  ║ [31m      [38;5;8m----------------------------
[39m28║ [36m{
[39m31║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:5:13[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m5[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
