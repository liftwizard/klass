```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Interface 'InterfaceImplementsLaterInterface' has a forward reference to implemented interface 'LaterInterface' on line 58, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 63.[m

At (ForwardReferenceErrorTest.klass:58:56)

[39m 1║ [35mpackage [39mdummy
[39m58║ [35minterface [39mInterfaceImplementsLaterInterface [35mimplements [39mLaterInterface
[39m  ║ [31m                                                       ^^^^^^^^^^^^^^
[39m59║ [36m{
[39m61║ [36m}
[39m63║ [35minterface [39mLaterInterface
[39m  ║ [31m          [38;5;8m--------------
[39m64║ [36m{
[39m66║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:58:56[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m58[m
[36mCharacter: [m56
═════════════════════════════════════════════════════════════════════════════════════════════
```
