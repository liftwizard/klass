```ansi
════════════════════════════════════════ [35mERR_IMP_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'Interface1'.[m

At (CircularInheritanceErrorTest.klass:16:16)

[39m 1║ [35mpackage [39mexample
[39m15║ [35minterface [39mInterface2
[39m16║     [35mimplements [39mInterface1
[39m  ║ [31m               ^^^^^^^^^^
[39m17║ [36m{
[39m19║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:16:16[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m16[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
