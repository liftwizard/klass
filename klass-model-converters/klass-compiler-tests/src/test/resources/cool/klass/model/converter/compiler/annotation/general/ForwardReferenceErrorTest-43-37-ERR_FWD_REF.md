```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Class 'ClassExtendsLaterClass' has a forward reference to super class 'LaterSuperClass' on line 43, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 48.[m

At (ForwardReferenceErrorTest.klass:43:38)

[39m 1║ [35mpackage [39mdummy
[39m43║ [35mclass [39mClassExtendsLaterClass [35mextends [39mLaterSuperClass
[39m  ║ [31m                                     ^^^^^^^^^^^^^^^
[39m44║ [36m{
[39m46║ [36m}
[39m48║ [35mclass [39mLaterSuperClass [35mabstract
[39m  ║ [31m      [38;5;8m---------------
[39m49║ [36m{
[39m51║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:43:38[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m43[m
[36mCharacter: [m38
═════════════════════════════════════════════════════════════════════════════════════════════
```
