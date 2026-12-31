```ansi
════════════════════════════════════════ [35mERR_SRV_PRJ[m ════════════════════════════════════════
[31mError: Expected projection referencing 'AbstractSuperclass' but projection 'ConcreteSubclassProjection' references 'ConcreteSubclass'.[m

At (ServiceProjectionTypeMismatchErrorTest.klass:50:27)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m44║ [35mservice [39mAbstractSuperclassResource [35mon [39mAbstractSuperclass
[39m45║ [36m{
[39m46║     [36m/[39msuperclass
[39m47║         [32mGET
[39m48║         [36m{
[39m50║             [35mprojection  [36m: [39mConcreteSubclassProjection[36m;
[39m  ║ [31m                          ^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m51║         [36m}
[39m52║ [36m}
[m
[36mLocation:  [mServiceProjectionTypeMismatchErrorTest.klass:50:27[m
[36mFile:      [mServiceProjectionTypeMismatchErrorTest.klass[m
[36mLine:      [m50[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
