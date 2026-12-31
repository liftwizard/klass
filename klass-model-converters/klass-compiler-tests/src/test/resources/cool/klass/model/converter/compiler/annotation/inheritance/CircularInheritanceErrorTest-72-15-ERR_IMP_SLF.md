```ansi
════════════════════════════════════════ [35mERR_IMP_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'InterfaceInCycle3'.[m

At (CircularInheritanceErrorTest.klass:72:16)

[39m 1║ [35mpackage [39mexample
[39m71║ [35minterface [39mInterfaceInCycle2
[39m72║     [35mimplements [39mInterfaceInCycle3
[39m  ║ [31m               ^^^^^^^^^^^^^^^^^
[39m73║ [36m{
[39m75║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:72:16[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m72[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
