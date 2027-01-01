```ansi
════════════════════════════════════════ [35mERR_FOR_KEY[m ════════════════════════════════════════
[31mError: Foreign key 'DifferentClassesSource.targetId' matches different keys: 'FirstTarget.firstTargetId', 'SecondTarget.secondTargetId' and 'ThirdTarget.thirdTargetId'. Give each key its own foreign key property, or declare a class with the shared value as its key and relate 'DifferentClassesSource', 'FirstTarget', 'SecondTarget' and 'ThirdTarget' to it.[m

At (ForeignKeyMatchingDifferentKeysErrorTest.klass:228:23)

[39m  1║ [35mpackage [39mdummy
[39m202║ [35mclass [39mFirstTarget
[39m   ║ [31m      [38;5;8m-----------
[39m203║ [36m{
[39m204║     [39mfirstTargetId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m-------------       [31m^^^
[39m205║ [36m}
[39m207║ [35mclass [39mSecondTarget
[39m   ║ [31m      [38;5;8m------------
[39m208║ [36m{
[39m209║     [39msecondTargetId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--------------       [31m^^^
[39m210║ [36m}
[39m212║ [35mclass [39mThirdTarget
[39m   ║ [31m      [38;5;8m-----------
[39m213║ [36m{
[39m214║     [39mthirdTargetId[36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m-------------       [31m^^^
[39m215║ [36m}
[39m217║ [35mclass [39mDifferentClassesSource
[39m   ║ [31m      [38;5;8m----------------------
[39m218║ [36m{
[39m220║     [39mtargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m221║ [36m}
[39m223║ [35massociation [39mDifferentClassesSourceHasFirstTarget
[39m224║ [36m{
[39m225║     [39mfirstSources[36m: [39mDifferentClassesSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                  [38;5;8m----------------------
[39m226║     [39mfirstTarget [36m: [39mFirstTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                  [38;5;8m-----------
[39m228║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mFirstTarget[36m.[39mfirstTargetId
[39m   ║ [31m                      ^^^^^^^^                [38;5;8m-------------
[39m229║ [36m}
[39m231║ [35massociation [39mDifferentClassesSourceHasSecondTarget
[39m232║ [36m{
[39m233║     [39msecondSources[36m: [39mDifferentClassesSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                   [38;5;8m----------------------
[39m234║     [39msecondTarget [36m: [39mSecondTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                   [38;5;8m------------
[39m236║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mSecondTarget[36m.[39msecondTargetId
[39m   ║ [31m                      ^^^^^^^^                 [38;5;8m--------------
[39m237║ [36m}
[39m239║ [35massociation [39mDifferentClassesSourceHasThirdTarget
[39m240║ [36m{
[39m241║     [39mthirdSources[36m: [39mDifferentClassesSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                  [38;5;8m----------------------
[39m242║     [39mthirdTarget [36m: [39mThirdTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                  [38;5;8m-----------
[39m244║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mThirdTarget[36m.[39mthirdTargetId
[39m   ║ [31m                      ^^^^^^^^                [38;5;8m-------------
[39m245║ [36m}
[m
[36mLocation:  [mForeignKeyMatchingDifferentKeysErrorTest.klass:228:23[m
[36mFile:      [mForeignKeyMatchingDifferentKeysErrorTest.klass[m
[36mLine:      [m228[m
[36mCharacter: [m23
═════════════════════════════════════════════════════════════════════════════════════════════
```
