```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Enumeration property 'InterfaceWithEnumerationProperty.enumerationProperty' has a forward reference to enumeration 'ExampleEnumeration' on line 35, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 38.[m

At (ForwardReferenceErrorTest.klass:35:26)

[39m 1║ [35mpackage [39mdummy
[39m33║ [35minterface [39mInterfaceWithEnumerationProperty
[39m34║ [36m{
[39m35║     [39menumerationProperty[36m: [39mExampleEnumeration [32mkey[36m;
[39m  ║ [31m                         ^^^^^^^^^^^^^^^^^^
[39m36║ [36m}
[39m38║ [35menumeration [39mExampleEnumeration
[39m  ║ [31m            [38;5;8m------------------
[39m39║ [36m{
[39m41║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:35:26[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m35[m
[36mCharacter: [m26
═════════════════════════════════════════════════════════════════════════════════════════════
```
