```ansi
════════════════════════════════════════ [35mERR_VER_TYP[m ════════════════════════════════════════
[31mError: Association end 'ExampleClass.target' has version type ExampleVersion, but is missing the version modifier.[m

At (NonVersionAssociationErrorTest.klass:17:5)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35mclass [39mExampleVersion
[39m  ║ [31m      [38;5;8m--------------
[39m 9║ [36m{
[39m11║     [39mnumber[36m: [35mInteger [32mversion[36m;
[39m  ║ [31m                    ^^^^^^^
[39m12║ [36m}
[39m14║ [35massociation [39mNonVersionAssociation
[39m15║ [36m{
[39m16║     [39msource[36m: [39mExampleClass[36m[[34m1[36m..[34m1[36m][36m;
[39m17║     [39mtarget[36m: [39mExampleVersion[36m[[34m1[36m..[34m1[36m] [32mowned[36m;
[39m  ║ [31m    ^^^^^^  [38;5;8m--------------
[39m20║ [36m}
[m
[36mLocation:  [mNonVersionAssociationErrorTest.klass:17:5[m
[36mFile:      [mNonVersionAssociationErrorTest.klass[m
[36mLine:      [m17[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
