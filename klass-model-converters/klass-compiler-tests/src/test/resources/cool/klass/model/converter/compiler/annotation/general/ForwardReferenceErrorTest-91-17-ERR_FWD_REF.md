```ansi
════════════════════════════════════════ [35mERR_FWD_REF[m ════════════════════════════════════════
[31mError: Projection 'ProjectionWithForwardReferenceToProjection' has a forward reference to projection 'LaterProjection' on line 91, which is declared later in the source file 'ForwardReferenceErrorTest.klass' on line 94.[m

At (ForwardReferenceErrorTest.klass:91:18)

[39m 1║ [35mpackage [39mdummy
[39m89║ [35mprojection [39mProjectionWithForwardReferenceToProjection [35mon [39mClassWithForwardReferenceProperty
[39m90║ [36m{
[39m91║     [39mlaterParent[36m: [39mLaterProjection[36m,
[39m  ║ [31m                 ^^^^^^^^^^^^^^^
[39m92║ [36m}
[39m94║ [35mprojection [39mLaterProjection [35mon [39mClassWithForwardReferenceProperty
[39m  ║ [31m           [38;5;8m---------------
[39m95║ [36m{
[39m97║ [36m}
[m
[36mLocation:  [mForwardReferenceErrorTest.klass:91:18[m
[36mFile:      [mForwardReferenceErrorTest.klass[m
[36mLine:      [m91[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
