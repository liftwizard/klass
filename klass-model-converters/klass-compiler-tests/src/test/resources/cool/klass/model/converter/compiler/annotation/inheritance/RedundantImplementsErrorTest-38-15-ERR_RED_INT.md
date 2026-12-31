```ansi
════════════════════════════════════════ [35mERR_RED_INT[m ════════════════════════════════════════
[31mError: Redundant interface 'RedundantTopInterface'.[m

At (RedundantImplementsErrorTest.klass:38:16)

[39m 1║ [35mpackage [39mexample
[39m35║ [35mclass [39mAbstractLeftClass
[39m36║     [35mabstract
[39m37║     [35mextends [39mAbstractTopClass
[39m38║     [35mimplements [39mRedundantTopInterface[36m, [39mRedundantLeftInterface
[39m  ║ [31m               ^^^^^^^^^^^^^^^^^^^^^
[39m39║ [36m{
[39m41║ [36m}
[m
[36mLocation:  [mRedundantImplementsErrorTest.klass:38:16[m
[36mFile:      [mRedundantImplementsErrorTest.klass[m
[36mLine:      [m38[m
[36mCharacter: [m16
═════════════════════════════════════════════════════════════════════════════════════════════
```
