```ansi
════════════════════════════════════════ [35mERR_IMP_INT[m ════════════════════════════════════════
[31mError: Cannot find interface 'UnresolvedInterface2'.[m

At (UnresolvedTypesErrorTest.klass:8:84)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mClassWithUnresolved [35mextends [39mUnresolvedClass [35mimplements [39mUnresolvedInterface1[36m, [39mUnresolvedInterface2
[39m  ║ [31m                                                                                   ^^^^^^^^^^^^^^^^^^^^
[39m 9║ [36m{
[39m16║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:8:84[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m8[m
[36mCharacter: [m84
═════════════════════════════════════════════════════════════════════════════════════════════
```
