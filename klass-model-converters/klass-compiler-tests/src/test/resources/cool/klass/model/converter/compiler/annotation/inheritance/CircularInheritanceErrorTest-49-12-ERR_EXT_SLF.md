```ansi
════════════════════════════════════════ [35mERR_EXT_SLF[m ════════════════════════════════════════
[31mError: Circular inheritance 'ConcreteClass1'.[m

At (CircularInheritanceErrorTest.klass:49:13)

[39m 1║ [35mpackage [39mexample
[39m48║ [35mclass [39mConcreteClass2
[39m49║     [35mextends [39mConcreteClass1
[39m  ║ [31m            ^^^^^^^^^^^^^^
[39m50║ [36m{
[39m52║ [36m}
[m
[36mLocation:  [mCircularInheritanceErrorTest.klass:49:13[m
[36mFile:      [mCircularInheritanceErrorTest.klass[m
[36mLine:      [m49[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
