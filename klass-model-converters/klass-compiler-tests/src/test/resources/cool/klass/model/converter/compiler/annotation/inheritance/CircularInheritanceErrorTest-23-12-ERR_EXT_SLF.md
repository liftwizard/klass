```ansi
════════════════════════════════════════ [35mERR_EXT_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'ClassExtendsSelf'.[m

At (CircularInheritanceErrorTest.klass:23:13)

[39m 1║ [35mpackage [39mexample
[39m21║ [35mclass [39mClassExtendsSelf
[39m22║     [35mabstract
[39m23║     [35mextends [39mClassExtendsSelf
[39m  ║ [31m            ^^^^^^^^^^^^^^^^
[39m24║ [36m{
[39m26║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:23:13[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
