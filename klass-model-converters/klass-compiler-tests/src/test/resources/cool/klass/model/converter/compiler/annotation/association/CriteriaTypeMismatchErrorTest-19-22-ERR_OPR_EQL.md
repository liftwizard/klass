```ansi
════════════════════════════════════════ [35mERR_OPR_EQL[m ════════════════════════════════════════
[31mError: Operator '==' compares values of the same type, but property 'ExampleClass1.longKey' has type Long and property 'ExampleClass2.stringForeignKey' has type String.[m

At (CriteriaTypeMismatchErrorTest.klass:19:23)

[39m 1║ [35mpackage [39mdummy
[39m 3║ [35mclass [39mExampleClass1
[39m  ║ [31m      [38;5;8m-------------
[39m 4║ [36m{
[39m 5║     [39mlongKey[36m: [35mLong [32mkey[36m;
[39m  ║ [31m    [38;5;8m-------  [31m^^^^
[39m 6║ [36m}
[39m 8║ [35mclass [39mExampleClass2
[39m  ║ [31m      [38;5;8m-------------
[39m 9║ [36m{
[39m11║     [39mstringForeignKey[36m: [35mString[36m;
[39m  ║ [31m    [38;5;8m----------------  [31m^^^^^^
[39m12║ [36m}
[39m14║ [35massociation [39mDoubleOwnedAssociation
[39m15║ [36m{
[39m16║     [39msource[36m: [39mExampleClass1[36m[[34m1[36m..[34m1[36m][36m;
[39m  ║ [31m            [38;5;8m-------------
[39m17║     [39mtarget[36m: [39mExampleClass2[36m[[34m0[36m..[34m*[36m] [32mowned[36m;
[39m  ║ [31m            [38;5;8m-------------
[39m19║     [35mrelationship [32mthis[36m.[39mlongKey [35m== [39mExampleClass2[36m.[39mstringForeignKey
[39m  ║ [31m                      [38;5;8m-------                  ----------------
[39m20║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:19:23[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m19[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
