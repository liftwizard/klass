```ansi
════════════════════════════════════════ [35mERR_THS_MEM[m ════════════════════════════════════════
[31mError: Cannot find member 'ClassWithUnresolved.unresolvedMember'.[m

At (UnresolvedTypesErrorTest.klass:161:32)

[39m  1║ [35mpackage [39mdummy
[39m145║ [35mservice [39mClassWithUnresolvedResource [35mon [39mClassWithUnresolved
[39m146║ [36m{
[39m155║     [36m/[39mfake1
[39m156║         [32mGET
[39m157║         [36m{
[39m161║             [35morderBy     [36m: [32mthis[36m.[39munresolvedMember[36m;
[39m   ║ [31m                               ^^^^^^^^^^^^^^^^
[39m162║         [36m}
[39m163║ [36m}
[m
[36mLocation:  [mUnresolvedTypesErrorTest.klass:161:32[m
[36mFile:      [mUnresolvedTypesErrorTest.klass[m
[36mLine:      [m161[m
[36mCharacter: [m32
═════════════════════════════════════════════════════════════════════════════════════════════
```
