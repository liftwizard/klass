```ansi
════════════════════════════════════════ [35mERR_SRV_PRJ[m ════════════════════════════════════════
[31mError: Expected projection referencing 'Class2' but projection 'ExampleProjection' references 'Class1'.[m

At (ServiceProjectionTypeMismatchErrorTest.klass:23:27)

[39m 1║ [35mpackage [39mcom[36m.[39merrors
[39m17║ [35mservice [39mClass2Resource [35mon [39mClass2
[39m18║ [36m{
[39m19║     [36m/[39mexample
[39m20║         [32mGET
[39m21║         [36m{
[39m23║             [35mprojection  [36m: [39mExampleProjection[36m;
[39m  ║ [31m                          ^^^^^^^^^^^^^^^^^
[39m24║         [36m}
[39m25║ [36m}
[m
[36mLocation:  [mServiceProjectionTypeMismatchErrorTest.klass:23:27[m
[36mFile:      [mServiceProjectionTypeMismatchErrorTest.klass[m
[36mLine:      [m23[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
