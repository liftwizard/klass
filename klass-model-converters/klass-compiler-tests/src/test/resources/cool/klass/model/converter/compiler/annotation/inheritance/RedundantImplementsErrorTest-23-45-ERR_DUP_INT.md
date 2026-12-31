```ansi
════════════════════════════════════════ [35mERR_DUP_INT[m ════════════════════════════════════════
[31mError: Interface 'RedundantTopInterface' appears more than once in the implements clause of 'RedundantExtraInterface'.[m

At (RedundantImplementsErrorTest.klass:23:46)

[39m 1║ [35mpackage [39mexample
[39m23║ [35minterface [39mRedundantExtraInterface [35mimplements [39mRedundantTopInterface[36m, [39mRedundantTopInterface[36m, [39mRedundantTopInterface
[39m  ║ [31m                                             ^^^^^^^^^^^^^^^^^^^^^  ^^^^^^^^^^^^^^^^^^^^^  ^^^^^^^^^^^^^^^^^^^^^
[39m24║ [36m{
[39m26║ [36m}
[m
[36mLocation:  [mRedundantImplementsErrorTest.klass:23:46[m
[36mFile:      [mRedundantImplementsErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m46
═════════════════════════════════════════════════════════════════════════════════════════════
```
