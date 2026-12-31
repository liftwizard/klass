```ansi
════════════════════════════════════════ [35mERR_RED_INT[m ════════════════════════════════════════
[31mError: Redundant interface 'RedundantTopInterface'.[m

At (RedundantImplementsErrorTest.klass:18:47)

[39m 1║ [35mpackage [39mexample
[39m18║ [35minterface [39mRedundantBottomInterface [35mimplements [39mRedundantTopInterface[36m, [39mRedundantLeftInterface[36m, [39mRedundantRightInterface
[39m  ║ [31m                                              ^^^^^^^^^^^^^^^^^^^^^
[39m19║ [36m{
[39m21║ [36m}
[m
[36mLocation:  [mRedundantImplementsErrorTest.klass:18:47[m
[36mFile:      [mRedundantImplementsErrorTest.klass[m
[36mLine:      [m18[m
[36mCharacter: [m47
═════════════════════════════════════════════════════════════════════════════════════════════
```
