```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Class 'ClassImplementsLaterInterface' has a forward reference to implemented interface 'LaterInterface' on line 53, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 63.[m

At (ForwardReferenceErrorTest.klass:53:48)

[39m 1║ [35mpackage [39mdummy
[39m53║ [35mclass [39mClassImplementsLaterInterface [35mimplements [39mLaterInterface
[39m  ║ [31m                                               ^^^^^^^^^^^^^^
[39m54║ [36m{
[39m56║ [36m}
[39m63║ [35minterface [39mLaterInterface
[39m  ║ [31m          [38;5;8m--------------
[39m64║ [36m{
[39m66║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:53:48[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m48
═════════════════════════════════════════════════════════════════════════════════════════════
```
