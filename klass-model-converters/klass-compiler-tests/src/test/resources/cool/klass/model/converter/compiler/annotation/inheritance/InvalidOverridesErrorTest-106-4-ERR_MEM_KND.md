```ansi
════════════════════════════════════════ [35mERR_MEM_KND[m ════════════════════════════════════════
[31mError: Class 'SubClassWithChainedName' has members named 'chainedName' of different kinds: parameterized property 'SubClassWithChainedName.chainedName' and inherited data type property 'SuperClassWithChainedName.chainedName'.[m

At (InvalidOverridesErrorTest.klass:106:5)

[39m  1║ [35mpackage [39mexample
[39m 95║ [35mclass [39mSuperClassWithChainedName
[39m   ║ [31m      [38;5;8m-------------------------
[39m 96║     [35mabstract
[39m 97║ [36m{
[39m 99║     [39mchainedName[36m: [35mString[36m;
[39m   ║ [31m    ^^^^^^^^^^^
[39m100║ [36m}
[39m102║ [35mclass [39mSubClassWithChainedName
[39m103║     [35mabstract
[39m104║     [35mextends [39mSuperClassWithChainedName
[39m   ║ [31m            [38;5;8m-------------------------
[39m105║ [36m{
[39m106║     [39mchainedName[36m([39mkey[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m)[36m: [39mTarget[36m[[34m0[36m..[34m*[36m]
[39m   ║ [31m    ^^^^^^^^^^^
[39m107║     [36m{
[39m108║         [39mTarget[36m.[39mkey [35m== [39mkey
[39m109║     [36m}
[39m110║ [36m}
[m
[36mLocation:  [mInvalidOverridesErrorTest.klass:106:5[m
[36mFile:      [mInvalidOverridesErrorTest.klass[m
[36mLine:      [m106[m
[36mCharacter: [m5
═════════════════════════════════════════════════════════════════════════════════════════════
```
