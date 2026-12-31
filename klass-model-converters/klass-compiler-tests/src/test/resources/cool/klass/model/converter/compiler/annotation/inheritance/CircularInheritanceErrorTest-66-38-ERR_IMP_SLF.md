```ansi
════════════════════════════════════════ [35mERR_IMP_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'InterfaceInCycle2'.[m

At (CircularInheritanceErrorTest.klass:66:39)

[39m 1║ [35mpackage [39mexample
[39m65║ [35minterface [39mInterfaceInCycle1
[39m66║     [35mimplements [39mInterfaceOutsideCycle[36m, [39mInterfaceInCycle2
[39m  ║ [31m                                      ^^^^^^^^^^^^^^^^^
[39m67║ [36m{
[39m69║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:66:39[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m66[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
