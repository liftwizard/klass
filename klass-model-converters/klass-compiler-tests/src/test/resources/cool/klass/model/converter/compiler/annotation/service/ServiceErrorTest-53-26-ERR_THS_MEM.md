```ansi
════════════════════════════════════════ [35mERR_THS_MEM[m ════════════════════════════════════════
[31mError: Cannot find member 'DummyClass.invalidMember'.[m

At (ServiceErrorTest.klass:53:27)

[39m 1║ [35mpackage [39mdummy
[39m24║ [35mservice [39mDummyClassResource [35mon [39mDummyClass
[39m25║ [36m{
[39m47║     [36m/[39mdummies
[39m48║         [32mGET
[39m49║         [36m{
[39m53║             [35morderBy[36m: [32mthis[36m.[39minvalidMember [35mdescending[36m;
[39m  ║ [31m                          ^^^^^^^^^^^^^
[39m54║         [36m}
[39m55║ [36m}
[m
[36mLocation:  [mServiceErrorTest.klass:53:27[m
[36mFile:      [mServiceErrorTest.klass[m
[36mLine:      [m53[m
[36mCharacter: [m27
═════════════════════════════════════════════════════════════════════════════════════════════
```
