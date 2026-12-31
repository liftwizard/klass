```ansi
════════════════════════════════════════ [35mERR_RED_INT[m ════════════════════════════════════════
[31mError: Redundant interface 'RedundantLeftInterface'.[m

At (RedundantImplementsErrorTest.klass:46:39)

[39m 1║ [35mpackage [39mexample
[39m43║ [35mclass [39mAbstractBottomClass
[39m44║     [35mabstract
[39m45║     [35mextends [39mAbstractLeftClass
[39m46║     [35mimplements [39mRedundantTopInterface[36m, [39mRedundantLeftInterface[36m, [39mRedundantRightInterface
[39m  ║ [31m                                      ^^^^^^^^^^^^^^^^^^^^^^
[39m47║ [36m{
[39m49║ [36m}
[m
[36mLocation:  [mRedundantImplementsErrorTest.klass:46:39[m
[36mFile:      [mRedundantImplementsErrorTest.klass[m
[36mLine:      [m46[m
[36mCharacter: [m39
═════════════════════════════════════════════════════════════════════════════════════════════
```
