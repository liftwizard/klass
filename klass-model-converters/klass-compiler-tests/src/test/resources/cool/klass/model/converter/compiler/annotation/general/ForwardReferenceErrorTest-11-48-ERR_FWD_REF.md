```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Service group 'ClassWithEnumerationPropertyResource' has a forward reference to class 'ClassWithEnumerationProperty' on line 11, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 27.[m

At (ForwardReferenceErrorTest.klass:11:49)

[39m 1║ [35mpackage [39mdummy
[39m11║ [35mservice [39mClassWithEnumerationPropertyResource [35mon [39mClassWithEnumerationProperty
[39m  ║ [31m                                                ^^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m12║ [36m{
[39m20║ [36m}
[39m27║ [35mclass [39mClassWithEnumerationProperty
[39m  ║ [31m      [38;5;8m----------------------------
[39m28║ [36m{
[39m31║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:11:49[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m11[m
[36mCharacter: [m49
═════════════════════════════════════════════════════════════════════════════════════════════
```
