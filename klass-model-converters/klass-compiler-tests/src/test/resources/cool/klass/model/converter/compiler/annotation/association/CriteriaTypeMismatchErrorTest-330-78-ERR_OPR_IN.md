```ansi
════════════════════════════════════════ [35mERR_OPR_IN[m ════════════════════════════════════════
[31mError: Operator 'in' compares values of the same type, but property 'ListMismatchTarget.name' has type String and literal '(null, 1)' has type Integer.[m

At (CriteriaTypeMismatchErrorTest.klass:330:79)

[39m  1║ [35mpackage [39mdummy
[39m318║ [35mclass [39mListMismatchTarget
[39m   ║ [31m      [38;5;8m------------------
[39m319║ [36m{
[39m322║     [39mname[36m: [35mString[36m;
[39m   ║ [31m    [38;5;8m----  [31m^^^^^^
[39m323║ [36m}
[39m325║ [35massociation [39mFilterSourceHasListMismatchTargets
[39m326║ [36m{
[39m327║     [39mlistMismatchSource[36m: [39mFilterSource[36m[[34m0[36m..[34m1[36m][36m;
[39m328║     [39mlistMismatchTargets[36m: [39mListMismatchTarget[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                         [38;5;8m------------------
[39m330║     [35mrelationship [32mthis[36m.[39mid [35m== [39mListMismatchTarget[36m.[39msourceId [35m&& [39mListMismatchTarget[36m.[39mname [35min [36m([35mnull[36m, [34m1[36m)
[39m   ║ [31m                                                                              [38;5;8m----           [31m^
[39m331║ [36m}
[m
[36mLocation:  [mCriteriaTypeMismatchErrorTest.klass:330:79[m
[36mFile:      [mCriteriaTypeMismatchErrorTest.klass[m
[36mLine:      [m330[m
[36mCharacter: [m79
═════════════════════════════════════════════════════════════════════════════════════════════
```
