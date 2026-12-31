```ansi
════════════════════════════════════════ [35mERR_EXT_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'AbstractClass1'.[m

At (CircularInheritanceErrorTest.klass:37:13)

[39m 1║ [35mpackage [39mexample
[39m35║ [35mclass [39mAbstractClass2
[39m36║     [35mabstract
[39m37║     [35mextends [39mAbstractClass1
[39m  ║ [31m            ^^^^^^^^^^^^^^
[39m38║ [36m{
[39m40║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:37:13[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m37[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
