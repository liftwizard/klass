```ansi
════════════════════════════════════════ [35mERR_PRJ_QNF[m ════════════════════════════════════════
[31mError: Cannot find classifier 'InterfaceWithSignature' that qualifies projection member 'signatureTarget'.[m

At (ProjectionRedundantClassifierQualifierInheritedTest.klass:129:5)

[39m  1║ [35mpackage [39mdummy
[39m126║ [35mprojection [39mInterfaceQualifiedProjection [35mon [39mClassWithoutSuperClass
[39m127║ [36m{
[39m129║     [39mInterfaceWithSignature[36m.[39msignatureTarget[36m: [39mTargetProjection[36m,
[39m   ║ [31m    ^^^^^^^^^^^^^^^^^^^^^^
[39m130║ [36m}
[m
[36mLocation:  [mProjectionRedundantClassifierQualifierInheritedTest.klass:129:5[m
[36mFile:      [mProjectionRedundantClassifierQualifierInheritedTest.klass[m
[36mLine:      [m129[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
