```ansi
════════════════════════════════════════ [35mERR_RED_INT[m ════════════════════════════════════════
[31mError: Redundant interface 'RedundantRightInterface'.[m

At (RedundantImplementsErrorTest.klass:53:63)

[39m 1║ [35mpackage [39mexample
[39m51║ [35mclass [39mConcreteSubClass
[39m52║     [35mextends [39mAbstractBottomClass
[39m53║     [35mimplements [39mRedundantTopInterface[36m, [39mRedundantLeftInterface[36m, [39mRedundantRightInterface
[39m  ║ [31m                                                              ^^^^^^^^^^^^^^^^^^^^^^^
[39m54║ [36m{
[39m56║ [36m}
[m
[36mLocation:  [mRedundantImplementsErrorTest.klass:53:63[m
[36mFile:      [mRedundantImplementsErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m63
═════════════════════════════════════════════════════════════════════════════════════════════
```
