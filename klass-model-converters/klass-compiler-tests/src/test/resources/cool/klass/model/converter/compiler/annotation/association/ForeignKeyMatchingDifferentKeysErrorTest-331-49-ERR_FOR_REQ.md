```ansi
════════════════════════════════════════ [35mERR_FOR_REQ[m ════════════════════════════════════════
[31mError: Foreign key 'RequiredSiblingsSource.targetId' cannot be shared by required association ends 'RequiredSiblingsSource.firstSubTarget' and 'RequiredSiblingsSource.secondSubTarget'. Each value matches the inherited key 'SuperTarget.id' of a single object, which cannot belong to classes 'FirstSubTarget' and 'SecondSubTarget' at the same time.[m

At (ForeignKeyMatchingDifferentKeysErrorTest.klass:331:50)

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
[39m320║ [35mclass [39mRequiredSiblingsSource
[39m   ║ [31m      [38;5;8m----------------------
[39m321║ [36m{
[39m323║     [39mtargetId[36m: [35mLong [32mprivate[36m;
[39m   ║ [31m    [38;5;8m--------
[39m324║ [36m}
[39m326║ [35massociation [39mRequiredSiblingsSourceHasFirstSubTarget
[39m327║ [36m{
[39m328║     [39mrequiredSiblingsSourcesOfFirstSubTarget[36m: [39mRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                             [38;5;8m----------------------
[39m329║     [39mfirstSubTarget                         [36m: [39mFirstSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                             [38;5;8m--------------
[39m331║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mFirstSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------                   [31m^^
[39m332║ [36m}
[39m334║ [35massociation [39mRequiredSiblingsSourceHasSecondSubTarget
[39m335║ [36m{
[39m336║     [39mrequiredSiblingsSourcesOfSecondSubTarget[36m: [39mRequiredSiblingsSource[36m[[34m0[36m..[34m*[36m][36m;
[39m   ║ [31m                                              [38;5;8m----------------------
[39m337║     [39msecondSubTarget                         [36m: [39mSecondSubTarget[36m[[34m1[36m..[34m1[36m][36m;
[39m   ║ [31m                                              [38;5;8m---------------
[39m339║     [35mrelationship [32mthis[36m.[39mtargetId [35m== [39mSecondSubTarget[36m.[39mid
[39m   ║ [31m                      [38;5;8m--------                    [31m^^
[39m340║ [36m}
[m
[36mLocation:  [mForeignKeyMatchingDifferentKeysErrorTest.klass:331:50[m
[36mFile:      [mForeignKeyMatchingDifferentKeysErrorTest.klass[m
[36mLine:      [m331[m
[36mCharacter: [m50
═════════════════════════════════════════════════════════════════════════════════════════════
```
