```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'ClassWithAmbiguousExtends.ambiguousDataProperty'.[m

At (AmbiguousTypesErrorTest.klass:54:5)

[39m 1║ [35mpackage [39mdummy
[39m51║ [35mclass [39mClassWithAmbiguousExtends [35mextends [39mAmbiguousClass [35mimplements [39mAmbiguousInterface
[39m52║ [36m{
[39m54║     [39mambiguousDataProperty[36m: [39mGoodEnum[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^
[39m55║     [39mambiguousDataProperty[36m: [39mGoodEnum[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^
[39m69║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:54:5[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m54[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
