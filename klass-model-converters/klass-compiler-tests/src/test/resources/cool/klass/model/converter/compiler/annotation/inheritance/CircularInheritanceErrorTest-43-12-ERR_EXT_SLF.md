```ansi
════════════════════════════════════════ [35mERR_EXT_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'ConcreteClass2'.[m

At (CircularInheritanceErrorTest.klass:43:13)

[39m 1║ [35mpackage [39mexample
[39m42║ [35mclass [39mConcreteClass1
[39m43║     [35mextends [39mConcreteClass2
[39m  ║ [31m            ^^^^^^^^^^^^^^
[39m44║ [36m{
[39m46║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:43:13[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
