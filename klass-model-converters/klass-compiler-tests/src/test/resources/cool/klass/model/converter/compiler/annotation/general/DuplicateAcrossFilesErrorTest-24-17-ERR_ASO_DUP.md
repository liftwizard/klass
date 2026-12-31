```ansi
════════════════════════════════════════ [35mERR_ASO_DUP[m ════════════════════════════════════════
[31mError: Associations 'FirstSourceHasTarget' and 'SecondSourceHasTarget' join 'Source' and 'Target' with the same relationship.[m

At (DuplicateAcrossFilesErrorTest.klass:24:18)

[39m 1║ [35mpackage [39mdummy
[39m19║ [35massociation [39mFirstSourceHasTarget
[39m20║ [36m{
[39m21║     [39mfirstSources[36m: [39mSource[36m[[34m0[36m..[34m*[36m][36m;
[39m22║     [39mfirstTarget[36m: [39mTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m24║     [35mrelationship [32mthis[36m.[39mtargetKey [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m25║ [36m}
[m
And at (DuplicateAcrossFilesErrorTestOther.klass:13:18)

[39m 1║ [35mpackage [39mdummy
[39m 8║ [35massociation [39mSecondSourceHasTarget
[39m 9║ [36m{
[39m10║     [39msecondSources[36m: [39mSource[36m[[34m0[36m..[34m*[36m][36m;
[39m11║     [39msecondTarget[36m: [39mTarget[36m[[34m0[36m..[34m1[36m][36m;
[39m13║     [35mrelationship [32mthis[36m.[39mtargetKey [35m== [39mTarget[36m.[39mid
[39m  ║ [31m                 ^^^^^^^^^^^^^^^^^^^^^^^^^^^
[39m14║ [36m}
[m
[36mLocation:  [mDuplicateAcrossFilesErrorTest.klass:24:18[m
[36mFile:      [mDuplicateAcrossFilesErrorTest.klass[m
[36mLine:      [m24[m
[36mCharacter: [m18
═════════════════════════════════════════════════════════════════════════════════════════════
```
