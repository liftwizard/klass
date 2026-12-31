```ansi
════════════════════════════════════════ [35mERR_DUP_PRP[m ════════════════════════════════════════
[31mError: Duplicate member: 'GoodClass.ambiguousDataProperty'.[m

At (AmbiguousTypesErrorTest.klass:26:5)

[39m 1║ [35mpackage [39mdummy
[39m19║ [35mclass [39mGoodClass
[39m20║ [36m{
[39m26║     [39mambiguousDataProperty[36m: [39mGoodEnum[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^
[39m27║     [39mambiguousDataProperty[36m: [39mGoodEnum[36m;
[39m  ║ [31m    ^^^^^^^^^^^^^^^^^^^^^
[39m41║ [36m}
[m
[36mLocation:  [mAmbiguousTypesErrorTest.klass:26:5[m
[36mFile:      [mAmbiguousTypesErrorTest.klass[m
[36mLine:      [m26[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
