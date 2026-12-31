```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Enumeration property 'ClassWithEnumerationProperty.parentKey' has a forward reference to enumeration 'ExampleEnumeration' on line 30, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 38.[m

At (ForwardReferenceErrorTest.klass:30:16)

[39m 1║ [35mpackage [39mdummy
[39m27║ [35mclass [39mClassWithEnumerationProperty
[39m28║ [36m{
[39m30║     [39mparentKey[36m: [39mExampleEnumeration[36m?[36m;
[39m  ║ [31m               ^^^^^^^^^^^^^^^^^^
[39m31║ [36m}
[39m38║ [35menumeration [39mExampleEnumeration
[39m  ║ [31m            [38;5;8m------------------
[39m39║ [36m{
[39m41║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:30:16[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m30[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
