```ansi
════════════════════════════════════════ [35mERR_IMP_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'InterfaceInCycle1'.[m

At (CircularInheritanceErrorTest.klass:78:16)

[39m 1║ [35mpackage [39mexample
[39m77║ [35minterface [39mInterfaceInCycle3
[39m78║     [35mimplements [39mInterfaceInCycle1
[39m  ║ [31m               ^^^^^^^^^^^^^^^^^
[39m79║ [36m{
[39m81║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:78:16[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m78[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
