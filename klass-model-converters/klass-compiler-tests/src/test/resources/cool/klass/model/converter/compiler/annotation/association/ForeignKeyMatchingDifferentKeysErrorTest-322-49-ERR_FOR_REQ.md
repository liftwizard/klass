```ansi
════════════════════════════════════════ [35mERR_FOR_REQ[m ════════════════════════════════════════
[31mError: Foreign key 'RequiredSiblingsSource.targetId' cannot be shared by required association ends 'RequiredSiblingsSource.firstSubTarget' and 'RequiredSiblingsSource.secondSubTarget'. Each value matches the inherited key 'SuperTarget.id' of a single object, which cannot belong to classes 'FirstSubTarget' and 'SecondSubTarget' at the same time.[m

At (ForeignKeyMatchingDifferentKeysErrorTest.klass:322:50)

[39m  1║ [35mpackage [39mdummy
[39m 35║ [35mclass [39mSuperTarget
[39m   ║ [31m      [38;5;8m-----------
[39m 36║     [35mabstract
[39m 37║ [36m{
[39m 38║     [39mid    [36m: [35mLong [32mkey[36m;
[39m   ║ [31m    [38;5;8m--           [31m^^^
[39m 40║ [36m}
[39m 42║ [35mclass [39mFirstSubTarget
[39m   ║ [31m      [38;5;8m--------------
[39m 43║     [35mextends [39mSuperTarget
[39m   ║ [31m            [38;5;8m-----------
[39m 44║ [36m{
[39m 45║ [36m}
[39m 47║ [35mclass [39mSecondSubTarget
[39m   ║ [31m      [38;5;8m---------------
[39m 48║     [35mextends [39mSuperTarget
[39m   ║ [31m            [38;5;8m-----------
[39m 49║ [36m{
[39m 50║ [36m}
[39m311║ [35mclass [39mRequiredSiblingsSource
[39m   ║ [31m      [38;5;8m----------------------
[39m312║ [36m{
[39m314║     [39mtargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m315║ [36m}
[39m317║ [35massociation [39mRequiredSiblingsSourceHasFirstSubTarget
[39m318║ [36m{
[39m319║     [39mrequiredSiblingsSourcesOfFirstSubTarget[36m: [39mRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                             [38;5;8m----------------------
[39m320║     [39mfirstSubTarget                         [36m: [39mFirstSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m322║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mFirstSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------    -------------- [31m^^
[39m323║ [36m}
[39m325║ [35massociation [39mRequiredSiblingsSourceHasSecondSubTarget
[39m326║ [36m{
[39m327║     [39mrequiredSiblingsSourcesOfSecondSubTarget[36m: [39mRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                              [38;5;8m----------------------
[39m328║     [39msecondSubTarget                         [36m: [39mSecondSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m330║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mSecondSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------    --------------- [31m^^
[39m331║ [36m}
[m
[36mLocation:  [mForeignKeyMatchingDifferentKeysErrorTest.klass:322:50[m
[36mFile:      [mForeignKeyMatchingDifferentKeysErrorTest.klass[m
[36mLine:      [m322[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
