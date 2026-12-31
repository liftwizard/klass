```ansi
════════════════════════════════════════ [35mERR_DUP_CRI[m ════════════════════════════════════════
[31mError: Duplicate service criteria: 'criteria'.[m

At (ServiceErrorTest.klass:75:13)

[39m 1║ [35mpackage [39mdummy
[39m69║ [35mservice [39mDuplicateCriteriaClassResource [35mon [39mDuplicateCriteriaClass
[39m70║ [36m{
[39m71║     [36m/[39mduplicateCriteria[36m/[36m{[39mid[36m: [35mLong[36m[[34m1[36m..[34m1[36m][36m}
[39m72║         [32mGET
[39m73║         [36m{
[39m75║             [35mcriteria    [36m: [32mthis[36m.[39mid [35m== [39mid[36m;
[39m  ║ [31m            ^^^^^^^^
[39m76║             [35mcriteria    [36m: [32mthis[36m.[39mvalue [35m== [39mid[36m;
[39m  ║ [31m            ^^^^^^^^
[39m78║         [36m}
[39m79║ [36m}
[m
[36mLocation:  [mServiceErrorTest.klass:75:13[m
[36mFile:      [mServiceErrorTest.klass[m
[36mLine:      [m75[m
[36mCharacter: [m13
═════════════════════════════════════════════════════════════════════════════════════════════
```
